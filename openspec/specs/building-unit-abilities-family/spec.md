# building-unit-abilities-family Specification

## Purpose

Defines the staged, data-driven contract for wiring the building / unit ability family against the ability code audit,
using existing abilitybuilder templates and confirmed AbilityMetaData field semantics with honest placeholder boundaries.

## Requirements

### Requirement: Landed unit ability codes read confirmed data fields

Each landed code with a confirmed `AbilityMetaData` `useSpecific` row SHALL read its values from
`getAbilityDataAsFloat`, `getAbilityDuration` or `getAbilityArea` rather than literals, and MUST use an existing
abilitybuilder template.

#### Scenario: A landed configuration is parsed

- **WHEN** `AbilityBuilderParserUtil` parses the new configuration file
- **THEN** every declared id resolves to an ability definition with a declared type and no parse error is reported

#### Scenario: Values come from the ability's own data fields

- **WHEN** the configured unit ability action runs
- **THEN** the values are obtained from the confirmed fields rather than literals

### Requirement: Unconfirmed unit abilities are registered without claiming behavior

A code whose field semantics and ability shape are not confirmed SHALL be registered as a no-action `PASSIVE`
placeholder that reads no Data column, and SHALL be named in the batch boundary.

#### Scenario: A placeholder is inspected

- **WHEN** the placeholder entry is parsed
- **THEN** it declares its ids with no action lists, so registration is not mistaken for behavior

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
