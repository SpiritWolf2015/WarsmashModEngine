# precision-alignment-family Specification

## Purpose

Defines the staged contract for replacing no-action placeholder registrations with data-driven ability configurations,
using confirmed AbilityMetaData field semantics and the existing verification chain.

## Requirements

### Requirement: Precision alignment lowers the placeholder count without duplicating ids

Each landed code SHALL be removed from its no-action `PASSIVE` placeholder entry and SHALL gain exactly one
`abilityBehaviors` configuration whose values come from confirmed field callbacks rather than literals.

#### Scenario: A batch is inspected

- **WHEN** the placeholder entries across `abilityBehaviors` files are counted
- **THEN** the landed ids are absent from no-action placeholders and present in exactly one behavior configuration

### Requirement: Aligned codes read confirmed data fields

An aligned code MUST use an existing abilitybuilder template and MUST read its values from `getAbilityUnitId`,
`getAbilityDataAsFloat`, `getAbilityDataAsInteger`, `getAbilityDuration` or `getAbilityHeroDuration`,
justified by an `AbilityMetaData` `useSpecific` row named in the batch record.

#### Scenario: An aligned configuration is parsed

- **WHEN** `AbilityBuilderParserUtil` parses the new configuration file
- **THEN** every declared id resolves to an ability definition with a declared type and no parse error is reported

### Requirement: Alignment keeps the audit todo count at zero

Each batch SHALL be verifiable with `python tools/warsmash.py audit-abilities --asset-codes <list>`, and its acceptance
record MUST state the placeholder before/after counts, the todo count and the ids aligned.

#### Scenario: Audit reflects an alignment batch

- **WHEN** the batch's configuration is present
- **THEN** the audit still reports no `todo` ids and the placeholder count is lower than before

### Requirement: Family batches keep the established verification chain

Each batch SHALL pass the Debian 13 VM full sync, red/green check, unit tests, `test --lite`, `./gradlew build` and
`verify --skip-build`, and SHALL include a native smoke through `play --mode native --loadfile` with a temporary ini
pointing at 1.27a assets. Results MUST be reported as measurements only.

#### Scenario: A batch is accepted

- **WHEN** a batch is accepted
- **THEN** its record states the placeholder counts, test reports, native build state, map-load marker assertion and screenshot state

#### Scenario: Native smoke cannot run

- **WHEN** the graphical environment, assets or native toolchain are unavailable
- **THEN** the record states the blocker and the exact failed command rather than claiming a pass

### Requirement: Unconfirmed field semantics are not guessed

A code whose AbilityMetaData field semantics are not confirmed SHALL stay a placeholder rather than be wired from
its ability name. Each batch MUST state which metadata row justifies the fields it reads.

#### Scenario: A code lacks a confirmed metadata row

- **WHEN** a candidate code has no confirmed `useSpecific` row for the field it would read
- **THEN** it is left as a placeholder and named in the next-batch boundary
