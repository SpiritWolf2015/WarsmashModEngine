# fdf-frame-inflation Specification

## Purpose

Defines the observable contract for FDF frame inflation: `GameUI.inflate` MUST return a non-null `UIFrame` for every supported frame class and frame type, including branches that delegate to inflate-part classes, so nested frames, name-to-frame registration and set-point pinning resolve without a null child crash on both HotSpot and helper-free native artifacts.

## Requirements

### Requirement: Inflate returns a frame for every supported branch

`GameUI.inflate` MUST return a non-null `UIFrame` for every supported `FrameClass` / `FrameType` combination. Branches that delegate construction to inflate-part classes MUST propagate the constructed frame back into the caller's return value; a write to a part's own field SHALL NOT be treated as propagating the result. Callers MUST NOT receive null from `inflate`.

#### Scenario: Part-delegated branches propagate their frames
- **WHEN** the repaired `GameUI.java` is inspected with `grep -n` and `git diff` over the `inflate` method body
- **THEN** every one of the 20 in-branch inflate-part call sites is followed by an assignment to `inflatedFrame`, and the `UIFrame inflatedFrame = null;` declaration and `return inflatedFrame;` statement remain present (pre-repair baseline `GameUI.java:378` and `:587`; line numbers shift after the format convergence)

#### Scenario: Null inflated child no longer crashes button inflation
- **WHEN** the HotSpot menu startup log is inspected for frame-inflation failures
- **THEN** no `java.lang.NullPointerException` with `"inflatedChild" is null` appears at `GameUIInflatePart8.run(GameUIInflatePart8.java:110)`, and the `GameUI.inflate` / `MenuUI.main(MenuUI.java:342)` stack chain no longer terminates in that exception

### Requirement: Return propagation stays inside the caller

The repair MUST restore the return value at the call sites in `GameUI.java` only. It SHALL NOT modify any `GameUIInflatePartN` class, SHALL NOT change any method or field signature, SHALL NOT add types, methods, fields or dependencies, and SHALL NOT rewrite the enum-name dispatch template used in place of a switch.

#### Scenario: Inflate part classes remain untouched
- **WHEN** `git diff -- core/src/com/etheller/warsmash/parsers/fdf/GameUIInflatePart*.java` is inspected and `grep -n "inflatedFrame" core/src/com/etheller/warsmash/parsers/fdf/GameUIInflatePart8.java` is run
- **THEN** the diff is empty, `GameUIInflatePart8.java:146` still assigns `inflatedFrame = glueButtonFrame;`, and `GameUIInflatePart7.java:153` still assigns `inflatedFrame = backdropFrame;`

#### Scenario: Inflate call sites and switch template unchanged
- **WHEN** `grep -cE "new (com\.etheller\.warsmash\.parsers\.fdf\.)?GameUIInflatePart[0-9]+\(" core/src/com/etheller/warsmash/parsers/fdf/GameUI.java` and the diff of the dispatch head are inspected
- **THEN** the qualification-invariant call-site count remains 21 including the single post-processing `GameUIInflatePart13` call (pre-repair baseline `GameUI.java:581`, whose class-name spelling alone is qualified by the format convergence), the `final Object _sw2 = frameDefinition.getFrameClass();` enum-name dispatch template (baseline `GameUI.java:382-383`) is unchanged, and `git diff` shows no added type, method, field or import

### Requirement: Frame name registration and set-point pinning resolve

Once `inflate` returns a frame, its existing post-processing MUST run: width, height, anchors, set points and the `nameToFrame` registration SHALL be applied. `getFrameByName` MUST resolve set-point targets that were previously missing, and the `Failing to pin` error MUST NOT be produced for those frames.

#### Scenario: Post-processing runs for inflated frames
- **WHEN** the post-processing block (pre-repair baseline `GameUI.java:574-582`) and `GameUIInflatePart13.java:101-140` are inspected with `grep -n` and their diff is reviewed
- **THEN** the `if (inflatedFrame != null)` guard, the single `GameUIInflatePart13` post-processing call (baseline `GameUI.java:581`, semantically unchanged with only its class-name spelling qualified) and the `this.outer.nameToFrame.put(frameDefinition.getName(), inflatedFrame);` at `GameUIInflatePart13.java:139` remain, so the post-processing path is now reached for the part-delegated branches

#### Scenario: Realm pin failure absent from HotSpot log
- **WHEN** the HotSpot startup log is searched with `grep -c "Failing to pin RealmListContainer to RealmSelectMessage"`
- **THEN** the count is `0`, and `GameUIInflatePart13.java:126` no longer emits that error for the observed `RealmListContainer` set point

### Requirement: Menu frame creation contract unchanged

`GameUI.createFrame`, `createSimpleFrame`, `createFrameByType` and `getFrameByName` SHALL keep their signatures and return semantics, and `MenuUI.main(MenuUI.java:342)` SHALL continue to build the main menu through `createFrame`. The repair MUST NOT alter FDF/TOC parsing, frame control classes or `MenuUI.java`.

#### Scenario: Caller methods unchanged
- **WHEN** `git diff` over `GameUI.java` is inspected and `grep -n` is run for `createFrame(`, `createSimpleFrame(`, `createFrameByType(` and `getFrameByName(`
- **THEN** only statements inside `inflate` plus its format-convergence layout differ, the four signatures are byte-identical, and `MenuUI.java`, the `fdfparser` module and `frames/` classes have empty diffs

#### Scenario: Menu screen advances past frame inflation
- **WHEN** the HotSpot startup log is inspected after the repair
- **THEN** `WarsmashGdxMenuScreen` still reports `Loaded`, the TOC files `UI\FrameDef\FrameDef.toc` and `UI\FrameDef\SmashFrameDef.toc` still load, and no exception with `GameUI.createFrame` in its stack aborts `MenuUI.main`

### Requirement: Hot-swap-compatible source shape preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import. It MUST stay within the 2000/200 effective-line limits and MUST NOT change 20 Hz lockstep determinism, render-thread ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `python tools/checks/check_java_hotswap_shape.py` and `python tools/checks/check_java_size.py` run over the changed Java source
- **THEN** both pass with no violation, `GameUI.java` stays under 2000 effective lines and `inflate` stays at or under 200 effective lines

#### Scenario: No structural syntax introduced
- **WHEN** the changed file and its `git diff` are inspected with `grep -nE "\bswitch\b|->|::|record |sealed |permits |import module"`
- **THEN** no new hit appears, and the diff introduces no nested or anonymous type, no new method or field declaration and no class schema change

### Requirement: Java format ratchet converges atomically

Any modification to `GameUI.java` MUST converge the whole file's recorded format diagnostics in the same atomic step: TAB indentation, no trailing whitespace, one final newline, ≤120 columns, no unused or misordered imports, K&R braces and `} else` on one line. `python tools/checks/check_java_format.py --base origin/main` MUST report zero diagnostics and the gate script SHALL NOT be weakened.

#### Scenario: Format converged
- **WHEN** `GameUI.java` is changed relative to `origin/main` and `python tools/checks/check_java_format.py --base origin/main` plus `check_java_format._check_text(text, clean_java(text), rel)` run
- **THEN** both report zero diagnostics, the 19 unused imports are gone, the `} else` joins and fully qualified constructor names are in place, and no public method, field or signature was renamed

#### Scenario: Unconverged format fails
- **WHEN** any of the recorded baseline diagnostics (FMT_NAMING 68 / FMT_BRACES 35 / FMT_LINE_LENGTH 21 / FMT_UNUSED_IMPORT 19 / FMT_INDENT 8 / FMT_IMPORT_ORDER 1) are reintroduced, or the gate's embedded true-red self-test samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier, proving the rule set and the incremental base were not weakened

### Requirement: Dual-path runtime acceptance

The repaired frame inflation MUST let menu startup proceed on both HotSpot and helper-free native artifacts using local 1.27a assets and a temporary ini with forward-slash paths, with no `"inflatedChild" is null` NPE and no `Failing to pin RealmListContainer to RealmSelectMessage` error on either path. Other independently exposed stock issues SHALL be reported as remaining failure branches rather than claimed as fixed.

#### Scenario: HotSpot launch no longer fails at inflate
- **WHEN** `desktop:runGame` is launched with local 1.27a assets and a temporary ini including the repository `resources` folder, and the log is inspected
- **THEN** the OpenGL 3.3 context is created and the log has zero occurrences of `"inflatedChild" is null` and `Failing to pin RealmListContainer to RealmSelectMessage`, with any `MdlxModel.java:128` Integer-to-Enum or audio / `.w3x` blockage recorded as a separate failed branch

#### Scenario: Helper-free native launch parity
- **WHEN** the same assets and ini are used by a rebuilt helper-free native executable running under `core/assets`
- **THEN** its log shows the same absence of the inflate NPE and the realm pin failure, the frozen `--no-fallback`, versioned metadata and three-platform CI jobs remain unchanged, and a `GlyphLayout$GlyphRun` metadata gap, if present, is recorded as a separate failed branch with `desktop:runtime` (jlink) retained as the default artifact

### Requirement: Frozen repository constraints unchanged

The repair MUST NOT change the `java-hotswap-shape` main spec Purpose, the ADR 0002 revision, the existing 15 check scripts or their CI steps, `openspec/config.yaml`, `python tools/check_all.py` auto-discovery, the 16-check count, `GATE_DIMENSIONS` 8 dimensions, `check_encoding.py` baseline or the semantics of any other Java source file.

#### Scenario: Frozen inventory verified
- **WHEN** the repository gate suite and strict OpenSpec validation run after the repair
- **THEN** 16 checks are discovered, `GATE_DIMENSIONS` remains 8 dimensions, `python tools/checks/check_encoding.py` passes and `openspec validate --all --strict --no-interactive` reports no failures

#### Scenario: Frozen item changed
- **WHEN** a frozen check script, CI step, the hot-swap spec Purpose, the ADR 0002 revision or `openspec/config.yaml` is modified
- **THEN** `check_native_image_config.py` fails through its `FROZEN_MARKERS` / `_frozen_diff_errors` self-test with an English diagnostic naming the frozen item
