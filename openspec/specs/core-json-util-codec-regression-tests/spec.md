# core-json-util-codec-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — JSON conversion and mutation helpers, util value objects and math boundaries, MPQ compression algorithm dispatch, and small w3x map-format parsers — with fixed in-memory byte arrays and text streams, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Remaining JSON conversion and mutation helpers produce observable results

New test sources SHALL drive `JSONObject` and `JSONArray` with fixed maps, collections, tokenizers and pointers, and SHALL assert accumulation, append, increment, put-once, typed get/opt, query, to-map, similarity and number-conversion results plus English failure reasons. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Mutation and conversion helpers are observable

- **WHEN** fixed keys, numeric strings, nested arrays and maps are supplied to accumulation, append, increment, put-once, typed option and query helpers
- **THEN** resulting values, lengths, key sets, serialized text and exceptions with assertable English reasons are checked against fixed expected values

#### Scenario: Malformed JSON inputs fail with English reasons

- **WHEN** fixed non-finite numbers, wrong-typed values, invalid pointers and malformed token streams are supplied
- **THEN** each case throws an exception with an assertable English reason, and no test silently accepts a default value in place of a failure

### Requirement: Util value objects, math boundaries and compression algorithm dispatch remain assertable

New test sources SHALL drive list-item display and property objects, `RenderMathUtils` / `Vector4` / `Quadtree` / `ImageUtils`, and `Huffman` / `ADPCM` / `PKExploder` with fixed in-memory arrays and byte buffers, and SHALL assert field values, geometric results, decoded payloads, dispatch outcomes and English failure reasons.

#### Scenario: Value objects and math boundaries are observable

- **WHEN** fixed arrays, vectors, quadtrees and RGBA buffers are supplied to the remaining util helpers
- **THEN** returned fields, intersection and interpolation results, buffer contents and defaults are asserted against fixed expected values

#### Scenario: Compression dispatch and failures are observable

- **WHEN** fixed compression masks, encoded blocks and truncated buffers are supplied to Huffman, ADPCM and PKExploder paths
- **THEN** decoded bytes, selected dispatch branches and exceptions with assertable English reasons are asserted against fixed expected values

### Requirement: Small w3x format parsers and unit value-object branches remain assertable

New test sources SHALL drive `War3Map`, `w3e` / `w3i` / `w3r` / `wpm` / `doo` / `unitsdoo` / `objectdata` and `units` / `units/manager` / `units/collapsed` with fixed byte blocks and an in-memory `DataSource`, and SHALL assert parsed field values, round-trip bytes, defaults and English failure reasons.

#### Scenario: In-memory map blocks round-trip with asserted fields

- **WHEN** fixed byte blocks are read and written through the existing in-memory data-source and buffer helpers
- **THEN** parsed field values, written byte counts, defaults and equivalence-class dispatch are asserted against fixed expected values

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
