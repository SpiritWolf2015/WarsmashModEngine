# core-json-syntax-objectdata-variants-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining JSON syntax and writer dispatch, standard object-data IO-failure wrapping, mutable game-object editor-category name dispatch and map changeset-file variants in core, with fixed in-memory inputs and named fixtures, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: JSON syntax failures and writer dispatch remain assertable

New test sources SHALL drive `JSONObject` through in-memory tokeners, maps and writers, and SHALL assert English syntax failure reasons, null-key rejection, and written text for null, numbers, enums, map, collection, array, boolean and JSONString values. Tests MUST NOT require real files or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Syntax and writer outcomes are observable

- **WHEN** fixed malformed JSON texts, maps and typed values are supplied to the constructors and writer
- **THEN** exceptions with assertable English reasons, registered keys and emitted JSON text are asserted against fixed expected values

### Requirement: Standard object-data IO failures remain assertable

New test sources SHALL drive every `StandardObjectData` loader with a named `DataSource` that rejects all resources except the world-edit strings file, and SHALL assert that each loader wraps the resulting `IOException` in a `RuntimeException` with the original cause. Tests MUST NOT require real files or licensed assets.

#### Scenario: Every loader wraps IO failures

- **WHEN** the failing data source is supplied to the standard object-data constructor and all loaders are invoked
- **THEN** the number of loaders and the wrapped `IOException` cause of each failure are asserted against fixed expected values

### Requirement: Editor-category name dispatch remains assertable

New test sources SHALL drive `MutableObjectDataMutableGameObject.getName` through in-memory SLK tables, metadata and changesets for every `MutableObjectDataWorldEditorDataType`, and SHALL assert declared names, buff-tip fallback names and localized unknown names. Tests MUST NOT require a running simulation or licensed assets.

#### Scenario: Category names are observable

- **WHEN** fixed names, categories, buff tips and localized strings are supplied through in-memory object data
- **THEN** resolved names for each editor category, fallback names and unknown-name text are asserted against fixed expected values

### Requirement: Map changeset-file variants remain assertable

New test sources SHALL drive both `Warcraft3MapObjectData.load` and `Warcraft3MapRuntimeObjectData.load` with a memory data source holding standard assets plus empty changeset binaries for every declared map changeset path, and SHALL assert the assembled data tables and requested paths. Tests MUST NOT require real files or licensed assets.

#### Scenario: Every declared changeset path is consumed

- **WHEN** fixed standard assets and per-extension empty changeset bytes are supplied
- **THEN** both load results, the number of assembled data tables and the recorded request paths are asserted against fixed expected values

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
