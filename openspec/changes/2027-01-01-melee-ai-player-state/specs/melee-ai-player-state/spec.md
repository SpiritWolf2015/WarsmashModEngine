# melee-ai-player-state Specification

## Purpose

Defines the contract for a Java melee-AI player controller wired into the
existing computer-slot startup chain, with deterministic 20 Hz tick decision
counting and no independent random stream, as the fourth derived child change
of the openwar3 melee-AI module.

## ADDED Requirements

### Requirement: The controller is a top-level type with deterministic ticks

The change SHALL add exactly one final top-level Java class `CMeleeAIPlayer`
in its own file, MUST compose the difficulty profile, race port and decision
layer, and SHALL expose `onTick(int gameTurnTick, Random seededRandom)` that
increments a decision count only on a pass period boundary without drawing
from the seeded stream.

#### Scenario: A controller ticks

- **WHEN** `onTick` is called on and off a period boundary with a seeded `Random`
- **THEN** the decision count advances only on boundaries
- **AND** the seeded stream remains unadvanced

### Requirement: Computer slots register controllers

`JassAIEnvironment.startAI` MUST register one controller per computer slot
after the existing per-slot deduplication succeeds, MUST keep the JASS
`InitAI` thread queue unchanged, and MUST expose an unmodifiable diagnostic
map of controllers.

#### Scenario: Computer players start

- **WHEN** `startComputerPlayers` runs over USER and COMPUTER slots
- **THEN** only computer slots appear in the controller map
- **AND** repeating `startAI` for a slot does not add a second controller

### Requirement: Determinism and no-cheat boundaries are preserved

The change MUST NOT introduce an independent random stream, wall-clock time or
thread scheduling, MUST NOT change `CSimulation.update()` or `shared` /
`server` protocols, and MUST use only the passed seeded random stream for any
future command gate.

#### Scenario: The startup chain is reviewed

- **WHEN** the wiring is compared with the reference T4 boundary
- **THEN** the record states no protocol or main-loop change
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
