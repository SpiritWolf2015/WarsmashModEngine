# melee-ai-difficulty-profile Specification

## Purpose

Defines the contract for a read-only Java difficulty profile that carries the
openwar3 three-rung difficulty spread and 20 Hz period gates, as the first
derived child change of the openwar3 melee-AI module.

## ADDED Requirements

### Requirement: The profile is a read-only top-level type

The change SHALL add exactly one final top-level Java class
`CMeleeAIDifficultyProfile` in its own file, MUST keep every field private and
final with getters only, and MUST NOT hold `CSimulation` or `CUnit` references
or introduce a random source, wall-clock time or thread scheduling.

#### Scenario: The profile is constructed

- **WHEN** a profile is created for each `AIDifficulty`
- **THEN** its getters return the declared read-only rung values
- **AND** the class has no setter and no simulation state

### Requirement: The three-rung spread follows the reference shape

The profile SHALL express the NEWBIE, NORMAL and INSANE rungs with if-else
rather than switch: NEWBIE limits upgrade rank and hero count, INSANE sets
`bypassFog` and `harvestBonus`, and NORMAL is the absence of both. Values not
derived from `CAST_PERIOD` or common.ai sleep shapes MUST be recorded as
design inference.

#### Scenario: The rungs are compared

- **WHEN** the three profiles are compared
- **THEN** NEWBIE differs by script-side limits and INSANE by engine-side flags
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: Period gates use the 20 Hz fixed step

The profile SHALL express cast, army and build periods as integer tick counts
derived from the 20 Hz step, and the contract test SHALL assert these counts
and that two profiles of the same rung are identical.

#### Scenario: The contract test runs

- **WHEN** `CMeleeAIDifficultyProfileContractTest` is executed
- **THEN** all rung getters and period conversions are covered
- **AND** no independent random stream is introduced

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
