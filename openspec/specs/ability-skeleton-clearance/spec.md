# ability-skeleton-clearance Specification

## Purpose

Defines the contract for clearing the 97 timed-state skeletons declared by the ability completion milestone, using confirmed AbilityMetaData field semantics and the milestone's single verification chain.

## Requirements

### Requirement: Skeleton clearance uses the 414-code ledger without redefining it

The change SHALL take the 97 ids of `precisionAlignedBatch4.json` and `precisionAlignedBatch5.json` as its input code set, SHALL treat the 36 item-ability skeletons as a subset of those 97, SHALL converge the skeleton count to the minimum set permitted by the data discipline (confirmed semantic row plus an existing template shape), and SHALL report the before/after counts of all three milestone states so that they always sum to 414.

#### Scenario: The ledger is recomputed after a batch

- **WHEN** a skeleton batch lands and the milestone ledger is recomputed over the 414 asset codes
- **THEN** the three counts still sum to 414, no code appears in two states, and the record states the 36 item skeletons as a subset of the skeleton total
- **AND** the record states that it uses the 414-code universe and the "any I row" item-skeleton rule from milestone design D1

### Requirement: A cleared skeleton reads a confirmed semantic row

A landed code MUST have its behaviour justified by a named `useSpecific` row of 1.27a `AbilityMetaData.csv`, and MUST read its values through existing abilitybuilder data callbacks rather than literals. A code without a confirmed semantic row, or whose semantic row has no matching existing template or action shape, SHALL remain a skeleton and be recorded as an explicit boundary.

#### Scenario: A skeleton configuration is inspected

- **WHEN** an upgraded entry in the P1-owned configuration is parsed
- **THEN** its values come from `getAbilityUnitId`, `getAbilityDataAsFloat`, `getAbilityDataAsInteger`, `getAbilityDataAsID`, `getAbilityArea`, `getAbilityDuration` or `getAbilityHeroDuration`, and the batch record names the semantic row for each landed code
- **AND** no id is registered in more than one `abilityBehaviors` file

### Requirement: The skeleton group owns a disjoint file set

The change SHALL confine its edits to `precisionAlignedBatch4.json`, `precisionAlignedBatch5.json`, the P1-owned `precisionAlignedSkeletonClearance.json`, the two matching batch configuration contract tests and the P1-owned `PrecisionAlignedSkeletonClearanceConfigurationTest`. It MUST NOT edit the files of the P2, P3, P4 or P5 groups, and it MUST remain independently validatable with `openspec validate --strict` and independently archivable.

#### Scenario: Two derived groups are compared

- **WHEN** the file sets of the skeleton group and an approximate-wiring group are compared
- **THEN** their configuration file sets have an empty intersection and shared lines remain untouched

### Requirement: The milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and local commit through the Debian 13 VM full sync, red/green pair, full build chain and native smoke. Results MUST be reported as measurements with local commit hashes explicitly marked unpushed.

#### Scenario: The skeleton group is applied

- **WHEN** its implementation is complete
- **THEN** its acceptance record states the gate counts, the openspec result, the red/green outcome, the coverage result, the native smoke assertion and the FX binding id count
- **AND** the milestone derived-change list entry for P1 is marked complete with a local commit hash

### Requirement: Frozen boundaries stay frozen

The change SHALL NOT add a `tools/checks/check_*.py` script, change the 16-check count, the 8 review dimensions, CI steps, AOT metadata, the dependency version line, the hot-swap Java 25 syntax subset or the 2000 and 200 effective-line limits, enable `abilities_main`, or copy source code from the MIT-licensed reference project.

#### Scenario: The change is reviewed before archival

- **WHEN** `python tools/check_all.py` and `openspec validate --strict` run
- **THEN** the check count remains 16 and no new check script or competing ledger exists
