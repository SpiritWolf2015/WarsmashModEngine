# openwar3-ability-dispatch-module Specification

## Purpose

Defines the contract for mapping the openwar3 dispatch layer shape (per-code
semantic registry, common primitives, single dispatch entry) onto this
project's abilitybuilder vocabulary, and for deriving a serial set of child
changes that implement primitive groups under the archived 414-code ledger and
its verification chain.

## ADDED Requirements

### Requirement: The dispatch layer mapping is recorded

The module SHALL record the mapping between `KNOWN_ABILITIES` / `SPELL_HANDLERS`
/ `SpellApi` / `applySpellEffect` and this project's `useSpecific` semantic
columns, abilitybuilder actions, callbacks, conditions and
`CAbilityData.getAbilityType`. It MUST NOT introduce a new framework, copy
reference TypeScript source or change the three registration paths.

#### Scenario: The mapping is reviewed

- **WHEN** the openwar3 dispatch shape is compared with this project's ability data
- **THEN** the five primitive groups and the single dispatch entry have named counterparts
- **AND** the 414-code three-way ledger and `behavior_ids=305` stay unchanged

### Requirement: Child changes derive from one contract

Each child change SHALL cite this module as its milestone, MUST declare its code
set, exclusive file set and T2 reference comparison in design, and MUST use the
archived milestone D4 verification chain. Child changes MUST NOT edit shared
lines, gates, CI or AOT metadata.

#### Scenario: A child change is created

- **WHEN** a child change is proposed
- **THEN** it appears in the derived manifest with an ordered, disjoint configuration partition
- **AND** its tasks include local gates, VM sync, red/green pair, build chain and map smoke

### Requirement: Completion is measured by dispatch-layer alignment

The module SHALL be archived only after all five derived child changes are
completed and archived, the derived manifest is updated, and the 16 gates and
`openspec validate --all --strict` pass. Remaining semantic-row gaps MUST be
recorded as follow-up boundaries rather than treated as an archive condition.

#### Scenario: The derived manifest is complete

- **WHEN** the fifth child change is archived and its status is written back
- **THEN** the manifest lists five completed entries with their local commit hashes
- **AND** the record states remaining gaps without fabricated parity claims

### Requirement: The module owns an exclusive file set

The module SHALL confine its own edits to its change artifacts and the two
Chinese documentation pages listed in design. It MUST NOT edit production
Java, `abilityBehaviors` configuration, shared lines, gates, CI, AOT metadata
or dependency versions, and MUST NOT add `tools/checks/check_*.py`.

#### Scenario: Two file sets are compared

- **WHEN** this module's file set and a child change's file set are compared
- **THEN** the configuration partitions are disjoint and no new check script exists

### Requirement: The archived milestone verification chain is used verbatim

The module SHALL pass the chain fixed in milestone design D4, from local gates
and local commit through Child change verification records, gates and OpenSpec
validation. Results MUST be reported as measurements with local commit hashes
explicitly marked unpushed, and the module MUST NOT claim frame-by-frame parity.

#### Scenario: The module is archived

- **WHEN** the module is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation and child change outcomes as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
