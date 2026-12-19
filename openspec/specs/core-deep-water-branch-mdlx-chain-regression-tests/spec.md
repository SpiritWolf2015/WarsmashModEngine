# core-deep-water-branch-mdlx-chain-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining deep-water branches in core — game-object name fallback chains, numeric field helpers, in-memory TXT/SLK parsing equivalence classes, and MDLX generic-object header flags, timeline dispatch and token iteration — with fixed in-memory inputs and named fixtures, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Game-object name fallback chains remain assertable

New test sources SHALL drive `HashedGameObject` through a named subclass and `WarcraftObject` through in-memory `WarcraftData` tables, and SHALL assert name fallback chains, WESTRING localization, campaign names, editor suffixes and numeric field helpers. Tests MUST NOT use real files or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Name chains and helpers return fixed values

- **WHEN** fixed names, codes, WESTRING keys, campaign flags, suffixes and numeric fields are supplied through in-memory object data
- **THEN** resolved names, localized text, unknown-name text, suffix spacing, clamped field values and container views are asserted against fixed expected values

### Requirement: In-memory TXT and SLK parsing remains assertable

New test sources SHALL drive `DataTable.readTXT` and `DataTable.readSLK` with in-memory byte streams, and SHALL assert BOM handling, whole-line and trailing comments, sections, quoted commas, comma lists, the `canProduce` flag, flipped and unflipped bounds, option-line skipping, unusual headers and null streams. Tests MUST NOT require real files or licensed assets.

#### Scenario: Text parsing equivalence classes are observable

- **WHEN** fixed TXT and SLK text buffers are supplied to the parsing entry points
- **THEN** parsed fields, registered keys, empty results and exceptions with assertable reasons are asserted against fixed expected values

### Requirement: MDLX generic-object and timeline dispatch remains assertable

New test sources SHALL drive `MdlxGenericObject`, `MdlxAnimatedObject` and `WrappedMdlTokenIterator` through a named subclass, in-memory binary and token streams and fixed timelines, and SHALL assert header flags, timeline dispatch, byte lengths, binary round-trips and token results. Tests MUST NOT require a graphics context, an `MdxModel` or licensed assets.

#### Scenario: MDLX chain outcomes are observable

- **WHEN** fixed flags, tags, byte headers and MDL token blocks are supplied
- **THEN** emitted token text, object ids, parent ids, accumulated flag bits, timeline counts, written byte positions, iterator results and byte lengths are asserted against fixed expected values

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
