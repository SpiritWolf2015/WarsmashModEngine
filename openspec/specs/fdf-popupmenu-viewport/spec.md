# fdf-popupmenu-viewport Specification

## Purpose

Defines the observable viewport-passing contract for POPUPMENU frame inflation: the delegating branch MUST supply a non-null `Viewport` to its inflate-part before any inset conversion, so menu startup no longer crashes in `GameUI.convertX`, while the frame-inflation return contract, hot-swap source shape, Java format ratchet, dual-path acceptance and frozen repository constraints stay unchanged.

## Requirements

### Requirement: Popup menu part receives a non-null viewport

The POPUPMENU branch of `GameUI.inflate` MUST give its inflate-part a non-null `Viewport` before that part's `run()` executes. The value SHALL be the caller's inflate-local viewport (`GameUI.java:352`, `Viewport viewport2 = this.viewport;`). The part's `viewport2` field MUST NOT be left null at the two `convertX` call sites.

#### Scenario: Popup menu call site supplies the viewport
- **WHEN** `grep -n "GameUIInflatePart3\|inflatePart3.viewport2" core/src/com/etheller/warsmash/parsers/fdf/GameUI.java` and the `git diff` of the POPUPMENU branch are inspected
- **THEN** an assignment of `viewport2` to `inflatePart3.viewport2` appears between the `GameUIInflatePart3` construction and `inflatePart3.run();` at the baseline `GameUI.java:422`, the `inflatedFrame = inflatePart3.inflatedFrame;` write-back is unchanged, and no other branch is modified

#### Scenario: Viewport local is never reassigned
- **WHEN** `grep -nE "^[[:space:]]*Viewport viewport2 *=" core/src/com/etheller/warsmash/parsers/fdf/GameUI.java` and `grep -n "this.viewport *=" core/src/com/etheller/warsmash/parsers/fdf/GameUI.java` are run
- **THEN** only the baseline `GameUI.java:352` initializer appears for the local `viewport2`, with no reassignment of that local anywhere in `inflate`, and only the constructor assignment at `GameUI.java:97` appears for the `final Viewport viewport;` field declared at `GameUI.java:72`, proving `outer.viewport` and the local viewport are the same object at every part call site; the `inflatePart3.viewport2` assignment is the repair on the part's public field and MUST NOT be counted as a local assignment, so the anchored grep still outputs only `:352` after the repair

### Requirement: Inset conversions resolve without a null viewport

`GameUI.convertX` MUST NOT be reached with a null viewport from popup menu inset conversion. The `NullPointerException` naming `"viewport" is null` at `GameUI.convertX(GameUI.java:594)` through `GameUIInflatePart3.run(GameUIInflatePart3.java:142)` MUST NOT appear in the menu startup log.

#### Scenario: No viewport-null NPE in HotSpot log
- **WHEN** the HotSpot `desktop:runGame` log is searched with `grep -c "\"viewport\" is null"` and `grep -c "Viewport.getWorldWidth()"`
- **THEN** both counts are `0`, no stack containing `GameUIInflatePart3.run(GameUIInflatePart3.java:142)` or `GameUI.convertX(GameUI.java:594)` is present, and the OpenGL 3.3 context and TOC load lines remain

#### Scenario: Read-only behavior check confirms the root cause
- **WHEN** a read-only `javac` build plus a temporary Java class constructs a `GameUIInflatePart3` with null arguments, calls `GameUI.convertX` with its `viewport2` field, then assigns a `FitViewport` to that field and calls `convertX` again
- **THEN** the first call reports `Cannot invoke "com.badlogic.gdx.utils.viewport.Viewport.getWorldWidth()" because "viewport" is null` and the field prints `null` after construction, while the second call returns a finite float; the temporary class and script stay out of the repository

### Requirement: Repair stays in the caller

The repair MUST change only the POPUPMENU call site in `GameUI.java`. It SHALL NOT modify any `GameUIInflatePartN` class, SHALL NOT change any constructor, method or field signature, SHALL NOT add types, methods, fields or dependencies, and SHALL NOT rewrite the enum-name dispatch template used in place of a switch.

#### Scenario: Inflate part classes remain untouched
- **WHEN** `git diff -- core/src/com/etheller/warsmash/parsers/fdf/GameUIInflatePart*.java` is inspected and `grep -n "this.viewport2 = viewport2;\|this.inflatedFrame = inflatedFrame;" core/src/com/etheller/warsmash/parsers/fdf/GameUIInflatePart3.java` is run
- **THEN** the diff is empty and the two self-assignments still appear at `GameUIInflatePart3.java:89` and `:90`, with `public Viewport viewport2;` at `:85` and the constructor signature at `:87` byte-identical

#### Scenario: Constructor and dispatch signatures unchanged
- **WHEN** `grep -cE "new (com\.etheller\.warsmash\.parsers\.fdf\.)?GameUIInflatePart[0-9]+\(" core/src/com/etheller/warsmash/parsers/fdf/GameUI.java`, `grep -n "final Object _sw2\|((Enum<?>) _sw2).name().equals"` and the `git diff --numstat` of the changed file are inspected
- **THEN** the qualification-invariant call-site count remains `21`, the `final Object _sw2` dispatch head is unchanged, and the diff introduces no new type, method, field, import or signature change

### Requirement: Frame inflation contract unchanged

The repaired branch MUST keep the return propagation and post-processing restored by the preceding change: `inflate` SHALL still return a non-null `UIFrame` for part-delegated branches, the `if (inflatedFrame != null)` guard and the single `GameUIInflatePart13` post-processing call SHALL remain, and `createFrame`, `createSimpleFrame`, `createFrameByType` and `getFrameByName` SHALL keep their signatures and return semantics.

#### Scenario: Return propagation and post-processing unchanged
- **WHEN** `grep -c "inflatedFrame = " core/src/com/etheller/warsmash/parsers/fdf/GameUI.java`, `grep -n "if (inflatedFrame != null)"` and the diff of the post-processing block (baseline `GameUI.java:543-550`) are inspected
- **THEN** the `28` baseline hits (20 part write-backs, 5 non-part assignments, 3 declarations) keep their count, the guard at `GameUI.java:543` is present, and `GameUIInflatePart13` is still invoked exactly once at baseline `GameUI.java:550` with unchanged arguments

#### Scenario: Menu frame creation methods unchanged
- **WHEN** `git diff -- core/src/com/etheller/warsmash/parsers/fdf/GameUI.java` is inspected and `grep -n "createFrame(\|createSimpleFrame(\|createFrameByType(\|getFrameByName("` is run
- **THEN** only the POPUPMENU branch statement differs, the four signatures are byte-identical, and `MenuUI.java`, `MenuUIMainPart1.java`, the `fdfparser` module and `frames/` classes have empty diffs

### Requirement: Hot-swap-compatible source shape preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import. It MUST stay within the 2000/200 effective-line limits and MUST NOT change 20 Hz lockstep determinism, render-thread ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `python tools/checks/check_java_hotswap_shape.py`, `python tools/checks/check_java_size.py` and `check_java_size.analyze(text)` run over the changed Java source
- **THEN** both gates report `[PASS]` with no violation, `GameUI.java` stays at 636 class effective lines and `inflate` stays at 176 effective lines under the single-line repair, the 637 / 177 figures come only from a memory-sample headroom check that is not an implementation option, and `violations_of` is empty

#### Scenario: No structural syntax introduced
- **WHEN** the changed file and its `git diff` are inspected with `grep -nE "\bswitch\b|->|::|record |sealed |permits |import module"`
- **THEN** no new hit appears, and the diff introduces no nested or anonymous type, no new method or field declaration and no class schema change

### Requirement: Java format ratchet remains converged

Any modification to `GameUI.java` MUST keep the whole file at zero format diagnostics in the same atomic step: TAB indentation, no trailing whitespace, one final newline, ≤120 columns, no unused or misordered imports, K&R braces and `} else` on one line. `python tools/checks/check_java_format.py --base origin/main` MUST report zero diagnostics and the gate script SHALL NOT be weakened.

#### Scenario: Format converged
- **WHEN** `GameUI.java` is changed relative to `origin/main` and `python tools/checks/check_java_format.py --base origin/main` plus `check_java_format._check_text(text, clean_java(text), rel)` run
- **THEN** both report zero diagnostics, the TAB-indented assignment keeps the existing single-line layout, and no public method, field or signature was renamed

#### Scenario: Unconverged format fails
- **WHEN** the 83 diagnostics recorded for `GameUIInflatePart3.java` (FMT_UNUSED_IMPORT 68 / FMT_BRACES 6 / FMT_NAMING 5 / FMT_IMPORT_ORDER 3 / FMT_LINE_LENGTH 1) are reintroduced by editing that file, or the gate's embedded true-red self-test samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and `FMT_*` rule identifier, proving the rule set and the incremental base were not weakened and that the part file must stay untouched

### Requirement: Dual-path runtime acceptance

The repaired popup menu inflation MUST let menu startup proceed on HotSpot and helper-free native artifacts with local 1.27a assets and a forward-slash temporary ini, with no `"viewport" is null` NPE or `GameUIInflatePart3.run` stack. Other independently exposed stock issues SHALL remain failure branches; a separate SCROLLBAR / SLIDER stock stack exposed after the repair SHALL go to a subsequent separate change, MUST NOT count as this change's failure and MUST NOT be claimed as passing.

#### Scenario: HotSpot launch no longer fails at popup menu inflation
- **WHEN** `desktop:runGame` is launched with local 1.27a assets and a temporary ini including the repository `resources` folder, and the log is inspected
- **THEN** the OpenGL 3.3 context is created and the log has zero occurrences of `"viewport" is null` and `Viewport.getWorldWidth()`, with any `NoSuchFieldError: java.awt.image.Raster.width` or audio / `.w3x` blockage recorded as a separate failed branch

#### Scenario: Helper-free native launch parity
- **WHEN** the same assets and ini are used by a rebuilt helper-free native executable running under `core/assets`
- **THEN** its log shows the same absence of the viewport NPE and the `GameUIInflatePart3.run` stack, the frozen `--no-fallback`, versioned metadata and three-platform CI jobs remain unchanged, and a `Raster.width` metadata gap, if present, is recorded as a separate failed branch with `desktop:runtime` (jlink) retained as the default artifact

### Requirement: Frozen repository constraints unchanged

The repair MUST NOT change the `java-hotswap-shape` main spec Purpose, the ADR 0002 revision, the existing 15 check scripts or their CI steps, `openspec/config.yaml`, `python tools/check_all.py` auto-discovery, the 16-check count, `GATE_DIMENSIONS` 8 dimensions, `check_encoding.py` baseline or the semantics of any other Java source file.

#### Scenario: Frozen inventory verified
- **WHEN** the repository gate suite and strict OpenSpec validation run after the repair
- **THEN** 16 checks are discovered, `GATE_DIMENSIONS` remains 8 dimensions, `python tools/checks/check_encoding.py` passes and `openspec validate --all --strict --no-interactive` reports no failures

#### Scenario: Frozen item changed
- **WHEN** a frozen check script, the hot-swap main spec Purpose, the ADR 0002 revision section or a frozen marker is modified, removed or weakened, with CI `run` steps and `config.yaml` consistency covered separately by `_ci_errors`, `FROZEN_MARKERS` and CI gates
- **THEN** `check_native_image_config.py` fails through its `FROZEN_MARKERS` / `_frozen_diff_errors` self-test with an English diagnostic naming the frozen item
