# slow-factor-shared-entries Specification

## Purpose

Defines the contract for splitting two shared entries by code and wiring the
`Ctc2` / `Ctc3` / `Ctc4` / `liq2` / `liq3` columns with already registered
float and non-stacking stat buff shapes, under the archived 414-code ledger
and its verification chain.

## ADDED Requirements

### Requirement: Shared entries are split before per-code wiring

The change SHALL split `['ACbf','ACtc']` into `['ACbf']` and `['ACtc']` in
`areaWaveAbilities.json`, and `['Acor','Aliq']` into `['Acor']` and `['Aliq']`
in `dataDrivenPassives.json`, MUST NOT register any id in more than one
`abilityBehaviors` file, and MUST keep the untouched entries' existing
actions and ability types.

#### Scenario: Both files are parsed

- **WHEN** both files are parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** each split pair appears as two entries in the same file
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Speed factors reuse registered shapes

The change SHALL express `Ctc3` / `Ctc4` / `liq2` / `liq3` exclusively with
already registered non-stacking stat buff shapes and the existing `MVSPDPCT`
and `ATKSPD` buff types, and SHALL express `Ctc2` with the registered `f+`
float callback. Every value MUST be read through an ability data callback,
and buffs MUST be attached and removed with the buff lifecycle.

#### Scenario: The split entries are parsed

- **WHEN** the `['ACtc']` and `['Aliq']` entries are parsed
- **THEN** the B / C / D columns are read as data callbacks with the right buff types
- **AND** each created stat buff has a matching removal action

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `liq4` and the remaining `ACbf` fields are reviewed
- **THEN** they are recorded as boundaries

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and both files'
semantic-row gap lists before and after the batch. The batch MUST NOT change
code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the five gap lines are closed and the record states the unchanged three counts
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
