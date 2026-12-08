# object-data-change-application Specification

## Purpose

Defines the observable contract for applying map Object Editor change sets to collapsed unit data, so map loading proceeds past the object-data stage without an unreachable-sentinel failure on both HotSpot and helper-free native artifacts.

## Requirements

### Requirement: Change application terminates on the success path

Applying a supported Object Editor change SHALL complete and continue with the next change instead of throwing an unreachable-sentinel exception. An unsupported variable type SHALL still produce the existing unsupported-type diagnostic.

#### Scenario: Supported type applied
- **WHEN** a change with one of the five supported variable types is applied to a game object
- **THEN** the corresponding field value is written and the application continues with the next change, with no `IllegalStateException` carrying `unreachable`

#### Scenario: Unmatched type still diagnosed
- **WHEN** a change whose variable type matches no dispatch branch is applied
- **THEN** the existing unsupported-type diagnostic remains the observable failure, naming the variable type

### Requirement: Map loading advances on both artifact paths

Loading a map with `-loadfile` SHALL NOT abort with `IllegalStateException: unreachable` in the object-data change application on either the HotSpot or the helper-free native artifact, with local 1.27a assets and a temporary ini.

#### Scenario: HotSpot map loading advances
- **WHEN** the HotSpot startup log with `-loadfile D:/soft/game/war3/1.27a/Maps/Campaign/OrcX02.w3x` is inspected
- **THEN** `WarsmashGdxMenuScreen` still reports `Loaded`, the OpenGL 3.3 context is created, the loader chain passes `runTask11`, and `IllegalStateException: unreachable` appears zero times

#### Scenario: Native map loading advances
- **WHEN** the helper-free native executable starts with the same assets, ini and map
- **THEN** the OpenGL 3.3 context and the `Loaded` line remain present, `IllegalStateException: unreachable` appears zero times, and no `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` is introduced

### Requirement: Dispatch semantics stay unchanged

The repair SHALL NOT change any method, field or class signature, add types or dependencies, or alter the order and value expressions of the five variable-type dispatch branches and their field writes. Only the termination control flow of the change application MAY differ.

#### Scenario: Signatures unchanged
- **WHEN** `git diff` over the changed Java file is inspected
- **THEN** no signature or constant-value changes appear, no type or dependency is added, and the dispatch branch predicates and field-write calls remain in their original order

#### Scenario: Change confined to one source file
- **WHEN** `git diff --stat` and `git status --porcelain` are inspected
- **THEN** only the collapsed object data source file (and at most one matching Chinese docs page) is modified, with no FDF/TOC, ini, MPQ/CASC, map asset, shader, build or CI file appearing

### Requirement: Hot-swap-compatible source shape and format ratchet preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type, module import or class schema change, and MUST stay within the 2000/200 effective-line limits. Any modification to that file MUST converge its whole recorded format diagnostics in the same atomic step.

#### Scenario: Shape, size and format gates pass
- **WHEN** `python tools/checks/check_java_hotswap_shape.py`, `python tools/checks/check_java_size.py`, `python tools/checks/check_java_format.py --base origin/main` and `python tools/check_all.py` run
- **THEN** all pass with no violation, 16 checks / 0 issues, and the changed file stays under the effective-line limits

#### Scenario: Unconverged format fails
- **WHEN** any recorded baseline format diagnostic is reintroduced or the gate's embedded true-red samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier, proving the rule set and incremental base were not weakened

### Requirement: Determinism, thread ownership and asset scope preserved

The repair MUST NOT change 20 Hz lockstep determinism, the seeded randomness source, render-thread state ownership or the `Gdx.app.postRunnable()` hand-back. Object-data change application remains on the LwjglApplication render thread, and no wall-clock time or thread scheduling is introduced. Supported asset versions remain 1.22–1.32.10 with no 1.33+ models and no Lua.

#### Scenario: Simulation untouched
- **WHEN** `git diff --name-only` over the simulation, ability, behavior, projectile, pathfinding and JASS packages is inspected
- **THEN** the diff is empty and the 20 Hz fixed-step and render-thread ownership statements in the authoritative project instructions are unchanged

#### Scenario: Asset version scope unchanged
- **WHEN** the authoritative asset-version constraints and the AOT authority section are read
- **THEN** the 1.22–1.32.10 range, the 1.33+ model exclusion, Lua exclusion and the frozen JVM hot-swap source rules are unchanged

### Requirement: AOT acceptance is unblocked without changing the default artifact

Removing the unreachable-sentinel failure SHALL unblock the `graalvm-native-image` smoke and profile-guided acceptance work, while the jlink runtime image remains the default artifact until that change's acceptance criteria are met. No native-image configuration, CI job, versioned reachability metadata entry or 16th-gate marker SHALL be required by this repair.

#### Scenario: AOT configuration and gates unchanged
- **WHEN** `git diff` over `desktop/build.gradle`, the versioned `META-INF/native-image/...` directory and `.github/workflows/ci.yml` is inspected and `python tools/checks/check_native_image_config.py` runs
- **THEN** no diff of this change appears in those paths and the 16th configuration gate still reports 161 inspected items with 29 self-test cases

#### Scenario: Default artifact unchanged
- **WHEN** the documented rollback verdict and the native smoke log are read
- **THEN** `desktop:runtime` (jlink) is still recorded as the default artifact, and promoting the native image remains a separate orchestration decision
