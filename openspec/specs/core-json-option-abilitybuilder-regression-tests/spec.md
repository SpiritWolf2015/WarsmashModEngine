# core-json-option-abilitybuilder-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — JSON option, annotation and writer helpers, mutable object-data SLK tag dispatch and change-set copying, deterministic JASS text generation, and abilitybuilder configuration, template and gameplay-constant value objects — with fixed in-memory inputs, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: JSON option, annotation and writer helpers produce observable results

New test sources SHALL drive `JSONObject` and `JSONArray` with fixed maps, collections, pointers, writers and bean inputs, and SHALL assert annotation lookups, indented and compact text, typed options, query results, map views, similarity and English failure reasons. Tests MUST NOT require a graphics context, licensed assets or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Helpers return fixed values and reasons

- **WHEN** fixed keys, enum classes, numeric strings, pointers and writers are supplied to the option, annotation, query, conversion and writer helpers
- **THEN** returned values, serialized text, map contents and exceptions with assertable English reasons are checked against fixed expected values

### Requirement: Mutable object-data SLK tag dispatch and change-set copying remain assertable

New test sources SHALL drive `MutableObjectDataMutableGameObject` and `MutableObjectData` with fixed in-memory meta tables, change sets and aliases, and SHALL assert Data-tag dispatch, use-specific outcomes, name and code fallbacks, field lookups, copied change lists and notification results.

#### Scenario: SLK tag dispatch and copying are observable

- **WHEN** fixed abilities-type meta entries, use-specific lists, aliases and change sets are supplied
- **THEN** read tag results, fallback values, copied change lists, generated identifiers and notification outcomes are asserted against fixed expected values

### Requirement: JASS text generation produces deterministic text

New test sources SHALL drive `JassTextGeneratorImpl1` with fixed keys, types, expressions and statement lists, and SHALL assert generated user-data expressions, cast and ability identifiers, local declarations, anonymous function names, function pointers and finished writer content.

#### Scenario: Generated text is fixed for fixed inputs

- **WHEN** fixed keys, generator types, expressions, statement lists and writer targets are supplied
- **THEN** every generated string, declared local, anonymous function name and finished output is checked against fixed expected values

### Requirement: Abilitybuilder configuration, template and gameplay-constant objects remain assertable

New test sources SHALL drive `AbilityBuilderConfiguration`, `AbilityBuilderParser`, `StatBuffFromDataField`, the abilitybuilder definition classes and `CGameplayConstants` with fixed in-memory tables and fields, and SHALL assert field round-trips, defaults, dispatch outcomes, parsed configuration and English failure reasons.

#### Scenario: Value-object fields and dispatch are observable

- **WHEN** fixed fields, tables, configuration text and identifiers are supplied
- **THEN** returned fields, defaults, parsed entries, dispatch outcomes and exceptions with assertable English reasons are asserted against fixed expected values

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
