# core-data-logic-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent data-model, datasource, virtual-filesystem and map-parsing packages inside core with in-memory buffers and text streams, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets or weakening frozen gates.

## Requirements

### Requirement: In-memory data and map-parsing round trips assert observable values

New test sources SHALL drive data models, change notifiers, virtual-filesystem helpers and map-parsing value objects from in-memory byte arrays and strings, and SHALL assert concrete field values, default values, written byte counts, emitted text and iteration counts. Tests MUST NOT require a graphics context, X11 display, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Binary and text round trips are observable

- **WHEN** a test writes a data object or map value to an in-memory buffer or text stream and reads it back
- **THEN** it asserts the resulting fields, byte counts and emitted tokens against fixed expected values, including non-default and zero-valued branches

#### Scenario: Boundary and malformed inputs are asserted

- **WHEN** empty, minimal, repeated or malformed in-memory buffers and text snippets are supplied
- **THEN** the tests assert the resulting defaults, empty collections or error behavior without weakening the assertions

### Requirement: Descriptor, filesystem and notifier outcomes are asserted

New test sources SHALL drive datasource descriptors, virtual-filesystem path nodes, change listeners and parsing helpers with fixed inputs, and SHALL assert the selected handler, path resolution result, iteration outcome, callback count and failure reason against fixed expected values.

#### Scenario: Dispatch and path outcomes are observable

- **WHEN** a test drives a descriptor or virtual-filesystem helper with a fixed in-memory input
- **THEN** it asserts the dispatched outcome, the resolved path or iteration count and any failure reason against fixed expected values

#### Scenario: Notifier callbacks are observable

- **WHEN** a test registers a named listener and applies a fixed sequence of changes
- **THEN** it asserts the number, order and payload of the recorded callbacks against fixed expected values

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions, stating which generated sources remain in each denominator. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts, the selected module's counts are reported separately, and the generated sources still counted in each denominator are stated

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
