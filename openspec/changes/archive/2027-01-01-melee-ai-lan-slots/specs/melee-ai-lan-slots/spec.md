# melee-ai-lan-slots Specification

## Purpose

Defines the contract for a read-only LAN slot value that carries the
openwar3 map-seated computer slot and shared availability gate, as the fifth
and final derived child change of the openwar3 melee-AI module.

## ADDED Requirements

### Requirement: The slot is a read-only top-level type

The change SHALL add exactly one final top-level Java class `CMeleeAILanSlot`
in its own file, MUST expose a static `fromConfig(War3MapConfig, int)` factory
reading `CBasePlayer` state, and MUST keep every field private and final with
getters only. It MUST NOT change `shared` / `server` protocols or hold
simulation references.

#### Scenario: A slot is created

- **WHEN** `fromConfig` is called for USER and COMPUTER slots
- **THEN** its getters return the declared controller, slot state and difficulty
- **AND** an unset difficulty falls back to NORMAL

### Requirement: Eligibility follows the map-seated gate

The change SHALL express `isEligible()` as
`controller == COMPUTER && slotState == PLAYING`, matching the existing
`JassAIEnvironment.startComputerPlayers()` judgement and the openwar3
map-seated computer rule.

#### Scenario: The gate is evaluated

- **WHEN** USER, non-PLAYING and COMPUTER-PLAYING slots are compared
- **THEN** only the COMPUTER-PLAYING slot is eligible
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: The contract test covers the difficulty matrix

The change SHALL add a contract test covering all three difficulties with
computer slots, the NORMAL fallback, same-config determinism and ineligible
slots, covering every changed Java line through the coverage gate.

#### Scenario: The contract test runs

- **WHEN** `CMeleeAILanSlotContractTest` is executed
- **THEN** every getter, factory path and gate branch is covered
- **AND** no independent random stream is introduced

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the parent module chain, from local gates and local
commit through VM sync, red/green pair, full build chain and map-load smoke,
with local commit hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports gates, openspec validation, targeted tests and smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
