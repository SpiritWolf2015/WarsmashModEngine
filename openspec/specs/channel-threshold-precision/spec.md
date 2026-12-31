# channel-threshold-precision Specification

## Purpose

Defines the contract for wiring the `Rpb3` and `Rpb4` threshold rows with already
registered abilitybuilder conditions, under the archived 414-code ledger and its
verification chain, without adding production Java or inventing values.

## Requirements

### Requirement: Threshold wiring reuses registered condition shapes

The change SHALL land only semantic rows whose 1.27a `Units\AbilityMetaData.slk`
`useSpecific` column and `data` column give a confirmed field name and `Data` letter,
and SHALL express them exclusively with `if`, `f>=`, `getUnitCurrentHp`,
`getUnitCurrentMana`, `getAbilityDataAsFloat`, `heal` and `addMp` shapes already
registered in `AbilityBuilderGsonBuilder`. Every value MUST be read through an
ability data callback rather than a literal.

#### Scenario: The Arpb entry is parsed

- **WHEN** `channelAbilities.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `Arpb` iteration gates `heal(DataA)` on `getUnitCurrentHp >= DataC`
- **AND** it gates `addMp(DataB)` on `getUnitCurrentMana >= DataD`
- **AND** no new action, callback, condition or template Java type is registered

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`channelAbilities.json` semantic-row gap list before and after the batch, counting
`dataField` / `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` /
`targetRangeField` as used columns. The batch MUST NOT change code ownership or the
three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the record states the closed rows, the unchanged three counts and
  `Rpb5` as an explicit shape boundary

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to `core/assets/abilityBehaviors/channelAbilities.json`,
`ChannelAbilitiesConfigurationTest.java`, the two documentation files listed in design D2
and its own change artifacts. It MUST NOT edit shared lines, gates, CI, AOT metadata,
dependency versions or the file sets of any archived change.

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
