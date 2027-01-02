# openwar3-lan-observer-melee-ai-module Specification

## Purpose

Defines the parent change's derivation contract, its functional completion
criterion, and the serial order in which the observer slot, two insane
computer slots, the shared AI command gate and the three-tier behavior must
become usable in a LAN game.

## ADDED Requirements

### Requirement: The parent change owns five serial derived changes

The change SHALL declare exactly five serial derived changes in design D1,
each with its own four artifacts, exclusive file set, verification record and
archive sync. A derived change MUST NOT be archived before the previous one
is archived.

#### Scenario: The derivation list is reviewed

- **WHEN** `tasks.md` of the parent change is read
- **THEN** the five derived change names and their completion states are listed
- **AND** the list states which changes are archived and which are in flight

### Requirement: Completion is functional, not a gap count

The change SHALL treat as its completion criterion a VM LAN game where the
host takes the observer/referee seat, two player slots are `COMPUTER_INSANE`,
the map is `(2)EchoIsles.w3x`, and after start the AI issues commands through
the shared player order gate including a spell cast. It MUST NOT declare
completion from a semantic-row gap count reaching zero.

#### Scenario: The acceptance run is recorded

- **WHEN** the final derived change writes its verification record
- **THEN** the record reports the lobby slot settings, the map and the AI command evidence
- **AND** the parent change is archived only after all five derived changes are archived

### Requirement: Determinism and the shared command gate are preserved

Every AI decision SHALL be produced inside `CSimulation.update()` at the
20 Hz fixed step, use `simulation.getSeededRandom()` for randomness, and
leave the simulation through `CPlayerUnitOrderExecutor`, the same gate a
human click uses. Observers SHALL NOT occupy a player slot or issue commands.

#### Scenario: An AI tick is audited

- **WHEN** an AI pass runs on a game turn tick
- **THEN** any resulting order is issued through the player unit order executor
- **AND** no unseeded RNG, wall-clock time or thread scheduling is introduced
