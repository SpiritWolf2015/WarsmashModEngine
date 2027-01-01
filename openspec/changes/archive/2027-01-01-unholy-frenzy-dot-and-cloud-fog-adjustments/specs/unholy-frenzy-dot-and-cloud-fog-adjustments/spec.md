# unholy-frenzy-dot-and-cloud-fog-adjustments Specification

## Purpose

Defines the contract for wiring `Uhf2` with an already registered ticking buff
shape and `Nsi3` / `Nsi4` with already registered non-stacking stat buff
shapes, under the archived 414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: Unholy Frenzy per-second damage reuses the ticking buff

The change SHALL replace the `Auhf` `createTimedBuff` with
`createTimedTickingBuff`, MUST keep its `buffId`, `duration`, `onAddActions`
and `onRemoveActions` unchanged, and SHALL express `Uhf2` with
`periodicExecute` and `damageTarget(getAbilityDataAsFloat B)` in
`onTickActions`. Every value MUST be read through an ability data callback.

#### Scenario: The channel abilities file is parsed

- **WHEN** `channelAbilities.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `Auhf` entry has one ticking buff with the declared periodic damage
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Cloud of Fog adjustments reuse stat buff shapes

The change SHALL express `Nsi3` and `Nsi4` exclusively with already registered
non-stacking stat buff shapes and the existing `MVSPDPCT` and `ATKSPD` buff
types, MUST keep the miss-chance listener and its removal action unchanged,
and MUST attach and remove buffs with the buff lifecycle.

#### Scenario: The Cloud of Fog entry is parsed

- **WHEN** the `Aclf` entry is parsed
- **THEN** `DataC` / `DataD` are read as negative adjustments with the right buff types
- **AND** each created stat buff has a matching removal action

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `liq4` and `Ucs2` are reviewed
- **THEN** they are recorded as seam gaps rather than wired rows

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`channelAbilities.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the three gap lines are closed and the record states the unchanged three counts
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
