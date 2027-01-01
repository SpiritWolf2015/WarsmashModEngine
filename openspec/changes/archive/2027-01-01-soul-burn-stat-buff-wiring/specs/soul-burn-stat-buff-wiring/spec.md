# soul-burn-stat-buff-wiring Specification

## Purpose

Defines the contract for replacing the literal Soul Burn tick interval with its
confirmed `Nso2` data field and wiring the `Nso3` / `Nso4` / `Nso5` reduction
columns with already registered non-stacking stat buff shapes, under the archived
414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: The tick interval comes from ability data

The change SHALL replace the `rawFloat 1` in `periodicExecute.delaySeconds`
of the `ANso` entry with `getAbilityDataAsFloat B` (`Nso2`, 攻击持续时间),
MUST keep the ticking buff id, duration and `unique` key unchanged, and MUST NOT
register `ANso` in any other `abilityBehaviors` file.

#### Scenario: The hero ability completion file is parsed

- **WHEN** `heroAbilityCompletion.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** `ANso` remains in its own entry and the periodic delay is a data callback
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Reduction columns reuse registered stat buff shapes

The change SHALL express `Nso3` / `Nso4` / `Nso5` exclusively with already
registered non-stacking stat buff shapes and the existing `ALLATKPCT`,
`MVSPDPCT` and `ATKSPD` buff types. Every value MUST be read through an ability
data callback, and buffs MUST be attached and removed with the buff lifecycle.

#### Scenario: The Soul Burn entry is parsed

- **WHEN** the `ANso` entry is parsed
- **THEN** `DataC` / `DataD` / `DataE` are read as negative reductions with the right buff types
- **AND** each created stat buff has a matching removal action

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `Poi4` / `Spo4` and remaining unshaped fields are reviewed
- **THEN** they are recorded as stacking-type and unshaped-field boundaries

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`heroAbilityCompletion.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the four `Nso2`~`Nso5` gap lines are closed and the record states the unchanged three counts
- **AND** remaining unshaped fields are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to
`core/assets/abilityBehaviors/heroAbilityCompletion.json`,
`HeroAbilityCompletionConfigurationTest.java`, the two documentation files listed in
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
