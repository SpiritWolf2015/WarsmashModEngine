# core-trigger-scope-residual-catch-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the trigger execution scope default-value and factory surfaces, mutable object-data residual dispatch and JSON residual exception fallbacks in core, with in-memory triggers, tables and fixed text, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Trigger execution scope defaults and factories remain assertable

New test sources SHALL drive `CommonTriggerExecutionScope` with in-memory `Trigger` instances and `TriggerExecutionScope.EMPTY`, and SHALL assert default getter values, copy-constructor behavior and the observable results of every static scope factory. Tests MUST NOT require a graphics context, a `CSimulation` state or licensed assets, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Scope defaults and factories are observable

- **WHEN** every declared getter and static scope factory is enumerated through fixed in-memory arguments
- **THEN** null/zero default values, copied triggers, returned non-null scopes and declared `NullPointerException` contracts are asserted against fixed expected values

### Requirement: Mutable object-data residual dispatch remains assertable

New test sources SHALL drive `MutableObjectData.copySelectedObjects` and `get` with in-memory original/custom `ObjectDataChangeEntry` fixtures, and SHALL assert the copied entry identifiers, resolved objects, cache identity and parent codes. Tests MUST NOT require a running simulation or licensed assets.

#### Scenario: Copy and lookup branches are observable

- **WHEN** original and custom change entries are supplied through in-memory object data
- **THEN** copied old/new ids, non-null resolved objects, cache identity and parent codes are asserted against fixed expected values

### Requirement: JSON residual exception fallbacks remain assertable

New test sources SHALL drive `JSONObject` / `JSONArray` optional converters, queries, similarity and writers with malformed values, missing pointers, a named throwing-equals object and a failing custom serialization, and SHALL assert default values, null query results and English failure reasons. Tests MUST NOT require real files or a running simulation.

#### Scenario: JSON fallbacks are observable

- **WHEN** fixed malformed values, missing pointers and throwing collaborators are supplied
- **THEN** typed defaults, null results, false similarity and wrapped `JSONException` messages are asserted against fixed expected values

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
