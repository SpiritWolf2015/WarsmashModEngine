# lan-observer-ai-gui-acceptance Specification

## Purpose

Defines the measured acceptance evidence for the LAN observer host, two
insane computer slots and the AI command behavior, including the recorded
pre-existing map list UI limitation.

## ADDED Requirements

### Requirement: The lobby flow is evidenced end to end

The change SHALL record a successful login, custom game creation panel,
and an end-to-end test where the host takes `OBSERVER`, both slots become
`COMPUTER_INSANE`, and the observer receives the marked start game message.

#### Scenario: The end-to-end lobby test runs

- **WHEN** the host requests the observer seat and two insane computers
- **THEN** the observer receives `gameLobbyStartGame` with the observer marker

### Requirement: Map content and AI behavior are evidenced

The change SHALL record a map loading smoke with `(2)EchoIsles.w3x`
content and contract tests for the AI command gate and periodic passes.
It MUST report the map list scrolling limitation rather than claim a GUI
slot setup that did not happen.

#### Scenario: The acceptance record is read

- **WHEN** the verification record is reviewed
- **THEN** it states both the passing evidence and the UI limitation
