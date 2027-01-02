# lobby-referee-seat Specification

## Purpose

Defines the observable referee/observer seat in the networked game lobby when
all playable slots are occupied by computer AI players.

## ADDED Requirements

### Requirement: The server broadcasts the observer bench seat

The change SHALL send `LobbyGameLobbySetObserver(slot, user_name)` when an
observer session enters or leaves `observerSessions` and during `resendLobby`,
using `userSessionSlotsGameData.length` as the observer seat index, and MUST
NOT emit observer envelopes when no observer seat exists.

#### Scenario: Host moves to the observer bench

- **WHEN** `setPlayerSlotType(0, OBSERVER)` succeeds
- **THEN** the server broadcasts `gameLobbySetObserver(2, "aihost")` on `(2)EchoIsles.w3x`
- **AND** the host session stays on the observer bench even after slots 0 and 1
  become `COMPUTER_INSANE`

### Requirement: The lobby renders a separate referee seat row

The change SHALL create a dedicated `PlayerSlotPane` below the map player slots
showing `裁判位：<user_name>` with its name/race/team/color menus disabled, and
SHALL remove the row when the observer seat is cleared.

#### Scenario: Two insane computers and one referee are in the room

- **WHEN** the observer seat broadcast reaches the client
- **THEN** the room shows two `电脑（令人发狂的）` rows plus the `裁判位：aihost` row
- **AND** starting the game loads both AI players with the observer command gate

### Requirement: Observer seat does not occupy a playable slot

The change SHALL keep observer sessions in `HostedGame.observerSessions` outside
`userSessionSlots` and `sessionTokenToSlot`, and MUST preserve the explicit
`observer` flag on `LobbyGameLobbyStartGameNotice`.

#### Scenario: Game starts with two computer slots and one referee

- **WHEN** `onStartGame` runs
- **THEN** players 0 and 1 receive `observer = false`
- **AND** the bench session receives `observer = true` with `observerBase` slot
