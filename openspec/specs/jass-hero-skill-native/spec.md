# jass-hero-skill-native Specification

## Purpose

Defines the observable contract for JASS hero-skill natives receiving a null unit handle, so map scripts advance instead of aborting with a wrapped JASS exception, on both HotSpot and helper-free native artifacts.

## Requirements

### Requirement: Null unit handle returns nothing

A hero-skill native SHALL return the nothing value when its unit argument resolves to null, without dereferencing the unit. Selecting a skill on a non-null unit SHALL keep the existing hero-data check and skill-selection call in their original order.

#### Scenario: Null handle does not dereference
- **WHEN** `SelectHeroSkill` is called with a null unit handle during `CreateNeutralHostile`
- **THEN** the call returns the nothing value and no `NullPointerException` from `getHeroData` is thrown

#### Scenario: Non-null handle unchanged
- **WHEN** the same native is called with a valid `CUnit` handle
- **THEN** `getHeroData` is invoked as before and `selectHeroSkill` is called with the same arguments when hero data is present

### Requirement: Map script advances on both artifact paths

With local 1.27a assets and a temporary ini, loading a map with `-loadfile` SHALL NOT abort with `JassException: runThreads() encountered exception` caused by the null unit hero-skill call on either the HotSpot or the helper-free native artifact.

#### Scenario: HotSpot script advances
- **WHEN** the HotSpot startup log with `OrcX02.w3x` is inspected after the repair
- **THEN** the OpenGL 3.3 context and `Loaded` remain present and the `JassNative706_SelectHeroSkill` frame appears zero times

#### Scenario: Native script advances
- **WHEN** the rebuilt helper-free native executable starts with the same assets, ini and map
- **THEN** the OpenGL 3.3 context and `Loaded` remain present, the same `.call` frame is absent, and no `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` is introduced

### Requirement: Native registration and interpreter behavior stay unchanged

The repair SHALL NOT change any method, field or class signature, add types or dependencies, or alter native registration, visitor dispatch and hero-skill logic. Only the null-handle branch of the one native's `call` body and its unused imports MAY differ.

#### Scenario: Signatures unchanged
- **WHEN** `git diff` over the changed Java file is inspected
- **THEN** no signature, constant, native registration or semantic import change appears and the non-null call path remains in its original order

#### Scenario: Change confined to one source file and one docs page
- **WHEN** `git diff --stat` and `git status --porcelain` are inspected
- **THEN** only the one JASS native source file and the matching Chinese explanation docs page carry this change's diff

### Requirement: Frozen gates are converged with an honest naming-conflict checkpoint

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and frozen H1/H2/H3/H4 shape, and MUST stay within the 2000/200 effective-line limits. Every convergent diagnostic of the incremental Java format ratchet SHALL be handled in the same atomic step, and the single non-convergent `FMT_NAMING` diagnostic SHALL be recorded as a human-decision checkpoint rather than bypassed.

#### Scenario: Convergent diagnostics cleared
- **WHEN** `python tools/checks/check_java_format.py --base origin/main`, `python tools/checks/check_java_hotswap_shape.py`, `python tools/checks/check_java_size.py` and `python tools/checks/check_all.py` run
- **THEN** the 249 unused-import and import-order diagnostics are gone, all shape and size gates pass, and the check entry point still reports 16 checks

#### Scenario: Naming conflict is surfaced without a gate bypass
- **WHEN** the format diagnostic distribution for the changed file is inspected before implementation
- **THEN** exactly one `FMT_NAMING` diagnostic for `new War3ID(` is recorded as awaiting human decision, with no `CHECK_JAVA_FORMAT_BASE`, hook-skip, frozen check script edit or invented exemption

### Requirement: Determinism, thread ownership and asset scope preserved

The repair MUST NOT change 20 Hz lockstep determinism, the seeded randomness source, render-thread state ownership or the `Gdx.app.postRunnable()` hand-back. JASS execution remains on the LwjglApplication render thread, and no wall-clock time or thread scheduling is introduced. Supported asset versions remain 1.22-1.32.10 with no 1.33+ models and no Lua.

#### Scenario: Simulation untouched
- **WHEN** `git diff --name-only` over the simulation, ability, behavior, projectile, pathfinding and JASS interpreter packages outside the one native file is inspected
- **THEN** the diff is empty and the 20 Hz fixed-step and render-thread ownership statements in the authoritative project instructions are unchanged

#### Scenario: Asset version scope unchanged
- **WHEN** the authoritative asset-version constraints and the AOT authority section are read
- **THEN** the 1.22-1.32.10 range, the 1.33+ model exclusion, Lua exclusion and the frozen JVM hot-swap source rules are unchanged

### Requirement: AOT acceptance is unblocked without changing the default artifact

Removing the null-unit failure SHALL unblock the `graalvm-native-image` measured acceptance work, while the jlink runtime image remains the default artifact until that change's acceptance criteria are met. No native-image configuration, CI job, versioned reachability metadata entry or 16th-gate marker SHALL be required by this repair.

#### Scenario: AOT configuration and gates unchanged
- **WHEN** `git diff` over `desktop/build.gradle`, the versioned `META-INF/native-image/...` directory and `.github/workflows/ci.yml` is inspected and `python tools/checks/check_native_image_config.py` runs
- **THEN** no diff of this change appears in those paths and the 16th configuration gate still reports its inspected item and self-test counts

#### Scenario: Default artifact unchanged
- **WHEN** the documented rollback verdict and the native smoke log are read
- **THEN** `desktop:runtime` (jlink) is still recorded as the default artifact, and promoting the native image remains a separate orchestration decision
