# core-player-trigger-value-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — player and trigger value objects, ability and unit value objects, and the residual branches of mutable object data, JSON helpers, hashed game objects and compression dispatch — with fixed in-memory inputs, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Player and race-manager value objects produce observable results

New test sources SHALL drive player enums, `CRaceManager`, `CRaceManagerEntry` and the related player value objects with fixed keys, identifiers and bit masks, and SHALL assert lookup results, defaults, entry counts, handle IDs and English failure reasons. Tests MUST NOT require a graphics context, licensed assets or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Race and color lookups are observable

- **WHEN** fixed race keys, preference bit masks, indices and color indices are supplied
- **THEN** entries, races, preferences, defaults, counts and exceptions with assertable English reasons are checked against fixed expected values

### Requirement: Trigger, unit and ability value objects remain assertable

New test sources SHALL drive `StringList`, `TriggerCondition`, `NonStackingStatBuff`, `CUnitTypeJass`, `COrderButton`, ability type definitions and level-data objects with fixed fields and identifiers, and SHALL assert field round-trips, defaults, dispatch outcomes, handle IDs and English failure reasons.

#### Scenario: Value-object fields and dispatch are observable

- **WHEN** fixed fields, lists, identifiers and visitor inputs are supplied
- **THEN** returned fields, defaults, collection contents and dispatch outcomes are asserted against fixed expected values

### Requirement: Residual container, JSON and compression branches remain assertable

New test sources SHALL drive `MutableObjectData`, `MutableObjectDataMutableGameObject`, `JSONObject`, `JSONArray`, `HashedGameObject`, `Compression` and the object-data containers with fixed in-memory tables, buffers and masks, and SHALL assert the equivalence classes and failure reasons not covered by earlier batches.

#### Scenario: Residual equivalence classes are observable

- **WHEN** fixed tables, change sets, byte buffers, masks and malformed inputs are supplied
- **THEN** returned fields, notification outcomes, decoded payloads, dispatch results and exceptions with assertable English reasons are asserted against fixed expected values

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
