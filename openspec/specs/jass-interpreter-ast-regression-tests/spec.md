# jass-interpreter-ast-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the JASS interpreter AST and execution instructions with in-memory assembly and named recorders, so that a fourth module gains measurable coverage growth without requiring a graphics context, licensed assets, a running simulation or weakening frozen gates.

## Requirements

### Requirement: Interpreter semantics are asserted through in-memory AST assembly

New test sources SHALL drive the interpreter through in-memory AST nodes, scopes, values and named recorders, and SHALL assert concrete observable semantics such as scope resolution, type and value conversion, expression and statement evaluation, and failure reasons. Tests MUST NOT require a graphics context, X11 display, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Scope and value transitions are observable

- **WHEN** a test assembles scopes, values and expression or statement nodes in memory and evaluates them
- **THEN** it asserts the resulting field values, resolution outcomes and failure reasons, including rejected and duplicate-name branches, against fixed expected values

#### Scenario: Boundary and malformed inputs are asserted

- **WHEN** empty, minimal, repeated or malformed in-memory inputs are supplied to the interpreter chain
- **THEN** the tests assert the resulting defaults, empty collections or error behavior without weakening the assertions

### Requirement: Execution instructions and visitors are asserted

New test sources SHALL drive execution instructions and value, expression and cast visitors with fixed inputs, and SHALL assert the resulting dispatch outcomes, instruction pointer movement and conversion results against fixed expected values.

#### Scenario: Instruction and visitor outcomes are observable

- **WHEN** a test drives an execution instruction or a visitor with a fixed in-memory input
- **THEN** it asserts the dispatched outcome, the resulting value or instruction pointer and any failure reason against fixed expected values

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
