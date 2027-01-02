# lan-observer-slot-type Specification

## Purpose

Defines the reproducible contract for the observer / referee slot type in the
lobby protocol, state machine, config player and room UI.

## ADDED Requirements

### Requirement: Observer is the last slot type

The change SHALL append `OBSERVER` to `LobbyPlayerType`, `UserSlotSetting` and
the proto enum with number 6, and MUST NOT renumber published values.

#### Scenario: The enums are inspected

- **WHEN** the Java and proto enums are reflected
- **THEN** `OBSERVER` has ordinal and proto number 6
- **AND** the published slot type count is 7

### Requirement: The room UI offers and displays the observer seat

The change SHALL add a sixth NameMenu entry, show it for observer config
players, dispatch it to `LobbyPlayerType.OBSERVER`, and mark the config player
in the networked lobby. The observer seat MUST NOT occupy a player slot.

#### Scenario: The observer seat is selected

- **WHEN** the sixth menu item is clicked in a networked lobby
- **THEN** the config player has `CMapControl.NONE` and `CPlayerSlotState.EMPTY`
- **AND** `isObserver()` returns true

### Requirement: The evidence contract is mechanically checked

The change SHALL add contract tests asserting the enum numbers, the state
machine accepting `OBSERVER`, the sixth menu item, the click dispatch and the
networked lobby mapping.

#### Scenario: The verification chain runs

- **WHEN** the D4 chain runs
- **THEN** the 16 gates and openspec validation are reported as measured
- **AND** no remote synchronization command is executed
