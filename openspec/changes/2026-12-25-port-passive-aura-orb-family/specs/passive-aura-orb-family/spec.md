# Spec Delta

## Purpose

Defines the staged, data-driven contract for wiring the passive / aura / orb family against the ability code audit,
using the existing abilitybuilder templates and confirmed AbilityMetaData field semantics.

## ADDED Requirements

### Requirement: Attack-modifier codes are wired through data-driven PASSIVE behavior

Each landed attack-modifier code SHALL have an `abilityBehaviors` `PASSIVE` configuration whose damage value is read
from the SLK field confirmed by `AbilityMetaData.slk` (`Idam` = DataA damage bonus). The configuration MUST use the
existing `createAttackPreDamageListener` / `addAttackPreDamageListener` template and MUST NOT hardcode a damage number.

#### Scenario: A landed configuration is parsed

- **WHEN** `AbilityBuilderParserUtil` parses the new configuration file
- **THEN** every declared id resolves to an ability definition with `type: PASSIVE` and no parse error is reported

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
