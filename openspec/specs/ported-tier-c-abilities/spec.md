# ported-tier-c-abilities Specification

## Purpose

Defines the staged contract for porting four tier-C hero abilities from the W3AndroidEngine fork, including the core `CSimulation` / `CUnit` changes that must be reviewed in a separate batch before the abilities are wired.

## Requirements

### Requirement: Core simulation changes are reviewed in a separate batch

The change SHALL record the missing `getHarmfulAreas`, `CHarmfulAreas`, `CCreepCastAbility` and `CUnit` resurrection APIs, and SHALL land core `CSimulation` / `CUnit` additions in a batch verified on the Debian 13 VM before dependent abilities start. The additions MUST NOT introduce unseeded RNG, wall-clock time, thread scheduling or a change to the 20 Hz fixed step.

#### Scenario: Core batch is verified first

- **WHEN** the core API batch lands
- **THEN** `:core:compileJava`, the check suite and the full build report zero issues before any tier-C ability is wired

#### Scenario: Rain of Fire does not overwrite Blizzard

- **WHEN** `ANrf` is wired
- **THEN** a dedicated class or named subclass is used, and the existing `AHbz` registration still resolves to `CAbilityBlizzard`

### Requirement: Ported tier-C rawcodes resolve to their concrete abilities

Each of `AEsf`, `ANrf`, `AUdd` and `AUan` SHALL have a `CAbilityTypeDefinition` once its batch lands, and `createAbility()` SHALL return the matching concrete class rather than `CAbilityGenericDoNothing`.

#### Scenario: A batch of rawcodes is looked up with in-memory editor data

- **WHEN** an in-memory `FixedObjectData` supplies the rawcodes of a landed batch and `CAbilityData` is constructed
- **THEN** `createAbility()` returns the matching class for every rawcode in that batch

#### Scenario: A missing registration stays observable

- **WHEN** one registration entry of a landed batch is removed and the same lookups run
- **THEN** the corresponding assertions fail, so the regression tests do not pass vacuously

### Requirement: Ported classes satisfy the frozen Java gates

Each ported class SHALL be a single top-level type in its own file and SHALL use a named `AbilityConstructor`. Lambda expressions, method references, switch syntax, nested types and anonymous classes MUST NOT be used. The 16-check count, 8 review dimensions, incremental format ratchet and effective-line limits MUST stay unchanged.

#### Scenario: Repository and test commands report success

- **WHEN** `core:test`, the check suite, strict OpenSpec validation and the full build run after a batch
- **THEN** the JUnit report lists the batch assertions with zero failures and all checks report zero issues
