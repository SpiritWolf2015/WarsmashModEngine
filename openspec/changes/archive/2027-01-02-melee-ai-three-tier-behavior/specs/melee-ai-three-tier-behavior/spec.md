# melee-ai-three-tier-behavior Specification

## Purpose

Defines the three-tier periodic AI passes and the real, shared-gate commands
they issue, including spell casts for abilities with a verified cast id.

## ADDED Requirements

### Requirement: Army and cast passes issue real commands

The change SHALL add a simulation-driven tick method that runs army and cast
passes on the existing periodic gates. The army pass SHALL issue `attack` or
`move` orders; the cast pass SHALL issue orders for abilitybuilder active
abilities whose base order id is non-zero.

#### Scenario: An army pass runs

- **WHEN** `shouldRunArmyPass` is true for the game turn tick
- **THEN** each owned non-building unit receives an attack or move order through the port

#### Scenario: A cast pass runs

- **WHEN** `shouldRunCastPass` is true for the game turn tick
- **THEN** owned units with a non-zero base order id ability receive that spell order
- **AND** abilities without a cast id are skipped

### Requirement: Determinism is preserved

The change SHALL use only ordered simulation state and the simulation seeded
random, and MUST NOT introduce unseeded RNG, wall-clock time or thread
scheduling. The build pass SHALL remain a decision count boundary.

#### Scenario: Two clients run the same ticks

- **WHEN** the same simulation state advances on both clients
- **THEN** the same periodic decisions and orders are produced

### Requirement: The D4 chain is applied

The change SHALL record gates, openspec validation and the changed-line gate
before archiving.

#### Scenario: The chain runs

- **WHEN** the host and VM checks run
- **THEN** no remote synchronization command is executed
