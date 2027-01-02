# melee-ai-command-port Specification

## Purpose

Defines the deterministic authority-side AI drive and the shared player
order gate that every AI decision must pass through.

## ADDED Requirements

### Requirement: AI decisions leave through the player order gate

The change SHALL add a command port whose immediate, target and point orders
are issued through `CPlayerUnitOrderExecutor`, and MUST reject units that do
not belong to the AI player.

#### Scenario: An AI issues an order

- **WHEN** the port is asked to order a unit of another player
- **THEN** no order is issued

### Requirement: The simulation drives AI at the 20 Hz fixed step

The change SHALL drive registered `CMeleeAIPlayer` instances inside
`CSimulation.update()` with `gameTurnTick` and `seededRandom`, and MUST NOT
introduce unseeded RNG, wall-clock time or thread scheduling.

#### Scenario: A game turn tick is audited

- **WHEN** `CSimulation.update()` runs with registered AI players
- **THEN** each player tick uses the simulation seeded random
- **AND** the map screen registers controllers after `startComputerPlayers`

### Requirement: The D4 chain is applied

The change SHALL record the 16 gates, openspec validation and changed-line
gate before archiving.

#### Scenario: The chain runs

- **WHEN** the host and VM checks run
- **THEN** no remote synchronization command is executed
