# unit-type-instance-return Specification

## Purpose

Defines the observable contract for returning the unit type instance constructed on first use, so map loading proceeds past unit creation on both HotSpot and helper-free native artifacts without a null unit type.

## Requirements

### Requirement: Unit type instance constructed on first use is returned

When a unit type is absent from the cache, the construction part SHALL build it and the caller SHALL return that newly built instance to `create` instead of the stale null local value. The cache and legacy-name maps written by the part SHALL remain unchanged.

#### Scenario: First construction returns non-null
- **WHEN** `getUnitTypeInstance` is called for a type absent from `unitIdToUnitType` during a map load on either artifact
- **THEN** it returns the `CUnitType` built by the construction part, and `create` reads `getMaxLife()` without a null failure

#### Scenario: Cached construction unchanged
- **WHEN** `getUnitTypeInstance` is called for a type already present in `unitIdToUnitType`
- **THEN** the cached instance is returned and the construction part is not run a second time

### Requirement: Map loading advances past unit creation

Loading a map with `-loadfile` SHALL NOT abort with a `NullPointerException` from `CUnitType.getMaxLife()` in `CUnitData.create` on either the HotSpot or the helper-free native artifact, with local 1.27a assets and a temporary ini.

#### Scenario: HotSpot map loading advances
- **WHEN** the HotSpot startup log with `-loadfile D:/soft/game/war3/1.27a/Maps/Campaign/OrcX02.w3x` is inspected
- **THEN** the OpenGL 3.3 context and the `Loaded` lines remain present, and `Exception in thread` with the null-unit-type stack appears zero times

#### Scenario: Native map loading advances
- **WHEN** the rebuilt helper-free native executable starts with the same assets, ini and map
- **THEN** the OpenGL 3.3 context and the `Loaded` lines remain present, the null-unit-type `Exception in thread` appears zero times, and no `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` is introduced

### Requirement: Signatures and unit data behavior stay unchanged

The repair SHALL NOT change any method, field or class signature, add types or dependencies, or alter the field reads, cache writes and construction logic of the part. Only the construction branch of `getUnitTypeInstance` MAY differ.

#### Scenario: Signatures unchanged
- **WHEN** `git diff` over the changed Java file is inspected
- **THEN** no signature, constant, import or cache-write change appears, and `return unitTypeInstance;` remains the method's return statement

#### Scenario: Change confined to one source file and one docs page
- **WHEN** `git diff --stat` and `git status --porcelain` are inspected
- **THEN** only `CUnitData.java` and `docs/explanation/simulation.md` carry this change's diff, with no FDF/TOC, ini, MPQ/CASC, map asset, shader, build file or native metadata file appearing

### Requirement: Hot-swap-compatible source shape and format ratchet preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type, module import or class schema change, and MUST keep `getUnitTypeInstance` at or below 200 effective lines. Any modification to that file MUST keep its whole recorded format diagnostics at zero.

#### Scenario: Shape, size and format gates pass
- **WHEN** `python tools/checks/check_java_hotswap_shape.py`, `python tools/checks/check_java_size.py`, `python tools/checks/check_java_format.py --base origin/main` and `python tools/check_all.py` run
- **THEN** all pass with no violation, 16 checks / 0 issues, and `getUnitTypeInstance` stays at or below 200 effective lines

#### Scenario: Unconverged format fails
- **WHEN** any recorded baseline format diagnostic is reintroduced or the gate's embedded true-red samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier, proving the rule set and incremental base were not weakened

### Requirement: Determinism, thread ownership and asset scope preserved

The repair MUST NOT change 20 Hz lockstep determinism, the seeded randomness source, render-thread state ownership or the `Gdx.app.postRunnable()` hand-back. Unit type construction remains on the render-thread map loading path, and no wall-clock time, unseeded randomness or thread scheduling is introduced. Supported asset versions remain 1.22-1.32.10 with no 1.33+ models and no Lua.

#### Scenario: Simulation semantics untouched
- **WHEN** `git diff --name-only` over `CSimulation`, abilities, behaviors, combat, projectiles, pathfinding and JASS packages is inspected
- **THEN** the diff is empty and the 20 Hz fixed-step and render-thread ownership statements in the authoritative project instructions are unchanged

#### Scenario: Asset version scope unchanged
- **WHEN** the authoritative asset-version constraints and the AOT authority section are read
- **THEN** the 1.22-1.32.10 range, the 1.33+ model exclusion, Lua exclusion and the frozen JVM hot-swap source rules are unchanged

### Requirement: AOT acceptance is unblocked without changing the default artifact

Removing the null-unit-type failure SHALL unblock the `graalvm-native-image` measured acceptance and smoke work, while the jlink runtime image remains the default artifact until that change's acceptance criteria are met. No native-image configuration, CI job, versioned reachability metadata entry or 16th-gate marker SHALL be required by this repair.

#### Scenario: AOT configuration and gates unchanged
- **WHEN** `git diff` over `desktop/build.gradle`, the versioned `META-INF/native-image/...` directory and `.github/workflows/ci.yml` is inspected and `python tools/checks/check_native_image_config.py` runs
- **THEN** no diff of this change appears in those paths and the 16th configuration gate still reports 161 inspected items and 29 self-test cases

#### Scenario: Default artifact unchanged
- **WHEN** the documented rollback verdict and the native smoke log are read
- **THEN** `desktop:runtime` (jlink) is still recorded as the default artifact, and promoting the native image remains a separate orchestration decision
