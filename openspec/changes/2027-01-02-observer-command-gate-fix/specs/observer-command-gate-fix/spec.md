# observer-command-gate-fix Specification

## Purpose

Defines the contract that a referee/observer client carries no unit
order listener and that AI ticks only drive computer-controlled slots.

## ADDED Requirements

### Requirement: Observer clients carry an empty command gate

The change SHALL propagate an explicit observer flag from the start-game
notice to `BeginGameInformation` and use a no-op
`CPlayerUnitOrderListener` for observers, and MUST NOT create a local
human order executor for observer clients.

#### Scenario: An observer clicks a unit

- **WHEN** an observer client receives the start game notice
- **THEN** its order listener discards every unit order
- **AND** `CPlayerState.OBSERVER` is propagated from the config player

### Requirement: AI drives only computer slots

The change SHALL gate each `CMeleeAIPlayer.tick` in
`CSimulation.update()` on the player's controller being
`CMapControl.COMPUTER`.

#### Scenario: A player slot is USER

- **WHEN** a simulation tick runs with a USER slot
- **THEN** no AI pass issues orders for that slot

### Requirement: The D4 chain is applied

The change SHALL record gates, openspec validation and the changed-line
gate before archiving.

#### Scenario: The chain runs

- **WHEN** host and VM checks run
- **THEN** no remote synchronization command is executed
