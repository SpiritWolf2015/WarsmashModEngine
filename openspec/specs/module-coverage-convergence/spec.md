# module-coverage-convergence Specification

## Purpose

Defines the observable contract for converging unit-test coverage on one selected module, so that a legacy codebase gains a reproducible single-module sample without forcing an overall coverage target or weakening frozen gates.

## Requirements

### Requirement: One module is selected by measurable convergence criteria

The change SHALL target exactly one module, chosen by handwritten-source size, the number of zero-coverage packages, the absence of graphics or game-state dependencies and existing test infrastructure. Modules that require a graphics context, a running simulation or heavy fixture construction MUST NOT be selected for this convergence sample.

#### Scenario: Candidate comparison selects the smallest convergent surface

- **WHEN** the generated-source-free denominator is used to compare candidate modules
- **THEN** the selected module is the one with the smallest handwritten-source surface, a single dominant zero-coverage package and an existing JUnit test source set

#### Scenario: High-cost modules are left for later batches

- **WHEN** a candidate package requires a graphics context, simulation state or windowing input
- **THEN** it is recorded as out of scope and no test source is added for it under this capability

### Requirement: Parser regression assertions use in-memory inputs and assert semantics

New test sources SHALL drive the parsing chain from in-memory text and assert concrete observable semantics such as field values, template inheritance, string tables and equivalence classes. Tests MUST NOT require a graphics context, X11 display, licensed game assets or network access, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: In-memory input covers the parsing chain

- **WHEN** a test builds a lexer and parser from an in-memory FDF text and visits the resulting tree
- **THEN** it asserts the resulting data-model values and visitor dispatch outcomes against fixed expected values

#### Scenario: Boundary and malformed inputs are asserted

- **WHEN** empty, minimal, repeated or malformed FDF snippets are supplied
- **THEN** the tests assert the resulting defaults, empty collections or error behavior without weakening the assertions

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts, and the selected module's counts are reported separately

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Frozen scope remains intact

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, no new check script is added, Chinese comments are used in new test sources, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
