# human-hero-ability-registrations Specification

## Purpose

Defines the observable contract for resolving the human hero skill rawcodes through `CAbilityData.registerCodes()` into concrete `CAbilitySpell` subclasses produced by named `AbilityConstructor` types, including reuse of an existing constructor and the boundary that rawcodes already registered by ability builder JSON are not duplicated.

## Requirements

### Requirement: Human hero skill rawcodes resolve to their concrete abilities

After `registerCodes()` has run, `AHhb`, `AHds`, `AHre`, `AHbz`, `AHmt`, `AHtb`, `AHtc` and `AHav` SHALL each have a `CAbilityTypeDefinition`, and `createAbility()` for each SHALL return the matching concrete ability (`CAbilityHolyLight`, `CAbilityDivineShield`, `CAbilityResurrect`, `CAbilityBlizzard`, `CAbilityMassTeleport`, `CAbilityThunderBolt`, `CAbilityThunderClap`, `CAbilityAvatar`) rather than `CAbilityGenericDoNothing`.

#### Scenario: Eight rawcodes are looked up with in-memory editor data

- **WHEN** an in-memory `FixedObjectData` supplies a `GameObject` for each of the eight rawcodes with `code`, `levels` and the fields needed by `populate()`, and `CAbilityData` is constructed
- **THEN** `createAbility()` returns the matching concrete ability class for every rawcode and no do-nothing fallback appears

#### Scenario: A missing registration stays observable

- **WHEN** one of the eight registration entries is removed and the same lookups run
- **THEN** the corresponding assertions fail, so the regression tests do not pass vacuously

### Requirement: Skill constructors are named top-level types and may be reused

Each new registration SHALL use a named top-level `AbilityConstructor` returning the declared `CAbilitySpell` subclass; lambda expressions and method references MUST NOT be used (frozen H2 gate). An existing constructor MAY be reused. Rawcodes already registered by `abilityBehaviors` JSON (`AHab`, `Acoi`) SHALL NOT be duplicated.

#### Scenario: Named constructors are independently assertable

- **WHEN** each new named constructor's `create(handleId, alias)` is called directly
- **THEN** it returns the matching concrete ability class, and `AHtb` reuses the same constructor already used by `ANfb`

#### Scenario: JSON-covered rawcodes stay untouched

- **WHEN** the hardcoded human hero section is inspected
- **THEN** `AHab` carries only an explanatory comment and `Acoi` remains commented, with no duplicate `codeToAbilityTypeDefinition` entries

### Requirement: Extended regression tests stay platform-independent and gate-clean

The extended test source SHALL keep using in-memory fixtures and SHALL assert results rather than merely touch lines. Its unregistered-alias control SHALL use a custom rawcode absent from every registration path so that later batches cannot invalidate it. The Java hot-swap subset, effective-line limits, incremental format ratchet and encoding / comment-language gates MUST stay satisfied; the 20 Hz step, seeded randomness and render-thread ownership MUST stay unchanged.

#### Scenario: Test command reports the extended assertions

- **WHEN** `core:test` runs on the Debian 13 VM with the extended test source
- **THEN** the JUnit report lists the new registration and constructor tests with zero failures, and the check suite, strict OpenSpec validation and full build report success without changing the frozen 16-check count or 8 review dimensions

#### Scenario: Control alias stays unregistered

- **WHEN** `A000` is looked up on the same `CAbilityData`
- **THEN** `getAbilityType()` returns null and `createAbility()` falls back to `CAbilityGenericDoNothing`
