# pkware-compression-mode Specification

## Purpose

Defines how PKWARE imploded sectors select their compression mode from the compression header byte, so that asset decompression stays observable, equivalent and compatible with the frozen JVM hot-swap and Java format gates.

## Requirements

### Requirement: Compression mode determined from header byte

The decompression path MUST select its compression mode by comparing the compression header byte with the binary and ASCII byte constants. It MUST NOT force that byte into an enum representation or use enum-name comparison to decide the mode.

#### Scenario: Binary mode sector decompressed
- **WHEN** a compression header declares binary mode and an imploded sector is decompressed
- **THEN** the sector is expanded with raw-byte and back-reference handling and no compression-mode cast failure occurs

#### Scenario: Enum-style comparison removed
- **WHEN** the mode-selection construct is inspected in the repaired source or by a gate
- **THEN** the mode is selected by byte constant equality, with no enum cast, no `.name()` comparison and no intermediate object discriminator

### Requirement: ASCII mode remains unsupported

The repaired source MUST retain the ASCII-mode branch that reports PKWARE ASCII compression is not supported and stops the decompression attempt. The repair SHALL NOT add ASCII expansion behavior.

#### Scenario: ASCII mode encountered
- **WHEN** the ASCII branches of the two mode-selection constructs are inspected in the `git diff` or by a static text check
- **THEN** the check names both occurrences, each still logging the existing English "pkware ascii compression not supported" error and returning, with no new expansion behavior

#### Scenario: ASCII behavior unchanged
- **WHEN** the repaired decompression source is compared with its previous control flow
- **THEN** the ASCII branch still logs and returns, and no new ASCII expansion algorithm or mode value is introduced

### Requirement: Invalid compression mode rejected

A compression mode byte that is neither binary nor ASCII MUST be rejected by the `else` branch of both comparisons with the existing "invalid compression mode" failure. The binary and ASCII constants SHALL keep their existing byte values.

#### Scenario: Unknown mode byte
- **WHEN** the `else` branches of the two byte-equality comparisons are inspected in the `git diff` or by a static text check
- **THEN** the check names both occurrences, each still throwing `PKException("invalid compression mode")` with unchanged error text

#### Scenario: Mode constants unchanged
- **WHEN** the mode constants are read from the repaired source
- **THEN** binary remains `0` and ASCII remains `1`, with no new mode value or enum type added

### Requirement: Decompression equivalence for asset loading

The repaired mode selection MUST preserve existing decompression semantics so that menu assets, string tables and `.w3x` map data load without a compression-mode cast failure on both HotSpot and native artifacts.

#### Scenario: Menu and map assets load
- **WHEN** the game is launched with local 1.27a assets and a temporary ini using forward-slash paths
- **THEN** menu and map resources load without `ClassCastException`, audio plays and a `.w3x` map loads

#### Scenario: HotSpot and native parity
- **WHEN** the same assets are loaded by `desktop:runGame` and by a rebuilt helper-free native executable
- **THEN** both resolve the compression mode identically and neither reports a compression-mode cast failure

### Requirement: Hot-swap-compatible source shape preserved

The mode-selection repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape: equality and `if-else` only, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import, and with no change to class schema, 20 Hz lockstep determinism, render-thread state ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `check_java_hotswap_shape.py` and `check_java_size.py` run over the repaired source
- **THEN** both pass with no new violation and the file stays within the 2000/200 effective-line limits

#### Scenario: No switch reintroduced
- **WHEN** the mode-selection construct is inspected
- **THEN** it uses byte equality plus `if-else` and contains no switch syntax or structural syntax that generates types or synthetic members

### Requirement: Java format gate on changed decompression source

Because `check_java_format.py` is an incremental ratchet against `origin/main`, any modification to the decompression source MUST converge all of that file's existing format issues in the same atomic step. `python tools/checks/check_java_format.py --base origin/main` MUST pass, and the gate script SHALL NOT be edited or weakened.

#### Scenario: Format converged
- **WHEN** the repaired file is changed relative to `origin/main` and the incremental Java format gate runs
- **THEN** it reports zero diagnostics for that file while indentation, import order, line width, K&R braces and naming conform to `docs/development/java-code-format.md`

#### Scenario: Unconverged format fails
- **WHEN** the decompression source is changed while any of its existing format issues remain
- **THEN** the Java format gate fails with an English diagnostic naming the file, line and rule identifier

### Requirement: Frozen repository constraints unchanged

The repair MUST NOT change the `java-hotswap-shape` main spec Purpose, the ADR 0002 revision, the existing 15 check scripts or their CI steps, `python tools/check_all.py` auto-discovery, the 16-check count, `GATE_DIMENSIONS` 8 dimensions, or the semantics of any other Java source file.

#### Scenario: Frozen inventory verified
- **WHEN** the repository gate suite and strict OpenSpec validation run after the repair
- **THEN** 16 checks are discovered, `GATE_DIMENSIONS` remains 8 dimensions and all frozen markers and change deltas pass

#### Scenario: Frozen item changed
- **WHEN** a frozen check script, CI step, the hot-swap spec Purpose or the ADR 0002 revision is modified
- **THEN** the configuration gate fails with an English diagnostic naming the frozen item
