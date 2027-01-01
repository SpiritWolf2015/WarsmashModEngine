# earthquake-and-defend-speed-factors Specification

## Purpose

Defines the contract for wiring `Oeq1` / `Oeq3` / `Def3` / `Def4` with already
registered periodic execution and non-stacking stat buff shapes, under the
archived 414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: Earthquake delay comes from ability data

The change SHALL replace the `rawFloat 1` in `AOeq`'s
`periodicExecute.delaySeconds` with `getAbilityDataAsFloat A` (`Oeq1`),
MUST keep the ticking buff id, duration and `unique` key unchanged, and MUST
NOT register `AOeq` in any other `abilityBehaviors` file.

#### Scenario: The area wave file is parsed

- **WHEN** `areaWaveAbilities.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `AOeq` periodic delay is a data callback
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Slow factors reuse registered stat buff shapes

The change SHALL express `Oeq3` / `Def3` / `Def4` exclusively with already
registered non-stacking stat buff shapes and the existing `MVSPDPCT` and
`ATKSPD` buff types. Every value MUST be read through an ability data
callback, and buffs MUST be attached and removed with the buff lifecycle.

#### Scenario: Both entries are parsed

- **WHEN** `areaWaveAbilities.json` and `reactions.json` are parsed
- **THEN** `DataC` / `DataD` are read as negative factors with the right buff types
- **AND** each created stat buff has a matching removal action

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `Oeq4`, `liq4`, `Ucs2` and `Ncr5` / `Ncr6` are reviewed
- **THEN** they are recorded as boundaries or panel-only fields

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and both files'
semantic-row gap lists before and after the batch. The batch MUST NOT change
code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the four gap lines are closed and the record states the unchanged three counts
- **AND** remaining unshaped fields are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the file set listed in design D2.
It MUST NOT edit shared lines, gates, CI, AOT metadata, dependency versions
or production Java, and MUST NOT add `tools/checks/check_*.py`.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new check script exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates
and local commit through the Debian 13 VM full sync, red/green pair, full build
chain and map-load smoke. Results MUST be reported as measurements with local
commit hashes explicitly marked unpushed, and the change MUST NOT claim
frame-by-frame parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
