# summon-family-hero-ability-registrations Specification

## Purpose

Defines the observable contract for wiring summon-family hero skill rawcodes selected from the 1.27a `AbilityData.slk` / `UnitAbilities.slk` assets into `CAbilityData.registerCodes()` through minimal subclasses of the existing summon implementation, with distinct base order ids and without claiming full gameplay parity.

## Requirements

### Requirement: Summon-family rawcodes resolve to distinct concrete abilities

`AEsv`, `ANlm`, `ANvc` and `AOwd` SHALL each have a `CAbilityTypeDefinition` after `registerCodes()` has run, and `createAbility()` for each SHALL return the matching minimal subclass (`CAbilitySummonSpiritOfVengeance`, `CAbilitySummonLavaSpawn`, `CAbilitySummonVolcano`, `CAbilitySummonSerpentWard`) rather than `CAbilityGenericDoNothing` or the base `CAbilitySummonWaterElemental`.

#### Scenario: Four rawcodes are looked up with in-memory editor data

- **WHEN** an in-memory `FixedObjectData` supplies a `GameObject` for each rawcode with `code`, `levels` and the fields needed by `populate()`, and `CAbilityData` is constructed
- **THEN** `createAbility()` returns the matching subclass for every rawcode and `getBaseOrderId()` equals `spiritofvengeance`, `lavamonster`, `volcano` and `ward` respectively

#### Scenario: A missing registration stays observable

- **WHEN** one of the four registration entries is removed and the same lookups run
- **THEN** the corresponding assertions fail, so the regression tests do not pass vacuously

### Requirement: Selection is based on asset fields and constructors stay named

Newly wired rawcodes SHALL come from the 1.27a `AbilityData.slk` / `UnitAbilities.slk` gap list and SHALL have both `UnitID1` and a count-valued `DataA1` matching the field layout read by `CAbilitySummonWaterElemental.populateData()`. Each SHALL use a named top-level `AbilityConstructor` and a minimal subclass that only overrides `getBaseOrderId()`; lambda expressions, method references and shared `waterelemental` order ids MUST NOT be used.

#### Scenario: Named constructors are independently assertable

- **WHEN** each new constructor's `create(handleId, alias)` is called directly
- **THEN** it returns the matching minimal subclass, and no two of the four abilities report the same base order id

#### Scenario: Asset-derived selection stays bounded

- **WHEN** the hardcoded registry is inspected after the change
- **THEN** only the four field-matching summon rawcodes are added, with rawcodes whose `DataA1` is not a summon count left for later batches

### Requirement: Extended regression tests and frozen gates stay unchanged

The extended test source SHALL keep using in-memory fixtures, SHALL assert results rather than merely touch lines, and SHALL keep the custom `A000` unregistered control. The Java hot-swap subset, effective-line limits, incremental format ratchet, 16-check count and 8 review dimensions MUST stay unchanged; the 20 Hz step, seeded randomness and render-thread ownership MUST stay unchanged. No asset SLK or temporary extraction program SHALL be written into the repository.

#### Scenario: Repository and test commands report success

- **WHEN** `core:test`, the check suite, strict OpenSpec validation and the full build run on the Debian 13 VM
- **THEN** the JUnit report lists the new assertions with zero failures, all checks report zero issues and `git status` shows no asset or temporary files
