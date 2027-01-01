# dispatch-state-and-control-primitives Specification

## Purpose

Defines the contract for splitting the four-id ward entry by code and wiring
`Sta1` / `Sta3` / `Sta4` with already registered timed buff, stored location,
range iteration and stun buff shapes, as the fourth derived child change of
the openwar3 dispatch-layer module.

## ADDED Requirements

### Requirement: The shared ward entry is split by code

The change SHALL split `['Aeye','Ahwd','Asta','ANto']` into
`['Aeye','Ahwd','ANto']` and `['Asta']` in the same file, MUST keep the
former entry's three actions unchanged, and MUST NOT register any id twice.

#### Scenario: The summoned wards file is parsed

- **WHEN** `summonedWards.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** three entries appear with disjoint id sets
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: Activation delay and area stun reuse registered shapes

The change SHALL express `Sta1` with `getAbilityDataAsFloat A` as a
`createTimedBuff` duration whose `onExpireActions` keep the existing summon
actions, SHALL express `Sta3` as the range of
`iterateUnitsInRangeOfLocationMatchingCondition` via `getAbilityDataAsFloat C`,
and SHALL express `Sta4` with `addStunBuff` whose duration is
`getAbilityDataAsFloat D`. Every value MUST be read through a data callback.

#### Scenario: The Stasis Trap entry is parsed

- **WHEN** the `['Asta']` entry is parsed
- **THEN** `DataA` / `DataC` / `DataD` are read through data callbacks
- **AND** the trap location is stored and read back by key

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `Sta2` is reviewed
- **THEN** it is recorded as a vision-modifier boundary

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
