# passive-aura-orb-family Specification

## Purpose

Defines the staged, data-driven contract for wiring the passive / aura / orb family against the ability code audit,
using the existing abilitybuilder templates and confirmed AbilityMetaData field semantics.

## Requirements

### Requirement: Landed codes are wired through confirmed data fields

Each landed attack-modifier code SHALL have an `abilityBehaviors` configuration whose values are read from the SLK
field confirmed by `AbilityMetaData.slk` (`Idam` / `fak1` = DataA damage bonus, `Poi1` / `Spo1` = damage per second,
`Apl2` = damage per second for the hostile aura). The configuration MUST use existing abilitybuilder templates
(`PASSIVE`, `PASSIVE_STATS`, `AURA`) and MUST NOT hardcode a damage number.

#### Scenario: A landed configuration is parsed

- **WHEN** `AbilityBuilderParserUtil` parses the new configuration file
- **THEN** every declared id resolves to an ability definition with a declared type and no parse error is reported

#### Scenario: Damage comes from the ability's own data field

- **WHEN** the configured listener runs on an attack
- **THEN** the bonus damage is obtained from `getAbilityDataAsFloat` on the confirmed field rather than a literal

### Requirement: Landing a batch lowers the audit todo count

Each batch SHALL be verifiable with `python tools/warsmash.py audit-abilities --asset-codes <list>`, and its acceptance
record MUST state the before/after todo counts and the ids landed.

#### Scenario: Audit reflects a landed batch

- **WHEN** the batch's configuration is present
- **THEN** the audit no longer lists the landed ids as `todo`

### Requirement: Family batches keep the established verification chain

Each batch SHALL pass the Debian 13 VM full sync, red/green check, unit tests, `test --lite`, `./gradlew build` and
`verify --skip-build`, and SHALL include a native smoke through `play --mode native --loadfile` with a temporary ini
pointing at 1.27a assets. Results MUST be reported as measurements only.

#### Scenario: A batch is accepted

- **WHEN** a batch is accepted
- **THEN** its record states the audit counts, test reports, native build state, map-load marker assertion and screenshot state

#### Scenario: Native smoke cannot run

- **WHEN** the graphical environment, assets or native toolchain are unavailable
- **THEN** the record states the blocker and the exact failed command rather than claiming a pass

### Requirement: Unconfirmed field semantics are not guessed

A code whose AbilityMetaData field semantics are not confirmed SHALL stay in a later batch rather than be wired from
its ability name. Each batch MUST state which metadata row justifies the fields it reads.

#### Scenario: A code lacks a confirmed metadata row

- **WHEN** a candidate code has no confirmed `useSpecific` row for the field it would read
- **THEN** it is left as `todo` and named in the next-batch boundary

### Requirement: Family batches follow confirmed field semantics

Each wiring batch SHALL state the `AbilityMetaData` `useSpecific` / `data` row and the `WorldEditStrings` localized
name that justifies every data field it reads, and SHALL select its abilitybuilder template from that semantics
rather than from the ability name. Codes whose semantics need mechanics outside the family SHALL receive an
actionless `PASSIVE` registration and MUST be named as a next-family boundary.

#### Scenario: A template is chosen from the semantics table

- **WHEN** a batch wires an attack-modifier or passive code
- **THEN** its record names the metadata row and the localized field meaning for each data field used

#### Scenario: A code needs another family's mechanics

- **WHEN** the code's fields describe summoning, morphing, cargo or AI behaviour
- **THEN** it is registered as an actionless `PASSIVE` and the boundary is stated in the design

### Requirement: Hostile dot auras use the AURA template with simulation-clock ticks

A hostile damage-over-time aura SHALL use the `AURA` template's `addToAuraActions`, with the aura range read from
`Area1` and the periodic damage driven by a data field on the simulation clock. The ticking buff SHALL keep
running after the target leaves the aura when the asset semantics say so.

#### Scenario: The aura lands on a hostile target

- **WHEN** a unit enters the hostile aura
- **THEN** the ticking buff is attached with duration and damage taken from the confirmed data fields

### Requirement: Family completion is verifiable through the code audit

The change SHALL be archived only after the family's todo codes are absent from
`warsmash.py audit-abilities --asset-codes`, with before/after counts recorded in the acceptance record.

#### Scenario: The family is complete

- **WHEN** the final batch is accepted
- **THEN** the acceptance record states the todo count before and after and names the audit command
