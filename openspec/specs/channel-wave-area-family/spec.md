# channel-wave-area-family Specification

## Purpose

Defines the staged, data-driven contract for wiring the channel / wave / area family against the ability code audit,
using the existing abilitybuilder templates and confirmed AbilityMetaData field semantics.

## Requirements

### Requirement: Area and wave codes read confirmed radius and damage fields

Each landed area or wave code SHALL have an `abilityBehaviors` configuration whose radius comes from `getAbilityArea`
and whose damage, interval or count comes from a `data` column justified by an `AbilityMetaData` `useSpecific` row.
The configuration MUST use existing iteration and periodic templates and MUST NOT hardcode a radius or damage value.

#### Scenario: A landed configuration is parsed

- **WHEN** `AbilityBuilderParserUtil` parses the new configuration file
- **THEN** every declared id resolves to an ability definition with a declared type and no parse error is reported

#### Scenario: Area values come from the ability's own data fields

- **WHEN** the configured area or wave action runs
- **THEN** the radius and damage are obtained from the confirmed fields rather than literals

### Requirement: Channeled abilities use the existing channel actions

A landed channeled code SHALL use `beginChanneling` on `onBeginCasting` and `finishChanneling` on `onEndChannel`,
and SHALL read its duration from `getAbilityDuration` or `getAbilityCastTime` rather than a literal.

#### Scenario: A channel is interrupted

- **WHEN** the channel ends before its configured duration
- **THEN** the finish action clears the channeling state without leaving a hardcoded timer behind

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
