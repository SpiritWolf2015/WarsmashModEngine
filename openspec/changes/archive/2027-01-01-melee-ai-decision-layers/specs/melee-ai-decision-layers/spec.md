# melee-ai-decision-layers Specification

## Purpose

Defines the contract for a read-only Java decision layer carrying the three
pass period gates and targeting tiers derived from the openwar3 casting and
targeting shape, as the third derived child change of the openwar3 melee-AI
module.

## ADDED Requirements

### Requirement: The decision layer is a read-only top-level type

The change SHALL add exactly one final top-level Java class `CMeleeAIDecision`
in its own file, MUST hold a `CMeleeAIDifficultyProfile` and expose only
getters and integer-modulus period gates, and MUST NOT hold `CSimulation`
references or introduce a random source, wall-clock time or thread scheduling.

#### Scenario: A decision layer is created

- **WHEN** a decision layer is created for each difficulty profile
- **THEN** its getters return period gates and targeting tiers without side effects
- **AND** the class has no setter and no simulation state

### Requirement: Three pass gates use the 20 Hz periods

The change SHALL express build, army and cast pass gates as
`gameTurnTick % period == 0` over the profile's integer tick periods, and the
contract test SHALL assert the 10/20/40 tick cadence and its determinism.

#### Scenario: The gates are evaluated

- **WHEN** the gates are evaluated over a range of game turn ticks
- **THEN** each pass fires only on its own period boundary
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: Targeting tiers follow the reference shape

The change SHALL map NEWBIE, NORMAL and INSANE to naive, sound and expert
tiers with if-else, and SHALL return the conservative AoE group threshold,
recording tuning values as design inference.

#### Scenario: The tiers are reviewed

- **WHEN** the three decision layers are compared
- **THEN** the tiers ascend with difficulty
- **AND** no independent random stream is introduced

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
