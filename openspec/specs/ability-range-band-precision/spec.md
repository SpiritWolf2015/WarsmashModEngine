# ability-range-band-precision Specification

## Purpose

Defines the contract for closing the remaining `hostileDotAuras.json` semantic-row gaps with
already registered abilitybuilder shapes, under the archived 414-code ledger and its
verification chain, without adding production Java or inventing values.

## Requirements

### Requirement: Distance-banded and mana-gated wiring reuses registered shapes

The change SHALL land only semantic rows whose 1.27a `Units\AbilityMetaData.slk`
`useSpecific` column and `data` column give a confirmed field name and `Data` letter,
and SHALL express them exclusively with `if`, `f<=`, `f>=`,
`getDistanceBetweenLocations`, `getUnitLocation`, `getUnitCurrentMana`,
`getAbilityDataAsFloat`, `damageTarget` and `subtractMp` shapes already registered in
`AbilityBuilderGsonBuilder`. Every value MUST be read through an ability data callback
rather than a literal.

#### Scenario: A landed entry is parsed

- **WHEN** `hostileDotAuras.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `Atdg` periodic damage selects its value from `Tdg1` / `Tdg3` / `Tdg5`
  by distance against `Tdg2` / `Tdg4`
- **AND** the `ANpi` / `Apig` mana drain is gated by `Eim3` before `Eim2` is applied
- **AND** no new action, callback, condition or template Java type is registered

### Requirement: Semantic-row gaps are measured with the archived ledger

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`hostileDotAuras.json` semantic-row gap list before and after the batch. A field-precision
upgrade MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the batch lands and the gap list is recomputed
- **THEN** the record states the gap lines closed, the gap lines left as explicit
  boundaries and the unchanged three counts
- **AND** it names the `AbilityMetaData.slk` `useSpecific` row and `data` letter for each landed field

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to `core/assets/abilityBehaviors/hostileDotAuras.json`,
`HostileDotAuraConfigurationTest.java`, the two documentation files listed in design D2
and its own change artifacts. It MUST NOT edit shared lines, gates, CI, AOT metadata,
dependency versions or the file sets of any archived change.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** their configuration and test file sets have an empty intersection and shared lines remain untouched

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
