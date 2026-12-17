# core-config-objectdata-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent logic inside core — abilitybuilder configuration value objects, Warcraft III map object-data containers, standard object-data variants, unit object fields and MPQ decompression dispatch — with in-memory byte buffers and text streams, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, a running simulation or weakening frozen gates.

## Requirements

### Requirement: Abilitybuilder configuration objects keep observable field contracts

New test sources SHALL drive abilitybuilder configuration and parser value objects with fixed field combinations, and SHALL assert getter/setter round trips, default values, list fields, enum dispatch and English failure reasons. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Configuration fields round trip

- **WHEN** fixed ids, types, display fields, special fields, override fields and condition/action lists are supplied to configuration and parser objects
- **THEN** each getter returns the asserted value or documented default, list fields keep their order and size, and invalid inputs produce assertable English failure reasons

### Requirement: Object-data containers and standard variants assert stream semantics

New test sources SHALL drive Warcraft III map object-data containers and standard object-data variants with in-memory little-endian streams, in-memory data sources and named recorders, and SHALL assert field values, default values, table counts, written byte counts and English failure reasons.

#### Scenario: Object-data streams round trip typed fields

- **WHEN** fixed in-memory little-endian payloads and change sets are supplied to object-data containers
- **THEN** each typed field, default value, change map, table count and written byte count is asserted against fixed expected values, including empty and malformed payload equivalence classes

#### Scenario: Standard variants assemble tables from memory sources

- **WHEN** fixed in-memory TXT and SYLK payloads are supplied to an in-memory data source
- **THEN** each remaining standard variant returns assertable table counts, named tables and field values without loading licensed assets or real files

### Requirement: Unit object fields and decompression dispatch remain assertable

New test sources SHALL drive remaining unit object field branches and MPQ compression masks with fixed in-memory values, and SHALL assert field results, encoded lengths, dispatch outcomes and English failure reasons.

#### Scenario: Unit object branches are observable

- **WHEN** fixed field maps, aliases, slk names and indexed values are supplied to unit object value classes
- **THEN** field getters, list getters, indexed fallbacks, localized names and failure reasons are asserted against fixed expected values

#### Scenario: Compression masks dispatch with reasons

- **WHEN** fixed in-memory sectors with known compression masks are supplied to the decompressor
- **THEN** decoded payloads, dispatch results, written lengths and English failure reasons of unsupported or malformed masks are asserted against fixed expected values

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
