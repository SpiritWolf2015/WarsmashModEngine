# melee-ai-environment Specification

## Purpose

Loads and runs melee AI scripts for computer players so that a map with COMPUTER_* slots executes AI decisions inside the existing 20 Hz deterministic simulation rather than idling.

## Requirements

### Requirement: AI script environment assembly

The game SHALL load the melee AI script from the configured `DataSource` and assemble `JassAIEnvironment`, which registers the typing/config/random natives plus `StartThread` and `Sleep`, and whose `main()` queues the `main` thread. Missing or unparsable AI scripts SHALL produce an English diagnostic and leave the game playable without AI.

#### Scenario: Script loaded from assets

- **WHEN** a map with computer slots starts and the configured asset sources contain the melee AI script
- **THEN** the AI environment is assembled with `StartThread` and `Sleep` registered and its `main` thread queued

#### Scenario: Script unavailable

- **WHEN** the AI script cannot be resolved from the data sources
- **THEN** an English diagnostic names the missing script and the game continues without AI threads

### Requirement: Computer player AI startup

For each melee player slot whose controller is a computer, the game SHALL start an AI script thread with the difficulty derived from `AIDifficulty`, and SHALL register the melee AI startup natives so map scripts can invoke them. User-controlled slots SHALL NOT receive AI threads.

#### Scenario: Insane computer slot

- **WHEN** melee initialization completes with a `COMPUTER_INSANE` slot
- **THEN** an AI thread for that slot is queued with the insane difficulty mapping

#### Scenario: User slot untouched

- **WHEN** melee initialization completes with a `USER` slot
- **THEN** no AI thread is created for that slot

### Requirement: Deterministic AI decisions

AI script execution SHALL run on the simulation side using `simulation.getSeededRandom()` and the 20 Hz fixed step, without wall-clock time, unseeded RNG or thread scheduling in simulation logic. Replaying the same seed SHALL produce the same AI decision sequence.

#### Scenario: Same seed replay

- **WHEN** the same map and seed are simulated twice with computer players
- **THEN** the observed AI decision sequence is identical in both runs

#### Scenario: No wall clock in AI

- **WHEN** AI scripts request randomness during a turn
- **THEN** the values come from the seeded simulation RNG and the turn boundary stays at 20 Hz
