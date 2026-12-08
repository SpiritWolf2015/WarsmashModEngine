# mdlx-chunk-selection Specification

## Purpose

Defines the observable contract for selecting MDX binary chunk handlers: `loadMdx` MUST route each of the 23 integer chunk tags to its existing parsing action by constant equality, MUST NOT cast the boxed `Integer` tag to `Enum`, MUST preserve the unknown-chunk fallback, the MDL text path and the frozen hot-swap shape, Java format ratchet and repository gates, and MUST parse MDX chunks on both HotSpot and helper-free native artifacts.

## Requirements

### Requirement: Integer chunk tags selected by constant equality

`loadMdx` MUST select a chunk handler by comparing the `int` tag returned by `BinaryReader.readTag()` against the existing `private static final int` tag constants with `if (tag == VERS) ... else if (tag == MODL) ...` equality. The `final Object _sw151 = tag;` local and all `(Enum<?>) ... .name()` casts MUST be absent. Loading an MDX stream MUST NOT throw `java.lang.Integer cannot be cast to java.lang.Enum`.

#### Scenario: Enum-style cast replaced by int equality
- **WHEN** the repaired parser source is inspected with `grep -c "final Object _sw151\|(Enum<?>)"` and `grep -n "tag =="` after the diff
- **THEN** the count printed on stdout is `0`, no `Enum` cast or `_sw151` local remains, and the first visible comparison is `if (tag == VERS)` followed by `else if (tag == MODL)`

#### Scenario: MDX chunk parsed by read-only behavior check
- **WHEN** a read-only `javac` build plus a temporary Java class constructs a minimal `ByteBuffer` holding the `MDLX` magic and a `VERS` tag with its size and a non-default version payload (for example 801, since 800 is the field default) and calls `loadMdx` on it
- **THEN** no `ClassCastException` is reported, the observed version equals that non-default payload (`version=801`) and `unknownChunks` is empty, with the temporary class and script kept out of the repository

### Requirement: All twenty-three chunk branches preserved

The 23 branches MUST stay in the existing order `VERS MODL SEQS GLBS MTLS TEXS TXAN GEOS GEOA BONE LITE HELP ATCH PIVT PREM PRE2 CORN RIBB CAMS EVTS CLID FAFX BPOS`, and each MUST invoke exactly its pre-existing action with the same descriptor, target list, `reader` argument and count expression. The repair SHALL NOT add, remove, reorder or re-route any branch.

#### Scenario: Twenty-three branch order unchanged
- **WHEN** `grep -n "tag =="` is run over the repaired `loadMdx` and the resulting lines are compared with the pre-change template strings
- **THEN** exactly 23 comparison lines are printed in the order `VERS MODL SEQS GLBS MTLS TEXS TXAN GEOS GEOA BONE LITE HELP ATCH PIVT PREM PRE2 CORN RIBB CAMS EVTS CLID FAFX BPOS`

#### Scenario: Branch actions and count expressions unchanged
- **WHEN** `git diff -- core/src/com/hiveworkshop/rms/parsers/mdlx/MdlxModel.java` is inspected branch by branch against the recorded action table
- **THEN** each branch still calls the same helper with the same `MdlxBlockDescriptor` and list, and the `size / 132`, `size / 268` and `size / 340` count expressions plus the `CORN` continuation are byte-identical

### Requirement: Unknown chunk fallback unchanged

When no tag constant matches, the `else` branch MUST log the English `Unknown chunk: ` literal followed by a `War3ID` built from `tag`, and MUST append an `MdlxUnknownChunk` built from `reader`, `size` and that `War3ID` to `unknownChunks`. The order of the two statements, the error text and the argument triple SHALL NOT change semantically; fully-qualified names and line splits used only to satisfy the Java format gate are allowed.

#### Scenario: Unknown chunk logged in English
- **WHEN** `grep -n "Unknown chunk:"` is run over the repaired source and the `else` branch is read in the diff
- **THEN** the `Unknown chunk: ` English literal appears once and is unchanged, the log still concatenates a `War3ID` of `tag` (possibly fully qualified or split across lines), and the run-time diagnostic remains English

#### Scenario: Unknown chunk stored in unknownChunks
- **WHEN** `grep -n "MdlxUnknownChunk" core/src/com/hiveworkshop/rms/parsers/mdlx/MdlxModel.java` is run and the diff of the `else` branch is inspected
- **THEN** the append still passes `reader`, `size` and a `War3ID` of `tag` as its three arguments in that order, it follows the log statement, and only fully-qualified-name or line-split writing-layer differences appear

### Requirement: MDL text path and dispatch unchanged

`load()` MUST keep dispatching on the four `MDLX` magic bytes and `loadMdx` MUST keep rejecting a wrong magic with `IllegalStateException("WrongMagicNumber")`. All 24 tag constants MUST keep their values. The MDL text path, its `_sw150` / `_sw149` string-token templates, `saveMdx()` and all helper methods SHALL remain unchanged.

#### Scenario: Magic number dispatch and constants unchanged
- **WHEN** the diff and `grep -n "private static final int\|readTag() != MDLX\|WrongMagicNumber"` are inspected over the repaired file
- **THEN** 24 constant declarations with unchanged character-composed values are printed, the magic check and its English error text are untouched, and `load()` still routes magic bytes to `loadMdx` and other bytes to `loadMdl`

#### Scenario: Mdl text path untouched
- **WHEN** `grep -n "_sw150\|_sw149" core/src/com/hiveworkshop/rms/parsers/mdlx/MdlxModel.java` is run and `git diff` is inspected for the `loadMdl` region
- **THEN** both string-token templates remain with `MdlUtils.TOKEN_*.equals(...)` comparisons, the diff contains no `loadMdl` or `saveMdx` semantic change, and no new type, method, field, enum or import appears

### Requirement: Hot-swap-compatible source shape preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import, no class schema change, and no change to 20 Hz lockstep determinism, render-thread state ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `check_java_hotswap_shape.py` and `check_java_size.py` run over the changed parser source
- **THEN** both report `[PASS]` with no new violation and the file stays within the 2000/200 effective-line limits

#### Scenario: No structural syntax introduced
- **WHEN** the repaired source and its diff are inspected with `grep -nE "\bswitch\b|->|::|record |sealed |permits |import module"`
- **THEN** there is no new hit beyond the one pre-existing comment-only hit at line 24 (`// switch/case 语句要求取值在编译期确定`), the selection chain consists only of `if-else` and integer equality, and `check_java_hotswap_shape.scan` reports no structural change

### Requirement: Java format gate on changed parser source

Any modification to `MdlxModel.java` MUST converge the whole file's recorded format issues (FMT_BRACES 57 / FMT_NAMING 15 / FMT_IMPORT_ORDER 1 / FMT_LINE_LENGTH 1) in the same atomic step, using writing-layer-only equivalents for `METHOD_DECL` naming misjudgements. `python tools/checks/check_java_format.py --base origin/main` MUST report zero diagnostics and the gate script SHALL NOT be weakened.

#### Scenario: Format converged
- **WHEN** the repaired file is changed relative to `origin/main` and the incremental Java format gate runs with `--base origin/main`
- **THEN** `_check_text(text, clean_java(text), rel)` and the gate report zero diagnostics, TAB indentation, one final newline, `} else` on the same line and ordered import groups are in place, and no method or field was renamed

#### Scenario: Unconverged format fails
- **WHEN** any of the 74 recorded issues is reintroduced or the gate's embedded true-red self-test samples are evaluated
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and `FMT_*` rule identifier, proving the rule set was not weakened

### Requirement: Dual-path runtime acceptance

The repaired parser MUST let MDX chunks be parsed on both HotSpot and helper-free native artifacts using local 1.27a assets and a temporary ini with forward-slash paths: the log MUST NOT contain `java.lang.Integer cannot be cast to java.lang.Enum` or a `Catching` record with `MdlxModel.loadMdx` in its stack. Unrelated `LOGGER.catching` sites MUST NOT be counted. Other pre-existing blockers MAY still prevent audio or `.w3x` loading and MUST be recorded as a failed branch.

#### Scenario: HotSpot launch parses MDX chunks
- **WHEN** `desktop:runGame` is launched with local 1.27a assets and a temporary ini including the repository `resources` folder
- **THEN** `grep -c "Integer cannot be cast"` over the log prints `0`, `grep -A12 "Catching" <log> | grep -c "MdlxModel.loadMdx"` prints `0`, no `ClassCastException` at `MdlxModel.loadMdx(MdlxModel.java:...)` is recorded, and any remaining `GameUIInflatePart8` NPE is written down as a separate pre-existing issue

#### Scenario: Helper-free native launch parity
- **WHEN** the same assets and ini are used by a rebuilt helper-free native executable
- **THEN** the same two counts print `0` for the same log patterns, with the frozen `--no-fallback`, versioned metadata and three-platform CI jobs unchanged, and any `GlyphLayout$GlyphRun` metadata gap recorded as a separate pre-existing issue

### Requirement: Frozen repository constraints unchanged

The repair MUST NOT change the `java-hotswap-shape` main spec Purpose, the ADR 0002 revision, the existing 15 check scripts or their CI steps, `openspec/config.yaml`, `python tools/check_all.py` auto-discovery, the 16-check count, `GATE_DIMENSIONS` 8 dimensions, or the semantics of any other Java source file.

#### Scenario: Frozen inventory verified
- **WHEN** the repository gate suite and strict OpenSpec validation run after the repair
- **THEN** 16 checks are discovered, `GATE_DIMENSIONS` remains 8 dimensions and all frozen markers and change deltas pass

#### Scenario: Frozen item changed
- **WHEN** a frozen check script, CI step, the hot-swap spec Purpose, the ADR 0002 revision or `openspec/config.yaml` is modified
- **THEN** the configuration gate fails with an English diagnostic naming the frozen item
