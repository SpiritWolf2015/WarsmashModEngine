# poison-slow-stat-buff-wiring Specification

## Purpose

Defines the contract for splitting a shared poison-orb entry by code and wiring
the `Poi2` / `Poi3` / `Spo2` / `Spo3` factors with already registered non-stacking
stat buff shapes, under the archived 414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: The shared entry is split before per-code wiring

The change SHALL split `['Apoi','Apo2','Aven','Aspo']` into
`['Apoi','Apo2','Aven']` and `['Aspo']` in the same file, MUST NOT register any id
in more than one `abilityBehaviors` file, and MUST keep both entries `PASSIVE`
with the existing ticking poison damage actions.

#### Scenario: The attack modifier file is parsed

- **WHEN** `unitAttackModifiers.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** `Aspo` appears in its own entry and no id is declared twice
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Speed factors reuse registered stat buff shapes

The change SHALL express `Poi2` / `Poi3` / `Spo2` / `Spo3` exclusively with
already registered `createNonStackingStatBuff`, `addNonStackingStatBuff`,
`removeNonStackingStatBuff`, `getNonStackingStatBuffTypeFromString`,
`getAllowStackingKey`, `getStoredNonStackingStatBuffByKey`, `storeValueLocally`,
`negativeFloat`, `getAbilityDataAsFloat` and `rawString` shapes.
Every value MUST be read through an ability data callback, and buffs MUST be
attached and removed with the buff lifecycle.

#### Scenario: The two poison entries are parsed

- **WHEN** the `['Apoi','Apo2','Aven']` and `['Aspo']` entries are parsed
- **THEN** `DataB` / `DataC` are read as negative speed factors with the right buff types
- **AND** each created stat buff has a matching removal action

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `Poi4` / `Spo4` are reviewed
- **THEN** they are recorded as stacking-type boundaries

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`unitAttackModifiers.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the eight factor gap lines are closed and the record states the unchanged three counts
- **AND** `Poi4` / `Spo4` and remaining unshaped fields are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to
`core/assets/abilityBehaviors/unitAttackModifiers.json`,
`UnitAttackModifierConfigurationTest.java`, the two documentation files listed in
design D2 and its own change artifacts. It MUST NOT edit shared lines, gates, CI,
AOT metadata, dependency versions or production Java.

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
