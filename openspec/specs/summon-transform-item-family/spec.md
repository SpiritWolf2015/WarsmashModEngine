# summon-transform-item-family Specification

## Purpose

Defines the staged, data-driven contract for wiring the summon / transform / item family against the
ability code audit, using the existing abilitybuilder templates and confirmed AbilityMetaData field semantics.

## Requirements

### Requirement: Summon codes are wired through confirmed UnitID and duration fields

Each landed summon code SHALL have an `abilityBehaviors` configuration whose summoned unit type is read
from `getAbilityUnitId` (the `UnitID1` column confirmed by an `AbilityMetaData` `UnitID` row), whose
count is read from a confirmed `data` column when present, and whose timed life is read from
`getAbilityDuration`. The configuration MUST use the existing `createUnit` / `createTimedLifeBuff`
template and MUST NOT hardcode a unit id or duration.

#### Scenario: A landed configuration is parsed

- **WHEN** `AbilityBuilderParserUtil` parses the new configuration file
- **THEN** every declared id resolves to an ability definition with `NORMAL_POINTTARGET` and no parse error is reported

#### Scenario: Summons come from the ability's own data fields

- **WHEN** the configured summon action runs
- **THEN** the unit id, count and duration are obtained from the confirmed fields rather than literals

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
