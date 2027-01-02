# lobby-observer-protocol-completion Specification

## Purpose

Defines the reproducible contract for an observer slot type in the lobby
state enum and an explicit observer flag in the start-game protocol notice,
replacing the negative-slot sentinel.

## ADDED Requirements

### Requirement: Observer is a lobby slot type

The change SHALL append `OBSERVER` to `LobbySlotType` without renumbering
published values, and SHALL let `LobbyStateImpl.setUserSlotSetting` accept
`OBSERVER` settings on observer slots while keeping the USER-slot rule.

#### Scenario: The slot enums are inspected

- **WHEN** `LobbySlotType` and `UserSlotSetting` are reflected
- **THEN** `OBSERVER` is the last value of both
- **AND** an observer slot accepts `UserSlotSetting.OBSERVER`

### Requirement: The start-game notice carries an explicit observer flag

The change SHALL append `bool observer = 4` to
`LobbyGameLobbyStartGameNotice`, pass it through the listener, adapter,
notifier, writer and handler, and MUST NOT use `-1` as the observer marker.
The host SHALL send `observer=true` with `observerBase` for bench sessions
and `observer=false` for player sessions.

#### Scenario: An all-computer lobby starts

- **WHEN** `HostedGame.onStartGame` sends the notice
- **THEN** bench sessions receive the observer flag with the observer base slot
- **AND** the client decides the observer path from the flag, not from a sentinel

### Requirement: The evidence contract is mechanically checked

The change SHALL update the proto baseline and contract tests asserting
the enum ordering, the new proto field, the writer/handler shape and the
end-to-end observer start game flag.

#### Scenario: The D4 chain runs

- **WHEN** the host and VM gates and tests run
- **THEN** the 16 gates, openspec validation and changed-line gate are reported as measured
- **AND** no remote synchronization command is executed
