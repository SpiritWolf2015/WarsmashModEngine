# core-mdx-sequence-dispatch-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — MDX animation-sequence static tables and data objects, sequence-tag selection dispatch, target-type parsing and combat value objects, and camera, upgrade and archive value objects — with fixed in-memory byte arrays and text streams, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: MDX animation-sequence tables and data objects produce observable results

New test sources SHALL drive the MDX animation-sequence helpers with fixed in-memory `MdlxSequence`, `MdlxTimeline` and `MdlxAnimatedObject` inputs, and SHALL assert static tables, tag sets, frame/value arrays, scalar lookups, priority dispatch and field values. Tests MUST NOT require a graphics context, licensed assets or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Static tables and timeline objects are observable

- **WHEN** fixed names, interpolation types, extents and timelines are supplied to the animation-sequence helpers
- **THEN** static-table mappings, populated primary and secondary tag sets, frame/value/in-tan/out-tan arrays, bounds and scalar values are checked against fixed expected values

#### Scenario: Priority and inheritance dispatch is observable

- **WHEN** fixed batches, emitters, generic objects and parent identifiers are supplied to the setup and lookup helpers
- **THEN** priority results, object identity, inherited flags and fields are asserted against fixed expected values

### Requirement: Sequence-tag selection and match dispatch remain assertable

New test sources SHALL drive `SequenceUtils.filterSequences`, `selectSequence` and `matchCount` with fixed animation names and tag sets, and SHALL assert filtered index lists, selected sequences, match counts and defaults for empty and repeated tag sets.

#### Scenario: Tag filtering and selection produce fixed outcomes

- **WHEN** fixed animation-name lists and primary or secondary tag sets are supplied
- **THEN** filtered sequences with their indices, selected sequences and match counts are asserted against fixed expected values

### Requirement: Target-type parsing and combat value objects remain assertable

New test sources SHALL drive `CTargetType.parseTargetType`, `parseTargetTypeSet`, `CWeaponType`, `CAttackType`, `CRegenType` and the remaining combat enums with fixed strings, lists and identifiers, and SHALL assert enum values, set contents, handle IDs, conversion results and English failure reasons.

#### Scenario: Target-type strings parse into deterministic sets

- **WHEN** fixed target-type strings, lists, malformed tokens and identifiers are supplied
- **THEN** parsed enums, resulting sets, handle IDs and exceptions with assertable English reasons are asserted against fixed expected values

### Requirement: Camera, upgrade and archive value objects produce observable results

New test sources SHALL drive `CameraSetup`, `CameraPreset`, `CUpgradeData`, `CUnitRace`, `ArchivedFile` and the related in-memory value objects with fixed fields and byte buffers, and SHALL assert field values, defaults, round-trip bytes, written byte counts and English failure reasons.

#### Scenario: In-memory value objects round-trip with asserted fields

- **WHEN** fixed fields, buffers and table entries are read and written through the existing in-memory helpers
- **THEN** returned fields, defaults, round-trip bytes, written byte counts and equivalence-class dispatch are asserted against fixed expected values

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
