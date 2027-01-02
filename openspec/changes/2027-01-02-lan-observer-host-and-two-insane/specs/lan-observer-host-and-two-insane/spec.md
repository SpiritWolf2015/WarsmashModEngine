# lan-observer-host-and-two-insane Specification

## Purpose

Defines the contract for moving the host onto an observer bench, keeping
two player slots available for insane computers, and delivering a start
game message to the observer without changing the turn protocol.

## ADDED Requirements

### Requirement: The host keeps an observer bench

The change SHALL retain sessions that leave a player slot for `OBSERVER` on
a bench, include the bench in slot broadcasts, and remove leaving sessions.

#### Scenario: The host takes the referee seat

- **WHEN** `setPlayerSlotType` receives `OBSERVER` for the host slot
- **THEN** the session is on the bench and the player slot becomes empty
- **AND** both slots can be set to `COMPUTER_INSANE`

### Requirement: Observers receive a start game message

The change SHALL send `gameLobbyStartGame` with the observer marker to the
bench and SHALL start the turn server directly when no player session is
permitted. The observer MUST NOT occupy a player slot or join the turn server.

#### Scenario: An all-computer lobby starts

- **WHEN** `onStartGame` runs with two insane computers and one observer
- **THEN** the observer receives the marked start game message
- **AND** the client runs the map with the local 20 Hz turn manager

### Requirement: The shape contract is mechanically checked

The change SHALL add a contract test asserting the bench field, the observer
start marker, the empty-session start and the local map start.

#### Scenario: The D4 chain runs

- **WHEN** the gates and targeted tests run
- **THEN** the 16 gates and openspec validation are reported as measured
- **AND** no remote synchronization command is executed
