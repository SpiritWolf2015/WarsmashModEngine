# geometry-emitter-type-dispatch Specification

## Purpose

Defines the observable contract for dispatching geometry emitter buffer and shader binding by integer emitter type constants, so menu rendering proceeds without an Integer-to-Enum cast failure on both HotSpot and helper-free native artifacts.

## Requirements

### Requirement: Emitter type dispatch uses integer constants

The emitter type is an integer (`EMITTER_PARTICLE2 = 0`, `EMITTER_RIBBON = 1`, `EMITTER_SPLAT = 2`, with `EMITTER_SPN = 4` handled by the early return). Buffer and shader binding SHALL be selected by comparing that integer with the constants, not by casting it to an enum or comparing enum names.

#### Scenario: No enum cast remains
- **WHEN** the changed render dispatch and its `git diff` are inspected for `Enum<?>` casts, `.name().equals(...)` and the `_sw39` placeholder
- **THEN** no such expression remains in the dispatch, and the diff introduces no enum, switch, lambda, method reference or new type

#### Scenario: Constant comparisons cover every branch
- **WHEN** the dispatch is inspected for the branch order
- **THEN** the particle2, ribbon and splat branches compare the integer emitter type against their constants in that order, and the final fallback still binds the UBR emitter

### Requirement: Menu rendering advances on both artifact paths

The menu render loop SHALL NOT abort with `ClassCastException: class java.lang.Integer cannot be cast to class java.lang.Enum` on either the HotSpot or the helper-free native artifact, with local 1.27a assets and a temporary ini.

#### Scenario: HotSpot render advances
- **WHEN** the HotSpot menu startup log is inspected
- **THEN** `WarsmashGdxMenuScreen` still reports `Loaded`, the OpenGL 3.3 context is created, the model-loading lines remain present, and `ClassCastException` with an `Integer`/`Enum` message appears zero times

#### Scenario: Native render advances
- **WHEN** the helper-free native executable starts with the same assets and ini
- **THEN** the OpenGL 3.3 context and the `Loaded` line remain present, `ClassCastException` appears zero times, and no `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` is introduced

### Requirement: Dispatch targets and constants stay byte-identical

The repair SHALL NOT change the emitter type constants, the geometry emitter type accessor, the four buffer/shader binding pairs, the shader source or any method, field or class signature. Only the dispatch expressions and their file's format layout MAY differ.

#### Scenario: Constants and bindings unchanged
- **WHEN** `git diff` over the changed file is inspected and the constant declarations and binding call sites are counted
- **THEN** the constant values `0`, `1`, `2`, `4` are unchanged, the four binding call pairs are still present in the same order, and the diff contains no signature or import change

#### Scenario: Change confined to one source file and one docs page
- **WHEN** `git diff --stat` and `git status --porcelain` are inspected
- **THEN** only the geometry emitter dispatch source file and the matching rendering-pipeline docs page are modified, with no FDF/TOC, ini, MPQ/CASC, map asset, shader or build file appearing

### Requirement: Hot-swap-compatible source shape and format ratchet preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type, module import or class schema change, and MUST stay within the 2000/200 effective-line limits. Any modification to that file MUST converge its whole recorded format diagnostics in the same atomic step.

#### Scenario: Shape, size and format gates pass
- **WHEN** `python tools/checks/check_java_hotswap_shape.py`, `python tools/checks/check_java_size.py`, `python tools/checks/check_java_format.py --base origin/main` and `python tools/check_all.py` run
- **THEN** all pass with no violation, 16 checks / 0 issues, the changed file stays under the effective-line limits, and the format baseline covers TAB indentation, trailing whitespace, one final newline, ≤120 columns, unused or misordered imports, K&R braces and `} else` on one line

#### Scenario: Unconverged format fails
- **WHEN** any recorded baseline format diagnostic is reintroduced or the gate's embedded true-red samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier, proving the rule set and incremental base were not weakened

### Requirement: Determinism and thread ownership preserved

The repair MUST NOT change 20 Hz lockstep determinism, the seeded randomness source, render-thread state ownership or the `Gdx.app.postRunnable()` hand-back. State changes and binding calls remain on the LwjglApplication render thread, and no wall-clock time or thread scheduling is introduced.

#### Scenario: Simulation untouched
- **WHEN** `git diff --name-only` over the simulation, ability, behavior, projectile, pathfinding and JASS packages is inspected
- **THEN** the diff is empty and the 20 Hz fixed-step and render-thread ownership statements in the authoritative project instructions are unchanged

#### Scenario: Asset version scope unchanged
- **WHEN** the authoritative asset-version constraints and the AOT authority section are read
- **THEN** the 1.22–1.32.10 range, the 1.33+ model exclusion, Lua exclusion and the frozen JVM hot-swap source rules are unchanged

### Requirement: AOT acceptance is unblocked without changing the default artifact

Removing the cast failure SHALL unblock the `graalvm-native-image` smoke and profile-guided acceptance work, while the jlink runtime image remains the default artifact until that change's acceptance criteria are met. No native-image configuration, CI job, versioned reachability metadata entry or 16th-gate marker SHALL be required by this repair.

#### Scenario: AOT configuration and gates unchanged
- **WHEN** `git diff` over `desktop/build.gradle`, the versioned `META-INF/native-image/...` directory and `.github/workflows/ci.yml` is inspected and `python tools/checks/check_native_image_config.py` runs
- **THEN** no diff of this change appears in those paths and the 16th configuration gate still reports 161 inspected items with 29 self-test cases

#### Scenario: Default artifact unchanged
- **WHEN** the documented rollback verdict and the native smoke log are read
- **THEN** `desktop:runtime` (jlink) is still recorded as the default artifact, and promoting the native image remains a separate orchestration decision
