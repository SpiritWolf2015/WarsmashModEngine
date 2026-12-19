# core-residual-value-binary-format-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — in-memory binary writers and CASC/MPQ parsers, static tools and Gson adapters, scattered value objects and dispatch helpers, and residual named methods on JSON and mutable object data — with fixed in-memory inputs, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: In-memory binary formats produce observable results and reasons

New test sources SHALL drive `BinaryWriter`, `IndexFile`, `BankStream` and `Compression` with fixed byte buffers and arrays, and SHALL assert written bytes, parsed fields, position changes and English failure reasons. Tests MUST NOT require real files, licensed assets or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Binary helpers return fixed values and reasons

- **WHEN** fixed buffers, arrays, page headers and compression masks are supplied to the writer, parser and decompression helpers
- **THEN** written bytes, parsed values, position changes and exceptions with assertable English reasons are checked against fixed expected values

### Requirement: Static tools and adapters remain assertable

New test sources SHALL drive `RuntimeTypeAdapterFactory`, `RuntimeTypeAdapterFactoryTypeAdapter`, `ListItemMapProperty`, `AbstractListItemProperty`, `OrderIdUtils` and `OrderIds` with fixed in-memory Gson instances, tables, enum values and strings, and SHALL assert subtype registration, JSON round-trips, comparisons, static mappings and English failure reasons.

#### Scenario: Tool and adapter outcomes are observable

- **WHEN** fixed base types, subtype labels, enum values, raw strings and order identifiers are supplied
- **THEN** registered subtypes, round-tripped text, comparison results, mapped identifiers and exceptions with assertable English reasons are asserted against fixed expected values

### Requirement: Scattered value objects and dispatch helpers remain assertable

New test sources SHALL drive the remaining value objects, visitors, render-side data holders and viewer5 base classes with fixed in-memory inputs and named fixtures, and SHALL assert field round-trips, dispatch outcomes, defaults and state transitions without a graphics context or a running simulation.

#### Scenario: Value objects and dispatch are observable

- **WHEN** fixed fields, identifiers, visitor targets and in-memory instances are supplied
- **THEN** returned fields, dispatch outcomes, defaults and state changes are asserted against fixed expected values

### Requirement: Residual named methods on deep-water classes remain assertable

New test sources SHALL drive `JSONObject`, `JSONArray`, `HashedGameObject`, `MutableObjectDataMutableGameObject`, `MutableObjectData`, `CGameplayConstants` and the object-data containers with fixed in-memory maps, meta tables and aliases, and SHALL assert annotation depths, writer output, names, SLK tag dispatch, copied change lists and getter values. Tests SHALL reuse existing in-memory fixtures and MUST NOT duplicate assertions already present in earlier test files.

#### Scenario: Residual methods return fixed values

- **WHEN** fixed maps, writers, names, meta entries, aliases and in-memory tables are supplied
- **THEN** annotation results, serialized text, names, tag values, copied lists and getter values are asserted against fixed expected values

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
