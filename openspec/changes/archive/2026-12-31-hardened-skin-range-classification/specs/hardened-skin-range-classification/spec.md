# hardened-skin-range-classification Specification

## Purpose

Defines the contract for wiring the `Ssk4` / `Ssk5` ranged and melee inclusion
fields with already registered boolean-classification abilitybuilder shapes,
under the archived 414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: Ranged and melee inclusion reuse registered boolean shapes

The change SHALL express `Ssk4` and `Ssk5` exclusively with already registered
`if`, `and`, `or`, `not`, `bool`, `f<`, `randomBoundedFloat`, `rawFloat`,
`isTriggeringDamageRanged`, `getAbilityDataAsBoolean`, `getAbilityDataAsFloat`
and `reduceDamageTaken` shapes. It MUST NOT add any new Java type, and every
field value MUST be read through an ability data callback rather than a literal.

#### Scenario: The Assk entry is parsed

- **WHEN** the `Assk` entry is parsed
- **THEN** the hit is gated on the seeded chance and on `DataD` / `DataE` by ranged state
- **AND** `reduceDamageTaken(DataC, DataB)` stays the only hit action

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`precisionAlignedBatch4.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `Ssk4` / `Ssk5` gap lines are closed and the record states the unchanged three counts
- **AND** remaining unshaped fields are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to
`core/assets/abilityBehaviors/precisionAlignedBatch4.json`,
`PrecisionAlignedBatch4ConfigurationTest.java`, the two documentation files
listed in design D2 and its own change artifacts. It MUST NOT edit shared lines,
gates, CI, AOT metadata, dependency versions or production Java.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new `tools/checks/check_*.py` exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and
local commit through the Debian 13 VM full sync, red/green pair, full build chain
and map-load smoke. Results MUST be reported as measurements with local commit
hashes explicitly marked unpushed, and the change MUST NOT claim frame-by-frame
parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
