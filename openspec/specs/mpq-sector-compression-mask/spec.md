# mpq-sector-compression-mask Specification

## Purpose

Defines how MPQ compression-scheme-3 sectors select their decompression type from the single-byte compression mask, so that sector decompression stays observable, equivalent and compatible with the frozen JVM hot-swap and Java format gates.

## Requirements

### Requirement: Sector compression determined by mask byte

The compression-scheme-3 sector decompression path MUST select its decompression type by comparing the compression mask byte with the byte constants. It MUST NOT force that byte into an enum representation, use enum-name comparison, or keep an intermediate object discriminator to decide the type. A sector that declares the deflate mask MUST still be inflated with the existing inflate helper when the scheme-3 path is reached at runtime.

#### Scenario: Deflate mask sector inflated
- **WHEN** the repaired byte-equality branch chain is inspected in the `git diff` or by a static text check
- **THEN** the `mask == FLAG_DEFLATE` branch still calls `sectorInflate(in, out)` and no enum-style cast failure source remains in that branch

#### Scenario: Enum-style comparison removed
- **WHEN** the type-selection construct is inspected in the repaired source or by a gate
- **THEN** the type is selected by byte constant equality, with no enum cast, no `.name()` comparison and no intermediate object discriminator

### Requirement: Implode branch and mask constants retained

The repaired path MUST route the implode mask to the existing explode helper and SHALL keep all mask constant values and the existing order of the equality branch chain.

#### Scenario: Implode mask sector exploded
- **WHEN** the repaired byte-equality branch chain is inspected in the `git diff` or by a static text check
- **THEN** the `mask == FLAG_IMPLODE` branch still calls `sectorExplode(in, out)` on its own without sharing the deflate branch's helper, and the branch chain keeps its original order

#### Scenario: Mask constants and branch order unchanged
- **WHEN** the mask constants and the equality branch chain are read from the repaired source and its `git diff`
- **THEN** all existing byte values are unchanged, including the negative high-bit value and the sparse composite values, and the branch chain keeps its original order

### Requirement: Unsupported and unknown masks rejected with existing failures

The repaired path MUST keep five unsupported-mask branches that raise the existing `"unsupported compression type:"` failures and the `else` branch that raises `"sector has unknown compression"`. The repair SHALL NOT add decompression support for any of them.

#### Scenario: Unsupported mask branches named
- **WHEN** the unsupported-mask branches are inspected in the `git diff` or by a static text check
- **THEN** the check names all five branches and each still throws the existing English failure text for BZIP2, SPARSE or LZMA with unchanged wording

#### Scenario: Unknown mask branch
- **WHEN** the `else` branch of the byte-equality chain is inspected in the `git diff` or by a static text check
- **THEN** it still throws the existing `"sector has unknown compression"` failure with unchanged error text

#### Scenario: No new decompression support
- **WHEN** the repaired decompression source is compared with its previous control flow
- **THEN** no new decompression algorithm, compression flag, type, method or field is introduced and the unsupported masks remain unsupported

### Requirement: Sector buffer lifecycle preserved

The repaired path MUST preserve `fetchBuffer`, the initial `flip` value, the buffer cache update, the final `return`, and the existing sector inflate and explode helpers. The sibling scheme-1 and scheme-2 paths SHALL NOT be modified.

#### Scenario: Buffer lifecycle inspected in diff
- **WHEN** the repaired sector path is compared with its previous control flow in the `git diff`
- **THEN** buffer fetching, flip handling, cache assignment and the returned buffer are unchanged, and the inflate and explode helpers are untouched

#### Scenario: Sibling decompression paths unchanged
- **WHEN** the changed-file diff and a static text check over sibling decompression methods are inspected
- **THEN** scheme-1 and scheme-2 paths, including their bitmask evaluation, show no semantic change and no new enum-style discriminator

### Requirement: Decompression equivalence for asset loading

The repaired mask selection MUST preserve existing decompression semantics so that the HotSpot and rebuilt native artifacts load local assets without a compression-mask cast failure or a new regression. Local 1.27a assets do not exercise the scheme-3 path, so verification of that path is a source and gate contract plus dual-path smoke non-regression.

#### Scenario: HotSpot and native parity
- **WHEN** local 1.27a assets and a temporary ini with forward-slash paths are loaded by `desktop:runGame` and by a rebuilt helper-free native executable
- **THEN** both show no compression-mask cast failure and no new regression attributable to the repair

#### Scenario: Scheme-three path contract inspected
- **WHEN** the repaired scheme-3 construct, its constants and its single call site are inspected by source checks and gate output
- **THEN** the byte-equality contract, branch behaviors and call-site dispatch are verified without claiming a runtime reproduction of that path on local assets

### Requirement: Hot-swap-compatible source shape preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and the frozen H1/H2/H3/H4 shape: equality and `if-else` only, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import, and with no change to class schema, 20 Hz lockstep determinism, render-thread state ownership, seeded randomness or per-file copyright headers.

#### Scenario: Shape and size gates pass
- **WHEN** `check_java_hotswap_shape.py` and `check_java_size.py` run over the repaired source
- **THEN** both pass with no new violation and the file stays within the 2000/200 effective-line limits

#### Scenario: No switch reintroduced
- **WHEN** the type-selection construct is inspected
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
