# battlenet-ui-panel-initialization Specification

## Purpose

Defines the observable contract for Battle Net UI construction when FDF definitions do not provide every optional account panel, so the menu initializes without a null-panel crash on both HotSpot and helper-free native artifacts.

## Requirements

### Requirement: Undefined Battle Net panels do not abort menu construction

Menu construction SHALL tolerate optional account panels that are absent from the loaded FDF/TOC and external War3 assets. Initial visibility SHALL be applied only to panels that resolve; an unresolved panel SHALL NOT throw and SHALL NOT prevent the remaining menu frames from being built.

#### Scenario: HotSpot menu startup advances
- **WHEN** the HotSpot menu startup log is inspected with local 1.27a assets and a temporary ini
- **THEN** `WarsmashGdxMenuScreen` still reports `Loaded`, and no `NullPointerException` with a `BattleNetUI` constructor frame appears in the `MenuUIMainPart1` / `MenuUI.main` stack chain

#### Scenario: Native menu startup advances
- **WHEN** the helper-free native executable starts with the same assets and ini after its AOT metadata chain is complete
- **THEN** the OpenGL 3.3 context and the `Loaded` line remain present, no `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` is introduced, and no `BattleNetUI` constructor NPE aborts the menu

### Requirement: Resolved frames keep their existing behavior

The repair SHALL NOT change how resolved frames are created, registered or made visible. Frame lookup and creation signatures and their return semantics SHALL remain unchanged, and only the constructor's null handling MAY differ.

#### Scenario: Lookup and creation contract unchanged
- **WHEN** `git diff` over the FDF frame-inflation code and the frame-name lookup implementation is inspected
- **THEN** the diff is empty and the existing `getFrameByName` / `createFrame` signatures and name-to-frame registration are byte-identical

#### Scenario: Change confined to one file
- **WHEN** `git diff --stat` of the change is inspected
- **THEN** only the Battle Net UI constructor source file is modified, with no added type, method, field or dependency and no signature change

### Requirement: FDF definitions and game assets stay untouched

The repair SHALL NOT add or edit FDF/TOC frame definitions, `GameUIInflatePartN` classes, `MenuUI.java`, ini files or any War3 asset. Supported asset versions remain 1.22–1.32.10 with no 1.33+ models and no Lua.

#### Scenario: Asset and FDF invariants
- **WHEN** `git status --porcelain` and `git diff --name-only` are inspected after the repair
- **THEN** no FDF/TOC, ini, MPQ/CASC or map asset file appears, and the ini paths still use forward slashes

#### Scenario: Asset version scope unchanged
- **WHEN** the authoritative asset-version constraints and the AOT authority section are read
- **THEN** the 1.22–1.32.10 range, the 1.33+ model exclusion and the frozen JVM hot-swap source rules are unchanged

### Requirement: Hot-swap-compatible source shape preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type, module import or class schema change, and MUST stay within the 2000/200 effective-line limits. It MUST NOT change 20 Hz lockstep determinism, render-thread state ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `python tools/checks/check_java_hotswap_shape.py`, `python tools/checks/check_java_size.py` and `python tools/check_all.py` run
- **THEN** all pass with no violation, with 16 checks and 0 issues, and the changed file stays under the effective-line limits

#### Scenario: No structural syntax introduced
- **WHEN** the changed file and its `git diff` are inspected for `switch`, `->`, `::`, `record `, `sealed `, `permits ` and `import module`
- **THEN** no new hit appears, and the diff introduces no nested or anonymous type and no method or field declaration

### Requirement: Java format ratchet converges atomically

Any modification to the Battle Net UI constructor source MUST converge the whole file's recorded format diagnostics in the same atomic step: TAB indentation, no trailing whitespace, one final newline, ≤120 columns, no unused or misordered imports, K&R braces and `} else` on one line. `python tools/checks/check_java_format.py --base origin/main` MUST report zero diagnostics and the gate script SHALL NOT be weakened.

#### Scenario: Format converged
- **WHEN** the file is changed relative to `origin/main` and `python tools/checks/check_java_format.py --base origin/main` runs
- **THEN** it reports zero diagnostics for all changed handwritten Java files, with no public method, field or signature renamed

#### Scenario: Unconverged format fails
- **WHEN** any recorded baseline format diagnostic is reintroduced or the gate's embedded true-red samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier, proving the rule set and incremental base were not weakened

### Requirement: AOT acceptance is unblocked without changing the default artifact

Removing the null-panel crash SHALL unblock the `graalvm-native-image` smoke and profile-guided acceptance work, while the jlink runtime image remains the default artifact until that change's acceptance criteria are met. No native-image configuration, CI job or versioned reachability metadata entry SHALL be required by this repair.

#### Scenario: AOT configuration unchanged
- **WHEN** `git diff` over `desktop/build.gradle`, the versioned `META-INF/native-image/...` directory and `.github/workflows/ci.yml` is inspected
- **THEN** the diff is empty for those paths and the 16th configuration gate still reports 161 inspected items

#### Scenario: Default artifact unchanged
- **WHEN** the documented rollback verdict and the native smoke log are read
- **THEN** `desktop:runtime` (jlink) is still recorded as the default artifact, and promoting the native image remains a separate orchestration decision
