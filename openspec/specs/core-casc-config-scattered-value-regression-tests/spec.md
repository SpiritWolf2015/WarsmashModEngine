# core-casc-config-scattered-value-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core value surfaces — CASC configuration decoding from memory buffers, FDF parser builder and render widget type-data caching, and scattered value objects, enum parsers and event/receiver dispatch — with fixed in-memory inputs, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: CASC configuration decoding remains assertable

New test sources SHALL drive `ConfigurationFile` with in-memory UTF-8 byte buffers and SHALL assert declared constants, trimmed key/value pairs, whole-line and trailing comments, blank-line handling, duplicate key rejection and missing-assignment rejection with English failure reasons. Tests MUST NOT resolve configuration files from the filesystem or require a CASC installation.

#### Scenario: Configuration buffers decode into fixed maps

- **WHEN** fixed in-memory configuration text is supplied to the byte-buffer constructor
- **THEN** the exposed configuration map, declared constants and exceptions with assertable English reasons are checked against fixed expected values

### Requirement: FDF parser builder and type-data caching remain assertable

New test sources SHALL drive `DataSourceFDFParserBuilder` and `RenderWidgetTypeData` with an in-memory `DataSource`, in-memory `DataTable` / `Element` rows and a named `RenderWidgetTypeData` subclass, and SHALL assert parser construction, requested paths, cache reuse, missing-row behavior and shadow path resolution. Tests MUST NOT require a graphics context, licensed assets or real files.

#### Scenario: Parser and cache outcomes are observable

- **WHEN** fixed in-memory FDF text, object rows, identifiers and shadow names are supplied
- **THEN** constructed parsers, request paths, creation counts, cached values, null results and resolved shadow paths are asserted against fixed expected values

### Requirement: Scattered value objects and enum parsers remain assertable

New test sources SHALL drive the remaining small value objects, enum parsers, event value objects and activation handlers with fixed strings, in-memory `Trigger` instances, fixed fields and named recorders, and SHALL assert field round-trips, declared enum values, parsed sets, handle ids, defaults, recorded player indices and error keys, and English failure reasons. Tests MUST NOT start an audio device, a window or a `CSimulation` game state.

#### Scenario: Small dispatch outcomes are observable

- **WHEN** fixed abbreviations, pathing type lists, identifiers, event dependencies and error keys are supplied
- **THEN** parsed enum values, parsed sets, field getters, cached receivers, event triggers, recorded messages and exceptions with assertable English reasons are asserted against fixed expected values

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
