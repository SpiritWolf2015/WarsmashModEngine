# core-unitdata-static-utility-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — unit-data and mutable object-data containers, w3x object-data change sets and small-format fields, static byte/hash utilities, and configuration and enum value objects — with fixed in-memory byte arrays and text streams, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Unit-data and mutable object-data containers produce observable results

New test sources SHALL drive `DataTable`, `Element`, `HashedGameObject`, `MutableObjectData` and `MutableObjectDataMutableGameObject` with fixed in-memory tables, keys and change sets, and SHALL assert field values, inheritance, change notifications, typed getters and English failure reasons. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Field and change-set branches are observable

- **WHEN** fixed tables, keys, inherited fields and change sets are supplied to the container helpers
- **THEN** returned fields, notification counts, inheritance outcomes, serialized values and exceptions with assertable English reasons are checked against fixed expected values

#### Scenario: Malformed or absent keys fail with English reasons

- **WHEN** unknown keys, wrong-typed values and malformed change-set entries are supplied
- **THEN** each case throws an exception with an assertable English reason or returns a documented default, and no test silently accepts a default value in place of a failure

### Requirement: w3x object-data change sets and small-format fields round-trip in memory

New test sources SHALL drive `Warcraft3MapObjectData`, `Warcraft3MapRuntimeObjectData`, `Unit`, `War3MapDoo` and the remaining `parsers/w3x` small-format helpers with fixed byte blocks and an in-memory `DataSource`, and SHALL assert parsed field values, round-trip bytes, defaults, written byte counts and English failure reasons.

#### Scenario: In-memory map blocks round-trip with asserted fields

- **WHEN** fixed byte blocks are read and written through the existing in-memory data-source and buffer helpers
- **THEN** parsed field values, written byte counts, defaults and equivalence-class dispatch are asserted against fixed expected values

### Requirement: Static byte and hash utilities and configuration/enum value objects remain assertable

New test sources SHALL drive `BinaryReader`, `Cryption`, `Compression`, `War3MapConfig`, `CBasePlayer`, the trigger enum types, `Variations` and `SecondaryTag` with fixed buffers, masks and constant inputs, and SHALL assert read boundaries, hash and crypt values, mask dispatch, configuration fields, enum conversions and constant-table mappings.

#### Scenario: Static utilities produce fixed values

- **WHEN** fixed byte buffers, hash keys, compression masks and malformed inputs are supplied
- **THEN** read results, hash and crypt values, dispatch outcomes and exceptions with assertable English reasons are asserted against fixed expected values

#### Scenario: Configuration and enum values are observable

- **WHEN** fixed configuration inputs, enum names and constant-table keys are supplied
- **THEN** field values, enum conversions, declared constant counts and constant-table mappings are asserted against fixed expected values

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts and the core module's counts are reported separately, stating that the denominator stays at six modules

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values, the core minimum stays at 8.8, and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
