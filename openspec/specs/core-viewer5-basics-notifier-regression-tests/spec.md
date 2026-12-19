# core-viewer5-basics-notifier-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core logic — viewer5 base-layer path resolution and small resource, grid, batch and audio value objects, simulation item/classification value objects and state notifiers, and remaining level-data and definition shells — with fixed in-memory inputs, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Viewer5 base-layer path resolution and small value objects produce observable results

New test sources SHALL drive the viewer5 base-layer resolver and small value objects with fixed in-memory inputs, and SHALL assert resolved paths, field values and English failure reasons. Tests MUST NOT require a graphics context, licensed assets or a running simulation, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Base-layer helpers return fixed values

- **WHEN** fixed paths, in-memory file tables, keys, positions and collections are supplied to the resolver, resource, grid, batch and audio helpers
- **THEN** resolved paths, existence flags, fields, load and detach outcomes and exceptions with assertable English reasons are checked against fixed expected values

### Requirement: Simulation value objects and state notifiers remain assertable

New test sources SHALL drive `CItemType`, `CUnitClassification`, `CUnitStateNotifier` and `CPlayerStateNotifier` with fixed constructor arguments, editor keys, display names and named listener recorders, and SHALL assert all exposed getters, key parsing, display-name round-trips, subscribe/unsubscribe behavior and every notification dispatch.

#### Scenario: Value objects and notifications are observable

- **WHEN** fixed constructor arguments, editor keys, display names and named listener recorders are supplied
- **THEN** getter values, parsed classifications, display names and recorded notification method names are asserted against fixed expected values

### Requirement: Remaining shells and small dispatch objects remain assertable

New test sources SHALL drive the remaining level-data and ability-definition shells, forwarding receivers and small player, render, targeting, dialog, camera and unit value objects with fixed in-memory tables and inputs, and SHALL assert field round-trips, defaults and dispatch outcomes without a graphics context or a running simulation.

#### Scenario: Shell fields and dispatch are observable

- **WHEN** fixed fields, tables, identifiers and in-memory inputs are supplied
- **THEN** returned fields, defaults and dispatch outcomes are asserted against fixed expected values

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
