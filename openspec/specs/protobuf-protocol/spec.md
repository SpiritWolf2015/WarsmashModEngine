# protobuf-protocol Specification

## Purpose

Defines the Protobuf message contract for both the lobby and the game protocol, so message fields, field numbers, and wire compatibility are an explicit, testable system behavior rather than hand-written byte layouts.

## Requirements

### Requirement: Protobuf definitions cover both protocols

The lobby protocol and the game protocol SHALL each have `.proto` message definitions covering every message in both directions, with field numbers and field semantics matching the previous hand-written binary layout.

#### Scenario: Game message round trip
- **WHEN** a client order, a finished-turn report, and a server broadcast message are encoded and decoded
- **THEN** every field (session token, player index, handle ids, order id, coordinates, queue flag, game turn tick) round-trips with its original value

#### Scenario: Lobby message round trip
- **WHEN** a login request, a game creation request, a join request, and their server replies are encoded and decoded
- **THEN** the decoded messages carry the same fields and enum values as the previous protocol

#### Scenario: Removed field number is not reused
- **WHEN** a compatibility test inspects the `.proto` files for a field number that was previously removed
- **THEN** the test fails and names the offending field number

### Requirement: Wire compatibility across versions

Message evolution SHALL preserve decoding by older peers: new fields use unused field numbers, existing field numbers are never repurposed or reordered, and unknown fields are ignored.

#### Scenario: Old peer decodes a newer message
- **WHEN** a message containing a newly added field is decoded by a peer that does not know that field
- **THEN** decoding succeeds and the known fields are unchanged

#### Scenario: Repurposed field number
- **WHEN** a `.proto` changes the type or meaning of an existing field number
- **THEN** the compatibility test fails with a diagnostic naming the message and field number

### Requirement: Generated sources excluded from Java source gates

Java sources generated from `.proto` definitions SHALL be excluded from the hot-swap shape and source-size gates, while hand-written Java sources remain fully covered by both gates.

#### Scenario: Generated source contains gated syntax
- **WHEN** the check suite runs with generated Protobuf sources that contain switch syntax or nested types
- **THEN** neither Java gate reports those generated files

#### Scenario: Hand-written source still gated
- **WHEN** a hand-written Java file gains a lambda, a nested type, or a switch statement
- **THEN** the corresponding Java gate fails and names the hand-written file

### Requirement: Proto definition validation

The repository check entry point SHALL validate the actual `.proto` file set: imported files exist and custom field types are defined, with English diagnostics naming the offending file.

#### Scenario: Valid proto set
- **WHEN** the check entry point runs against the repository with valid `.proto` files
- **THEN** the proto check reports the number of files and definitions and the suite passes

#### Scenario: Broken import or field type
- **WHEN** a `.proto` file references a missing import or an undefined custom field type
- **THEN** the proto check fails with a diagnostic naming the file and the suite exits non-zero

#### Scenario: No proto files
- **WHEN** a checkout contains no `.proto` files
- **THEN** the proto check reports SKIP and the suite does not fail
