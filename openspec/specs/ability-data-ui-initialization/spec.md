# ability-data-ui-initialization Specification

## Purpose

Defines the observable contract for initializing the ability data UI construction part with its field-key constants and runtime context, so map loading passes ability UI construction without a null hotkey on both HotSpot and helper-free native artifacts.

## Requirements

### Requirement: Ability data UI part receives its context

The ability data UI construction part SHALL hold non-null values for its field-key and runtime context fields before `run()` executes, including the normal/turn-off/learn hotkey keys and the object data and alias values. The caller SHALL inject them through the part's public fields rather than through self-assignment inside the part constructor.

#### Scenario: No self-assignment remains
- **WHEN** the part constructor and its `git diff` are inspected for `this.X = X` patterns
- **THEN** all self-assignments are gone, the constructor signature is unchanged, and no field, method or type is added

#### Scenario: Context injected before run
- **WHEN** the ability data UI call site is inspected and the part's public field assignments are counted
- **THEN** every previously self-assigned field is assigned from constants or values available at that call site before `run()` is invoked, and the invocation order is unchanged

### Requirement: Map loading advances past ability UI construction

Loading a map with `-loadfile` SHALL NOT abort with a `NullPointerException` from `StringKey.hashCode` in the ability data UI path on either the HotSpot or the helper-free native artifact, with local 1.27a assets and a temporary ini.

#### Scenario: HotSpot map loading advances
- **WHEN** the HotSpot startup log with `-loadfile D:/soft/game/war3/1.27a/Maps/Campaign/OrcX02.w3x` is inspected
- **THEN** the OpenGL 3.3 context and the `Loaded` line remain present and `Exception in thread` with the null-hotkey stack appears zero times

#### Scenario: Native map loading advances
- **WHEN** the rebuilt helper-free native executable starts with the same assets, ini and map
- **THEN** the OpenGL 3.3 context and the `Loaded` line remain present, the null-hotkey `Exception in thread` appears zero times, and no `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` is introduced

### Requirement: Signatures and ability data behavior stay unchanged

The repair SHALL NOT change any method, field or class signature, add types or dependencies, or alter the field reads, hotkey parsing, icon and tooltip construction logic inside `run()`. Only the part constructor body and its call site MAY differ.

#### Scenario: Signatures unchanged
- **WHEN** `git diff` over the two changed Java files is inspected
- **THEN** no signature, constant or semantic import change appears, and the field-read calls in `run()` remain in their original order

#### Scenario: Change confined to two source files and one docs page
- **WHEN** `git diff --stat` and `git status --porcelain` are inspected
- **THEN** only the two ability data UI source files and the matching rendering-pipeline docs page carry this change's diff, with no FDF/TOC, ini, MPQ/CASC, map asset, shader, build file or native metadata file appearing

### Requirement: Hot-swap-compatible source shape and format ratchet preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type, module import or class schema change, and MUST stay within the 2000/200 effective-line limits. Any modification to those files MUST converge their whole recorded format diagnostics in the same atomic step.

#### Scenario: Shape, size and format gates pass
- **WHEN** `python tools/checks/check_java_hotswap_shape.py`, `python tools/checks/check_java_size.py`, `python tools/checks/check_java_format.py --base origin/main` and `python tools/check_all.py` run
- **THEN** all pass with no violation, 16 checks / 0 issues, and both changed files stay under the effective-line limits

#### Scenario: Unconverged format fails
- **WHEN** any recorded baseline format diagnostic is reintroduced or the gate's embedded true-red samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier, proving the rule set and incremental base were not weakened

### Requirement: Determinism, thread ownership and asset scope preserved

The repair MUST NOT change 20 Hz lockstep determinism, the seeded randomness source, render-thread state ownership or the `Gdx.app.postRunnable()` hand-back. Ability data UI construction remains on the LwjglApplication render thread, and no wall-clock time or thread scheduling is introduced. Supported asset versions remain 1.22–1.32.10 with no 1.33+ models and no Lua.

#### Scenario: Simulation untouched
- **WHEN** `git diff --name-only` over the simulation, ability, behavior, projectile, pathfinding and JASS packages is inspected
- **THEN** the diff is empty and the 20 Hz fixed-step and render-thread ownership statements in the authoritative project instructions are unchanged

#### Scenario: Asset version scope unchanged
- **WHEN** the authoritative asset-version constraints and the AOT authority section are read
- **THEN** the 1.22–1.32.10 range, the 1.33+ model exclusion, Lua exclusion and the frozen JVM hot-swap source rules are unchanged

### Requirement: AOT acceptance is unblocked without changing the default artifact

Removing the null-hotkey failure SHALL unblock the `graalvm-native-image` smoke and profile-guided acceptance work, while the jlink runtime image remains the default artifact until that change's acceptance criteria are met. No native-image configuration, CI job, versioned reachability metadata entry or 16th-gate marker SHALL be required by this repair.

#### Scenario: AOT configuration and gates unchanged
- **WHEN** `git diff` over `desktop/build.gradle`, the versioned `META-INF/native-image/...` directory and `.github/workflows/ci.yml` is inspected and `python tools/checks/check_native_image_config.py` runs
- **THEN** no diff of this change appears in those paths and the 16th configuration gate still reports its inspected item and self-test counts

#### Scenario: Default artifact unchanged
- **WHEN** the documented rollback verdict and the native smoke log are read
- **THEN** `desktop:runtime` (jlink) is still recorded as the default artifact, and promoting the native image remains a separate orchestration decision
