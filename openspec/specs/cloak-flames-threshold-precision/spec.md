# cloak-flames-threshold-precision Specification

## Purpose

Defines the contract for wiring the `Icfx` mana threshold and `Icfm` periodic mana drain
with already registered abilitybuilder shapes, under the archived 414-code ledger and
its verification chain, without adding production Java or inventing values.

## Requirements

### Requirement: The mana threshold and periodic drain reuse registered shapes

The change SHALL land only confirmed `useSpecific` rows and SHALL express them
exclusively with shapes already registered in `AbilityBuilderGsonBuilder`.
Every value MUST be read through an ability data callback rather than a literal,
and the tick MUST be driven by the simulation clock.

#### Scenario: The AIcf entry is parsed

- **WHEN** `precisionAlignedSkeletonClearance.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** `AIcf` gates its periodic area damage and mana drain on `getUnitCurrentMana >= DataC`
- **AND** the mana drain reads `DataB` and the damage reads `DataA`
- **AND** no new action, callback, condition or template Java type is registered

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`precisionAlignedSkeletonClearance.json` semantic-row gap list before and after the
batch, counting `dataField` / `percentageBooleanField` / `flatBooleanField` /
`targetMeleeField` / `targetRangeField` as used columns. The batch MUST NOT change
code ownership, the three counts or the skeleton id set.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `AIcf` `Icfm` / `Icfx` gap lines are closed and the record states the unchanged three counts
- **AND** the remaining `ANht` `Roa5` / `Roa6` / `Roa7` rows are recorded as shape boundaries
- **AND** the seven cleared ids remain absent from `precisionAlignedBatch4.json` and `precisionAlignedBatch5.json`

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to
`core/assets/abilityBehaviors/precisionAlignedSkeletonClearance.json`,
`PrecisionAlignedSkeletonClearanceConfigurationTest.java`, the two documentation files
listed in design D2 and its own change artifacts. It MUST NOT edit shared lines, gates,
CI, AOT metadata, dependency versions or the file sets of any archived change.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new `tools/checks/check_*.py` exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and
local commit through the Debian 13 VM full sync, red/green pair, full build chain and
map-load smoke. Results MUST be reported as measurements with local commit hashes
explicitly marked unpushed, and the change MUST NOT claim frame-by-frame parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
