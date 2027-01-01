# dispatch-damage-effect-primitives Specification

## Purpose

Defines the contract for wiring `mfl5` / `mfl3` / `mfl4` with already
registered periodic execution, hero classification and float minimum shapes,
as the third derived child change of the openwar3 dispatch-layer module.

## ADDED Requirements

### Requirement: Mana Flare interval comes from ability data

The change SHALL replace the `Amfl` `periodicExecute.delaySeconds` with
`getAbilityDataAsFloat E`, MUST keep the ticking buff id, duration and
`unique` key unchanged, and MUST NOT register `Amfl` in another file.

#### Scenario: The channel abilities file is parsed

- **WHEN** `channelAbilities.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `Amfl` periodic delay is a data callback
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: Maximum damage reuses existing shapes

The change SHALL express `mfl3` and `mfl4` with `fMin` over
`getAbilityDataAsFloat A` and `C` / `D`, split by `isUnitHero`, and MUST
keep both damage branches' source, target and damage type unchanged.

#### Scenario: The Mana Flare entry is parsed

- **WHEN** the `Amfl` iteration actions are parsed
- **THEN** the hero and non-hero branches read the confirmed maximum columns
- **AND** `DataA` remains used

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `mfl2` and `mfl6` are reviewed
- **THEN** they are recorded as boundaries

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
