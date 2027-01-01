# melee-ai-race-ports Specification

## Purpose

Defines the contract for a read-only four-race strategy port carrying weight,
tier and expansion clocks derived from the openwar3 `PlusStrategy` shape, as
the second derived child change of the openwar3 melee-AI module.

## ADDED Requirements

### Requirement: The port is a read-only top-level type

The change SHALL add exactly one final top-level Java class `CMeleeAIRacePort`
in its own file, MUST expose a static `forRace(CRace)` factory using if-else
on `race.ordinal()`, and MUST keep every field private and final with getters
only. It MUST NOT issue commands or hold simulation references.

#### Scenario: A race port is created

- **WHEN** `forRace` is called for each of the four `CRace` values
- **THEN** four distinct named strategy ports are returned
- **AND** an unknown ordinal falls back to the human port

### Requirement: Strategy fields follow the reference shape

The port SHALL carry `strategyId`, `tier`, `weight`, `expandAtTicks` and
`expandAgainTicks`, with expansion clocks converted by the 20 Hz fixed step.
Values not taken from the verifiable `rifles` example MUST be recorded as
tuning and marked as design inference.

#### Scenario: The port values are reviewed

- **WHEN** the human port is compared with `openwar3/src/ai/plus/races.ts:794`
- **THEN** its weight and expansion clocks match the converted example
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: The contract test covers all four branches

The change SHALL add a contract test asserting all four race branches, the
unknown-ordinal fallback, the tick conversion and same-race determinism,
covering every changed Java line through the coverage gate.

#### Scenario: The contract test runs

- **WHEN** `CMeleeAIRacePortContractTest` is executed
- **THEN** every getter and factory branch is covered
- **AND** no independent random stream is introduced

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
