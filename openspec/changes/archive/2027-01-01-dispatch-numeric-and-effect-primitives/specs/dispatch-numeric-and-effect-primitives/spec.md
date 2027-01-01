# dispatch-numeric-and-effect-primitives Specification

## Purpose

Defines the contract for wiring the `mim1` and `Eth1` columns with already
registered damage-modification and boolean-gate shapes, as the second derived
child change of the openwar3 dispatch-layer module.

## ADDED Requirements

### Requirement: Magic damage factor reuses damage modification shapes

The change SHALL express `mim1` with `getAbilityDataAsFloat A` inside
`multiplyDamageTakenMultiplier`, gated by `isAttackTypeEqual` for MAGIC and
SPELLS inside an existing damage taken modification listener, and MUST attach
and remove the listener in pairs.

#### Scenario: The general passives file is parsed

- **WHEN** `generalPassives.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `Amim` listener reads `DataA` through a data callback
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: Morph immunity reads its boolean column

The change SHALL express `Eth1` with `getAbilityDataAsBoolean A` combined
with the existing `Eth2` gate via `and`, MUST keep the state mod buff and
its stored removal key unchanged, and MUST NOT invent asset values.

#### Scenario: The ghost entry is parsed

- **WHEN** the `Aeth` entry is parsed
- **THEN** both boolean columns are read through data callbacks
- **AND** `DataB` remains used

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
