# mdx-hd-fragment-shader Specification

## Purpose

Defines the observable contract for the MDX HD fragment shader emitted by `fsHd()`: the emitted GLSL MUST be free of the HLSL `output` qualifier and nested function declarations, MUST keep the `lambert()` body and its `color` / `lambertFactorSum` variables in one well-formed scope, MUST use the single ten-parameter `applyLight` definition with matching call arity, and MUST compile on both HotSpot and helper-free native artifacts while the frozen hot-swap shape, Java format ratchet and repository gates stay intact.

## Requirements

### Requirement: HLSL output specifier absent from HD fragment shader

The GLSL emitted by `fsHd()` MUST NOT contain the HLSL `output` parameter qualifier, the seven-parameter `void applyLight(...)` declaration or any function declaration nested inside another function body. `WebGL.createShaderProgram` MUST NOT report `unrecognized profile specifier "output"`, `syntax error at token "output"` or `unexpected '{'` for this shader. The repair SHALL delete the single residual string-concatenation line and SHALL NOT rewrite any other GLSL literal.

#### Scenario: Output qualifier removed from exported GLSL
- **WHEN** `fsHd()` is exported read-only with `javac -encoding UTF-8` plus a temporary Java class printing the returned string, and the emitted GLSL text is inspected by a static text check
- **THEN** `output vec3 color` occurs zero times, the former line 251 `void applyLight(vec4 thisLightColor, vec3 thisLightDir, vec3 normal, vec3 baseColor, vec3 tc, float tcFactor, output vec3 color) {` is absent, and the shader is 323 lines instead of 324

#### Scenario: No nested function declaration remains
- **WHEN** the exported GLSL and its `git diff` are inspected for function declarations and brace depth
- **THEN** no `void` declaration appears between the `void lambert()` opening line and its closing brace, brace counts balance (`s.count('{') - s.count('}') = 0`), and the `Bad shader` log no longer contains `0(251) : error C0502` or `0(251) : error C0000`

### Requirement: Lambert scope and fragment color restored

The `lambert()` body MUST declare `lambertFactorSum` and `color` in that order and MUST keep the light sampling block, the `color = clamp(...)` accumulation and the `gl_FragColor` assignment inside the same scope. `void main()` MUST stay a separate function dispatching through the existing `#else` branch, and the compiler MUST NOT report `undefined variable "color"` for this shader.

#### Scenario: Lambert body stays a single well-formed function
- **WHEN** the repaired exported GLSL is inspected line by line with a brace-depth check
- **THEN** `void lambert()` starts at GLSL line 241 and closes at line 298 with depth returning to zero, line 241's successors hold `vec3 lambertFactorSum` immediately followed by `vec3 color`, and no nested function splits the body

#### Scenario: Fragment color assignment resolves in lambert scope
- **WHEN** the repaired shader is compiled on startup and its `gl_FragColor = vec4(color, baseColor.a);` and `color = clamp(...)` lines are inspected in the exported GLSL
- **THEN** `color` is declared once in `lambert()` before use, `createShaderProgram` reports no `error C1503: undefined variable "color"` at `0(256)`, `0(297)` or `0(298)`, and no `C7011` / `C7623` implicit-cast diagnostics are produced

### Requirement: Single applyLight definition and matching call arity

The emitted GLSL MUST contain exactly one `applyLight` definition: the ten-parameter `inout` version with `vec4 thisLightDir`, `vec4 ormTexel`, `vec3 reflectionsTexel`, `inout vec3 color` and `inout vec3 lambertFactorSum`. All eight `applyLight(...)` calls in `lambert()` MUST pass exactly ten arguments in the existing order, and the compiler MUST NOT report `C1104: too many parameters in function call`.

#### Scenario: One ten-parameter applyLight definition
- **WHEN** the exported GLSL is scanned for `void applyLight(` definitions and the generating Java source is inspected with `grep -n`
- **THEN** exactly one definition is found, it is the ten-parameter `inout` signature corresponding to `MdxShaders.java:493`, and no seven-parameter HLSL-flavoured declaration exists

#### Scenario: All applyLight calls pass ten arguments
- **WHEN** the eight `applyLight(` call sites in the exported GLSL are counted and their argument lists parsed by a read-only text check
- **THEN** the argument-count distribution is `Counter({10: 8})`, matching the single definition, and no `error C1104` or implicit `vec4`-to-`vec3` / `vec4`-to-`float` cast diagnostic remains

### Requirement: Other shaders and consumer contracts unchanged

The repair MUST NOT modify any other shader string or any consumer of shader strings: `Shaders.java`, `WebGL.java`, `MdxHandler.java`, `vsHd`, `fsHdPart1()`, `fsHdPart3()`, `fsParticles`, `vsParticles()` and the two `Shaders.lightSystem(...)` calls from the preceding changes SHALL remain unchanged, and `fsHd()` SHALL keep returning `fsHdPart1() + fsHdPart2() + fsHdPart3()`. It SHALL NOT add types, methods, fields or dependencies and SHALL NOT change the `Bad shader` error text.

#### Scenario: Only the residual line is deleted
- **WHEN** `git diff -- core/src/com/etheller/warsmash/viewer5/handlers/mdx/MdxShaders.java` is inspected and the Java string literals of the before and after versions are compared as multisets
- **THEN** the semantic change is one deleted line (`MdxShaders.java:515`), all other GLSL literals are byte-identical, and the source file goes from 1080 lines to 1079 lines

#### Scenario: Generator and consumer contracts unchanged
- **WHEN** the diffs of `Shaders.java`, `WebGL.java`, `MdxHandler.java` and static checks over `vsHd`, `fsHdPart1()`, `fsHdPart3()`, `fsParticles` and the two `Shaders.lightSystem(...)` call sites are inspected
- **THEN** those diffs are empty, `MdxHandler.load` still calls `createShaderProgram(MdxShaders.vsHd, MdxShaders.fsHd())`, `createShaderProgram` still only strips `mediump` from both shader sources (`.replace("mediump", "")`) and still sets `ShaderProgram.pedantic = false`, and no new type or member is introduced

### Requirement: Hot-swap-compatible source shape preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import, no class schema change, and no change to 20 Hz lockstep determinism, render-thread state ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `check_java_hotswap_shape.py` and `check_java_size.py` run over the changed shader source
- **THEN** both pass with no new violation and the file stays within the 2000/200 effective-line limits

#### Scenario: No structural syntax introduced
- **WHEN** the changed shader source and its single-line deletion diff are inspected
- **THEN** no switch syntax, lambda, method reference or structural syntax generating types or synthetic members appears, and the GLSL `if` / `for` structure is unchanged

### Requirement: Java format gate on changed shader source

Any modification to `MdxShaders.java` MUST keep the converged writing-layer shape in the same atomic step (TAB indentation, leading `+` on continuations, no trailing whitespace, one final newline, eight public constant names unchanged). `python tools/checks/check_java_format.py --base origin/main` MUST report zero diagnostics and the gate script SHALL NOT be weakened.

#### Scenario: Format converged
- **WHEN** the repaired file is changed relative to `origin/main` and the incremental Java format gate runs with `--base origin/main`
- **THEN** it reports zero diagnostics for that file, the deleted line's neighbours keep the `\t\t\t+ "..."` shape, the `com.etheller.warsmash.viewer5.Shaders` import remains, and all eight public constant names are unchanged

#### Scenario: Unconverged format fails
- **WHEN** the shader source is changed while any of its previously recorded format issues (FMT_INDENT 1008 / FMT_NAMING 8 / FMT_TRAILING 5 / FMT_UNUSED_IMPORT 1) are reintroduced, or the gate's embedded true-red self-test samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier, proving the rule set was not weakened

### Requirement: Dual-path runtime acceptance

The repaired HD fragment shader MUST allow menu and map asset loading on both HotSpot and helper-free native artifacts using local 1.27a assets and a temporary ini with forward-slash paths, with no `java.lang.IllegalStateException: Bad shader` on either path and with the OpenGL 3.3 context, audio and `.w3x` loading observable.

#### Scenario: HotSpot launch loads menu and map
- **WHEN** `desktop:runGame` is launched with local 1.27a assets and a temporary ini including the repository `resources` folder
- **THEN** the OpenGL 3.3 context and the HD shader program are created, audio plays and a `.w3x` map loads, with no `0(251)` diagnostics and no `Bad shader` failure in the log

#### Scenario: Helper-free native launch parity
- **WHEN** the same assets and ini are used by a rebuilt helper-free native executable
- **THEN** it emits the same compilable HD fragment shader and reports no `Bad shader` failure, with the frozen `--no-fallback`, versioned metadata and three-platform CI jobs unchanged

### Requirement: Frozen repository constraints unchanged

The repair MUST NOT change the `java-hotswap-shape` main spec Purpose, the ADR 0002 revision, the existing 15 check scripts or their CI steps, `openspec/config.yaml`, `python tools/check_all.py` auto-discovery, the 16-check count, `GATE_DIMENSIONS` 8 dimensions, or the semantics of any other Java source file.

#### Scenario: Frozen inventory verified
- **WHEN** the repository gate suite and strict OpenSpec validation run after the repair
- **THEN** 16 checks are discovered, `GATE_DIMENSIONS` remains 8 dimensions and all frozen markers and change deltas pass

#### Scenario: Frozen item changed
- **WHEN** a frozen check script, CI step, the hot-swap spec Purpose, the ADR 0002 revision or `openspec/config.yaml` is modified
- **THEN** the configuration gate fails with an English diagnostic naming the frozen item
