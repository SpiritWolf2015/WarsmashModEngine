# openwar3-melee-ai-module Specification

## Purpose

Defines the contract for mapping the openwar3 T4 melee-AI shape (three
difficulty rungs, four race ports, shared no-cheat command gate, casting
decision layers) onto Java top-level types in this project, and for deriving a
serial set of child changes under the archived 414-code ledger and its
verification chain.

## ADDED Requirements

### Requirement: The T4 mapping is recorded with verifiable anchors

The module SHALL record the mapping between `MELEE_NEWBIE/NORMAL/INSANE`,
`AiPlayer`, the shared `Command` gate, `CAST_PERIOD` and the four-race
strategy table on one side, and `AIDifficulty`, `CBasePlayer`,
`JassAIEnvironment` and new Java top-level types on the other. It MUST NOT
copy reference TypeScript source or introduce dependencies.

#### Scenario: The mapping is reviewed

- **WHEN** the openwar3 T4 anchors are compared with this project's AI base
- **THEN** each of the four mechanism groups has a named Java counterpart
- **AND** the 414-code ledger and `behavior_ids=305` stay unchanged

### Requirement: Child changes derive from one contract

Each child change SHALL cite this module as its milestone, MUST declare its
Java top-level types, exclusive file set and T4 reference comparison in design,
and MUST use the archived milestone D4 verification chain. New Java lines MUST
be covered by contract tests.

#### Scenario: A child change is created

- **WHEN** a child change is proposed
- **THEN** it appears in the derived manifest with an ordered, disjoint partition
- **AND** its tasks include gates, VM sync, red/green pair, build chain and map smoke

### Requirement: Determinism and no-cheat boundaries are preserved

The module SHALL require that no independent random stream, wall-clock time or
thread scheduling is introduced, that random numbers still use
`simulation.getSeededRandom()`, and that AI decisions share the player
availability gate without changing `shared` / `server` protocols.

#### Scenario: A Java AI type is added

- **WHEN** a derived child change adds a top-level type
- **THEN** its contract test asserts deterministic tick behaviour
- **AND** the record states no independent stream or protocol change

### Requirement: Completion is measured by the derived manifest

The module SHALL be archived only after all five derived child changes are
completed and archived, the derived manifest is updated, and the 16 gates and
`openspec validate --all --strict` pass. Remaining semantic gaps and full
gameplay parity MUST be recorded as follow-up boundaries.

#### Scenario: The derived manifest is complete

- **WHEN** the fifth child change is archived and its status is written back
- **THEN** the manifest lists five completed entries with local commit hashes
- **AND** the record states remaining gaps without fabricated parity claims

### Requirement: The archived milestone verification chain is used verbatim

The module SHALL pass the chain fixed in milestone design D4, with local
commit hashes explicitly marked unpushed, and MUST NOT claim frame-by-frame
parity with Warcraft III or openwar3.

#### Scenario: The module is archived

- **WHEN** the module is submitted to the verification chain
- **THEN** the record reports gates, openspec validation and child outcomes as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
