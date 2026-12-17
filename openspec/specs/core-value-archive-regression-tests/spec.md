# core-value-archive-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent logic inside core — JSON serialization and construction, object-data changeset streams, mutable object data callbacks, MPQ compression values and CASC virtual-file-system dispatch — with in-memory byte buffers and text streams, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, a running simulation or weakening frozen gates.

## Requirements

### Requirement: JSON serialization and construction keep observable text and failure reasons

New test sources SHALL drive JSON object and array construction, writers, converters and similarity checks with fixed in-memory values, and SHALL assert emitted text, indentation, quoted strings, wrapped values, typed conversions and English failure reasons. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Writers emit exact text

- **WHEN** fixed nested values, indentation factors and writer targets are supplied to JSON objects and arrays
- **THEN** the emitted text, indentation, escape sequences and written length are asserted against fixed expected values, including null, number, string, array and object forms

#### Scenario: Constructors and converters keep equivalence classes

- **WHEN** fixed strings, token streams, maps, collections, beans and primitive arrays are supplied to JSON constructors and static converters
- **THEN** the resulting values, `wrap` / `similar` / `toMap` / `toJSONArray` outcomes and English failure reasons of malformed inputs are asserted against fixed expected values

### Requirement: Object-data changesets and mutable data assert stream and callback semantics

New test sources SHALL drive changeset load/save/merge/rename paths and mutable object data with in-memory little-endian streams and named recorders, and SHALL assert field values, default values, variable-type dispatch, callback counts and English failure reasons.

#### Scenario: Changeset streams round trip typed fields

- **WHEN** fixed in-memory little-endian payloads are supplied to changeset table loaders and writers
- **THEN** each typed field, default value, written byte count, kind detection and variable-type dispatch is asserted against fixed expected values, including empty and malformed payload equivalence classes

#### Scenario: Mutable data callbacks and aliases are observable

- **WHEN** fixed field changes, aliases, ids and collision-handling inputs are supplied to mutable object data and its change listener recorder
- **THEN** field getters, change maps, callback counts, merge results and English failure reasons are asserted without silently accepting a default in place of a failure

### Requirement: Compression and virtual-file-system boundaries remain assertable

New test sources SHALL drive MPQ compression modes, archived-file values and virtual-file-system path dispatch with fixed in-memory buffers and path strings, and SHALL assert round-trip results, encoded lengths, path nodes and English failure reasons.

#### Scenario: Compression modes and path results are observable

- **WHEN** fixed byte payloads, compression modes, archive values and path strings are supplied
- **THEN** decoded payloads, encoded lengths, flags, path nodes, lookup results and failure reasons are asserted against fixed expected values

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
