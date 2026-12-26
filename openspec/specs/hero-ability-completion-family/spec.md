# hero-ability-completion-family Specification

## Purpose

Defines the data-driven contract for landing the last three hero ability codes against the ability code audit, using
existing abilitybuilder templates and confirmed AbilityMetaData field semantics.

## Requirements

### Requirement: Hero ability codes read confirmed data fields

Each landed hero ability code SHALL have an `abilityBehaviors` configuration whose duration and values come from
`getAbilityDataAsFloat` or `getAbilityDuration` rather than literals, and MUST use an existing abilitybuilder template.

#### Scenario: A landed configuration is parsed

- **WHEN** `AbilityBuilderParserUtil` parses the new configuration file
- **THEN** every declared id resolves to an ability definition with a declared type and no parse error is reported

#### Scenario: Values come from the ability's own data fields

- **WHEN** the configured hero ability action runs
- **THEN** the duration and values are obtained from the confirmed fields rather than literals

### Requirement: Landing the batch clears the audit todo count

The batch SHALL be verifiable with `python tools/warsmash.py audit-abilities --asset-codes <list>`, and its acceptance
record MUST state the before/after todo counts and the ids landed.

#### Scenario: Audit reflects the landed batch

- **WHEN** the batch's configuration is present
- **THEN** the audit reports no remaining `todo` ids from the asset code list

### Requirement: The batch keeps the established verification chain

The batch SHALL pass the Debian 13 VM full sync, red/green check, unit tests, `test --lite`, `./gradlew build` and
`verify --skip-build`, and SHALL include a native smoke through `play --mode native --loadfile` with a temporary ini
pointing at 1.27a assets. Results MUST be reported as measurements only.

#### Scenario: The batch is accepted

- **WHEN** the batch is accepted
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
