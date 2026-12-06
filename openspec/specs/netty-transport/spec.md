# netty-transport Specification

## Purpose

Defines the observable behavior of the Netty-based lobby and game transport: channel lifecycle, message framing, codec behavior, and the thread boundary between network I/O and the single-threaded game state.

## Requirements

### Requirement: EventLoop drives lobby and game transport

TCP lobby connections and UDP game traffic SHALL be handled by a Netty EventLoop with one channel owned by one event loop thread; network threads SHALL NOT access or mutate game state.

#### Scenario: Lobby to game flow
- **WHEN** a client logs in, creates a game, and another client joins and enters the game
- **THEN** the full flow completes and each participant reaches the game with the correct player slot

#### Scenario: Decoded message reaches the render thread
- **WHEN** a network thread decodes an incoming game message
- **THEN** the state change is handed back through `Gdx.app.postRunnable()` and executed on the render thread

#### Scenario: Connection closes
- **WHEN** a lobby or game channel is closed or its peer disconnects
- **THEN** the channel resources are released and the peer's session state is cleaned up

### Requirement: Protobuf codec and framing

The channel pipeline SHALL frame and decode Protobuf messages, handling split and coalesced packets, and SHALL skip malformed payloads without terminating the channel.

#### Scenario: Coalesced messages
- **WHEN** a single datagram or TCP read carries more than one message
- **THEN** every message is decoded and dispatched in order

#### Scenario: Split message
- **WHEN** a message arrives across multiple reads
- **THEN** it is decoded exactly once after the final fragment arrives

#### Scenario: Malformed payload
- **WHEN** a payload declares a length larger than the available bytes or carries an unknown message type
- **THEN** that payload is discarded with a diagnostic and the channel continues processing later messages

### Requirement: Lockstep business semantics preserved

The transport replacement SHALL preserve the 20 Hz turn barrier, `MAGIC_DELAY_OFFSET` turn reporting, heartbeat, ordered reliable delivery with replay requests, and session-token-to-slot mapping; it SHALL NOT introduce unseeded randomness, wall-clock time, or thread scheduling into simulation state.

#### Scenario: Turn barrier
- **WHEN** every client reports finishing the current turn
- **THEN** the server broadcasts the queued orders, advances the turn tick, and no client executes orders out of turn

#### Scenario: Slow client
- **WHEN** one client has not finished the current turn
- **THEN** the server waits at the barrier and the remaining clients receive no out-of-turn orders

#### Scenario: Retransmission
- **WHEN** a client detects a gap in ordered message sequence numbers and requests a replay
- **THEN** the missing messages are resent and delivered in sequence order

#### Scenario: Determinism unchanged
- **WHEN** two clients run the same map with the same order sequence after the transport migration
- **THEN** the simulation step rate, seeded random usage, and render-thread state ownership are unchanged

### Requirement: Startup and runtime commands unchanged

The documented commands for starting the lobby server, the game server, and the game client SHALL keep working with the same arguments after the transport replacement.

#### Scenario: Server startup
- **WHEN** a maintainer runs the documented server startup command
- **THEN** the lobby server and the game server start and accept connections

#### Scenario: Client startup
- **WHEN** a player starts the game with the documented desktop command
- **THEN** the client connects to the lobby and can enter a game
