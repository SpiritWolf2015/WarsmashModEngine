# core-ability-definition-scene-dispatch-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — ability-definition shells assembled from in-memory game objects, viewer5 update and scene callbacks, forwarding receivers and scattered dispatch and value objects, and residual named methods on deep-water classes — with fixed in-memory inputs, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Ability-definition shells produce observable ability types

New test sources SHALL drive the ability-definition classes through `createAbilityType` with fixed in-memory `GameObject` fields, and SHALL assert returned aliases, level-data getters and English failure reasons. Tests MUST NOT require a graphics context, licensed assets or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Definitions return fixed ability types

- **WHEN** fixed levels, codes, target lists and level fields are supplied to definition classes
- **THEN** returned aliases, level-data values and exceptions with assertable English reasons are checked against fixed expected values

### Requirement: Viewer5 update and scene callbacks remain assertable

New test sources SHALL drive `Emitter`, `SimpleScene`, `WorldScene`, `EmittedObjectUpdater`, `WorldSceneInstanceProcessor` and `Model` with named in-memory fixtures, and SHALL assert emission, removal, update and movement outcomes without a graphics context or licensed assets.

#### Scenario: Scene callbacks are observable

- **WHEN** fixed instances, frames, positions and emitted objects are supplied to the emitter and scene callbacks
- **THEN** emitted-object lists, alive counters, positions and update outcomes are asserted against fixed expected values

### Requirement: Forwarding receivers and scattered dispatch objects remain assertable

New test sources SHALL drive the remaining activation and target-check receivers, render-side data holders, targeting visitors, camera, dialog, unit, data and abilitybuilder value objects with fixed in-memory inputs and named recorders, and SHALL assert field round-trips, defaults, dispatch outcomes and English failure reasons.

#### Scenario: Receiver and dispatch outcomes are observable

- **WHEN** fixed fields, identifiers, visitor targets and in-memory instances are supplied
- **THEN** returned fields, dispatch outcomes, defaults, recorded error keys and exceptions with assertable English reasons are asserted against fixed expected values

### Requirement: Residual named methods on deep-water classes remain assertable

New test sources SHALL drive deep-water classes with fixed in-memory maps, meta tables, aliases and byte buffers, and SHALL assert writer output, annotation depths, names, SLK tag dispatch, copied change lists and English failure reasons. Tests SHALL reuse existing in-memory fixtures and MUST NOT duplicate assertions already present in earlier test files.

#### Scenario: Residual methods return fixed values

- **WHEN** fixed maps, writers, names, meta entries, aliases, tables and compression masks are supplied
- **THEN** serialized text, annotation results, names, tag values, copied lists and exceptions with assertable English reasons are asserted against fixed expected values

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
