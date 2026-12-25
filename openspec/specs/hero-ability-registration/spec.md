# hero-ability-registration Specification

## Purpose

Defines the observable contract for resolving a hero skill rawcode through `CAbilityData.registerCodes()` into a constructible `CAbilityType`, producing the concrete `CAbility` through a named `AbilityConstructor`, and keeping that wiring assertable by platform-independent regression tests without a graphics context, licensed assets or a running simulation.

## Requirements

### Requirement: Registered hero ability aliases resolve to constructible ability types

When `CAbilityData` is assembled from an in-memory `ObjectData` whose `GameObject` reports a hero skill rawcode in its `code` SLK tag, `getAbilityType()` SHALL return a non-null `CAbilityType` whose alias and code match the requested rawcode and whose level count matches the configured `levels` field. An alias with no registered `CAbilityTypeDefinition` SHALL return null so that the missing registration stays observable.

#### Scenario: Water elemental alias resolves after registration

- **WHEN** an in-memory `GameObject` for `AHwe` with `code=AHwe` and `levels=3` is supplied and `CAbilityData.registerCodes()` has run
- **THEN** `getAbilityType(AHwe)` is non-null, its alias and code both equal `AHwe`, and `getLevelCount()` equals 3

#### Scenario: Unregistered hero ability stays empty

- **WHEN** a rawcode that has no entry in `codeToAbilityTypeDefinition` (such as the custom `A000` alias) is looked up on the same `CAbilityData`
- **THEN** `getAbilityType()` returns null and `createAbility()` falls back to `CAbilityGenericDoNothing`, so tests that assert a concrete ability type fail rather than pass vacuously

### Requirement: Named ability constructors produce the concrete ability

`CAbilityData.createAbility()` for a registered hero skill SHALL return the concrete `CAbilitySpell` subclass produced by the versioned named `AbilityConstructor`, not the do-nothing fallback. The named constructor for `AHwe` SHALL return a `CAbilitySummonWaterElemental` whose base order id is `waterelemental`. Constructors SHALL be top-level named types; lambda expressions and method references MUST NOT be used, in line with the frozen H2 hot-swap gate.

#### Scenario: Registered alias creates the summon ability

- **WHEN** `createAbility(AHwe, handleId)` is called with in-memory editor fields sufficient for `populate()`
- **THEN** the returned `CAbility` is a `CAbilitySummonWaterElemental` and is not a `CAbilityGenericDoNothing`

#### Scenario: Named constructor is independently assertable

- **WHEN** `CAbilityDataFactorySummonWaterElemental.create(handleId, AHwe)` is called directly
- **THEN** a `CAbilitySummonWaterElemental` is returned and its `getBaseOrderId()` equals `OrderIds.waterelemental`

### Requirement: Registration regression tests stay platform-independent and gate-clean

New test sources SHALL use existing in-memory fixtures (`FixedObjectData`, `Element`, `DataTable`) and SHALL assert results rather than merely touch lines. They MUST NOT require licensed assets, a graphics context or a running `CSimulation`, and SHALL satisfy the Java hot-swap subset, effective-line limits, incremental format ratchet and encoding / comment-language gates. The 20 Hz step, seeded randomness and render-thread ownership MUST stay unchanged.

#### Scenario: Test command reports the assertions

- **WHEN** the `core:test` task runs on the Debian 13 VM with the new test source present
- **THEN** the JUnit report lists the registration and constructor tests with zero failures, and the repository check suite, strict OpenSpec validation and full build all report success without changing the frozen 16-check count or 8 review dimensions

#### Scenario: Gates stay unchanged

- **WHEN** `git diff --stat` and the check suite are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and `check_java_format.py` still uses the same mechanical-split exemption set
