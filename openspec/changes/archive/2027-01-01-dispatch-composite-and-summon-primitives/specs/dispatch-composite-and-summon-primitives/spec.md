# dispatch-composite-and-summon-primitives Specification

## Purpose

Defines the contract for wiring the `Uin1` damage column of the shared
Inferno entry with already registered range iteration and damage shapes,
as the fifth derived child change of the openwar3 dispatch-layer module.

## ADDED Requirements

### Requirement: Inferno damage reuses range iteration shapes

The change SHALL express `Uin1` with `getAbilityDataAsFloat A` inside
`damageTarget` within an `iterateUnitsInRangeOfLocationMatchingCondition`
whose range is `getAbilityArea`, MUST keep the existing timed life buff,
unit creation and add-buff actions unchanged, and MUST NOT register either
code in another file.

#### Scenario: The complex summons file is parsed

- **WHEN** `complexSummons.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `['ANin','AUin']` entry has both summon and area damage actions
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: Semantic rows without shapes are recorded

The record SHALL state that `ANdo Ndo1` needs a periodic damage tick shape
and a matching test convention, and MUST NOT claim the row is wired.

#### Scenario: Boundaries are reviewed

- **WHEN** `Ndo1` and remaining gap rows are reviewed
- **THEN** they are recorded as follow-up boundaries

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
