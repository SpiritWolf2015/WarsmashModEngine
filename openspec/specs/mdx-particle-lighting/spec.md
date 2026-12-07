# mdx-particle-lighting Specification

## Purpose

Defines the observable contract for the MDX particle vertex shader lighting blocks in the `particle2()` and `splat()` emitter branches, so that the emitted GLSL compiles on both HotSpot and native artifacts while the frozen hot-swap shape, Java format ratchet and repository gates stay intact.

## Requirements

### Requirement: Lighting block emitted for both particle branches

The particle vertex shader MUST emit a valid light accumulation block in the `particle2()` (`vsParticlesPart1()`) and `splat()` (`vsParticlesPart2()`) emitter branches before using `lightFactor`. `void ribbon()` declares only `vec3 position;` and MUST NOT gain a light block. The emitted GLSL SHALL NOT contain the bare concatenated token line, and `WebGL.createShaderProgram` MUST NOT report a syntax error for this shader.

#### Scenario: Particle vertex shader compiles
- **WHEN** the exported particle vertex shader is compiled through `WebGL.createShaderProgram` on startup
- **THEN** it declares `vec3 lightFactor = vec3(0.0,0.0,0.0);` before both occurrences of `v_color.xyz *= clamp(lightFactor, 0.0, 1.0);` and neither `particle2()` nor `splat()` produces `error C0000` or `IllegalStateException: Bad shader`

#### Scenario: Bare concatenation absent
- **WHEN** the exported shader or its generating Java source is inspected by a static text check or `git diff`
- **THEN** `lightingNormalpositionu_lightTextureu_lightTextureHeightu_lightCount` and the five bare string-literal concatenation lines are absent from both emitter branches

### Requirement: Branch-specific normal and position names

Both emitted blocks MUST use `lightingNormal` as the normal name and `position` as the position name, matching the variables declared in the `particle2()` (`MdxShaders.java:871-872`) and `splat()` (`:969`, `:983`) emitter branches. The terrain flag MUST be false and the existing `u_lightTexture`, `u_lightTextureHeight` and `u_lightCount` names MUST be preserved.

#### Scenario: Particle branch names preserved
- **WHEN** the light-system call of the `particle2()` branch in `vsParticlesPart1()` is inspected in the generating Java source and its `git diff`, with the emitted GLSL derived from the generator body in `Shaders.java:118-163`
- **THEN** the call passes `lightingNormal`, `position`, `u_lightTexture`, `u_lightTextureHeight`, `u_lightCount` and `false`, so the generated `dot(<normalName>, lightDirection)` and attenuation use those names unchanged

#### Scenario: Splat branch names preserved
- **WHEN** the light-system call of the `splat()` branch in `vsParticlesPart2()` is inspected in the generating Java source and its `git diff`, with the emitted GLSL derived from the generator body in `Shaders.java:118-163`
- **THEN** it uses the same `lightingNormal` / `position` names and the same generator-produced loop, texture sampling and attenuation structure as the `particle2()` branch, with no `normal` substitution from the complex shader and no light block added to `void ribbon()`

### Requirement: Other shaders and generator contracts unchanged

The repair MUST NOT modify any other shader string, the shared light-system generator's signature or implementation, or the consumer call sites. It SHALL NOT add types, methods or fields, and SHALL NOT change the existing `Bad shader` error text.

#### Scenario: Complex shader unchanged
- **WHEN** the diff of the changed shader source and the complex shader's light-system call are inspected
- **THEN** only the two emitter-branch (`particle2()` / `splat()`) bare concatenation sites changed semantically, the rest of the diff is writing-layer format convergence, and the complex shader's existing generated lighting block is unchanged

#### Scenario: Generator and consumer contracts unchanged
- **WHEN** the shared light-system generator, the shader-creation consumer and the WebGL error path are inspected
- **THEN** their signatures, implementations and call sites show no change, no new type or member is introduced, and the `Bad shader` error text remains

### Requirement: Hot-swap-compatible source shape preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import, no class schema change, and no change to 20 Hz lockstep determinism, render-thread state ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `check_java_hotswap_shape.py` and `check_java_size.py` run over the changed shader source
- **THEN** both pass with no new violation and the file stays within the 2000/200 effective-line limits

#### Scenario: No switch reintroduced
- **WHEN** the changed shader source is inspected
- **THEN** it contains no switch syntax and no structural syntax that generates types or synthetic members, and the shader GLSL `if` / `for` structure is unchanged

### Requirement: Java format gate on changed shader source

Because `check_java_format.py` is an incremental ratchet against `origin/main`, any modification to the shader source MUST converge all of that file's existing format issues in the same atomic step. `python tools/checks/check_java_format.py --base origin/main` MUST pass, public constant names MUST NOT be renamed, and the gate script SHALL NOT be edited or weakened.

#### Scenario: Format converged
- **WHEN** the changed shader source is compared against `origin/main` and the incremental Java format gate runs
- **THEN** it reports zero diagnostics while indentation, trailing whitespace, import order, line width, K&R braces and constant declarations conform to `docs/development/java-code-format.md`, with all public constant names unchanged

#### Scenario: Unconverged format fails
- **WHEN** the shader source is changed while any of its existing format issues remain
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier

### Requirement: Dual-path runtime acceptance

The repaired shader MUST allow menu and map asset loading on both HotSpot and helper-free native artifacts using local 1.27a assets and a temporary ini with forward-slash paths, with no `IllegalStateException: Bad shader` on either path.

#### Scenario: HotSpot launch loads menu and map
- **WHEN** `desktop:runGame` is launched with local 1.27a assets and a temporary ini including the repository `resources` folder
- **THEN** the OpenGL 3.3 context and shader program are created, audio plays and a `.w3x` map loads, with no `Bad shader` failure in the log

#### Scenario: Helper-free native launch parity
- **WHEN** the same assets and ini are used by a rebuilt helper-free native executable
- **THEN** it emits the same compilable particle vertex shader and reports no `Bad shader` failure, with the frozen `--no-fallback`, versioned metadata and three-platform CI jobs unchanged

### Requirement: Frozen repository constraints unchanged

The repair MUST NOT change the `java-hotswap-shape` main spec Purpose, the ADR 0002 revision, the existing 15 check scripts or their CI steps, `openspec/config.yaml`, `python tools/check_all.py` auto-discovery, the 16-check count, `GATE_DIMENSIONS` 8 dimensions, or the semantics of any other Java source file.

#### Scenario: Frozen inventory verified
- **WHEN** the repository gate suite and strict OpenSpec validation run after the repair
- **THEN** 16 checks are discovered, `GATE_DIMENSIONS` remains 8 dimensions and all frozen markers and change deltas pass

#### Scenario: Frozen item changed
- **WHEN** a frozen check script, CI step, the hot-swap spec Purpose, the ADR 0002 revision or `openspec/config.yaml` is modified
- **THEN** the configuration gate fails with an English diagnostic naming the frozen item
