# core-mdlx-branch-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent logic inside core — MDLX block version and MDL token dispatch, unit data tables and object values, remaining JSON value-object branches and utility boundaries — with in-memory byte buffers and text streams, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, a running simulation or weakening frozen gates.

## Requirements

### Requirement: MDLX blocks round trip across versions and dispatch MDL tokens

New test sources SHALL write MDLX blocks to in-memory binary buffers at multiple versions, read them back and assert concrete field values, default values, written byte counts, optional-timeline presence and English failure reasons. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Versioned binary round trips are observable

- **WHEN** a fixed MDLX block is written at version 800 and 1000 with fixed field values and optional timelines set or unset, and read back from the in-memory buffer
- **THEN** each field, default value, array length, flag, byte length and written byte count is asserted against the fixed input, including the branches selected by the version

#### Scenario: MDL token dispatch and unknown tokens are observable

- **WHEN** a fixed in-memory MDL token stream is consumed by a model or block reader and written back through a token output stream
- **THEN** the resulting fields, emitted token sequence and defaults are asserted field by field, and an unknown or malformed token produces an assertable English failure reason

### Requirement: Unit data tables and object values assert in-memory semantics

New test sources SHALL drive the data table, element, hashed game object and string key classes with in-memory TXT, SLK and text streams, and SHALL assert localized strings, key sets, field inheritance, aliases, default values, equality and English failure reasons without weakening assertions.

#### Scenario: Data tables parse in-memory streams

- **WHEN** fixed in-memory TXT and SLK payloads are supplied to a data table with a fixed string bundle
- **THEN** the resulting key set, localized string, element fields, inherited fields and default values are asserted against fixed expected values, including empty and malformed payload equivalence classes

#### Scenario: Object values keep field and equality contracts

- **WHEN** fixed field maps, aliases and identifier strings are supplied to element, hashed game object and string key value objects
- **THEN** field getters, list-valued getters, equality, hash and English failure reasons of invalid keys are asserted without silently accepting a default in place of a failure

### Requirement: Remaining JSON and utility boundaries are asserted

New test sources SHALL drive remaining JSON value-object conversions, scopes and failure reasons, and utility boundaries with fixed in-memory values, and SHALL assert observable results and English failure reasons.

#### Scenario: JSON conversions and failures are observable

- **WHEN** fixed typed values, nulls, malformed texts and writer scopes are supplied to JSON objects, arrays and writers
- **THEN** each opt/get conversion, default value, written text and English failure reason is asserted against fixed expected values

#### Scenario: Utility boundaries are observable

- **WHEN** fixed arrays, texts and named recorders are supplied to the remaining utility classes
- **THEN** boundary results, conversion values, iteration counts and failure reasons are asserted against fixed expected values

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts and the core module's counts are reported separately, stating that the denominator stays at six modules

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values, the core minimum stays at 8.8%, and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
