# zero-coverage-logic-regression-tests Specification

## Purpose

Defines the observable contract for closing zero-coverage handwritten logic packages with ordered regression assertions, so that coverage growth is measurable under a generated-source-free denominator while frozen gates and lockstep determinism stay intact.

## Requirements

### Requirement: Zero-coverage handwritten packages are prioritized for regression tests

Packages with zero covered lines after generated sources are excluded SHALL be prioritized by uncovered line count and by the absence of windowing, input or OpenGL dependencies. Their tests SHALL assert boundary values, empty or null streams, serialization round-trips and equivalence classes, SHALL execute as part of the normal build, and SHALL NOT require a graphics context or X11 display.

#### Scenario: Selection uses the handwritten-source denominator

- **WHEN** the zero-coverage package inventory is produced from the coverage reports
- **THEN** ANTLR, JFlex/Bison and protoc outputs are excluded, and the remaining zero-coverage packages are ranked by uncovered handwritten lines and platform independence

#### Scenario: New tests run in the normal build

- **WHEN** the normal build runs the test suite for the selected packages
- **THEN** the boundary, empty-stream, round-trip and equivalence assertions execute and pass without a graphics context

### Requirement: Coverage growth is measured under both denominators

After the tests are added, aggregate line coverage SHALL be reported both with and without generated sources, and the handwritten-source coverage SHALL exceed its measured pre-change baseline of 5.10%. Raising a versioned minimum MUST wait for explicit human approval and MUST NOT be presented as evidence of quality.

#### Scenario: Growth is reproducible under both denominators

- **WHEN** the coverage command runs after the tests are added
- **THEN** it prints English per-module and aggregate covered/total line counts for both the full and handwritten-source denominators, with the handwritten-source ratio above 5.10%

#### Scenario: Minimum stays unchanged without approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the build configuration and ops script constant keep their versioned values, and the gate passing is not reported as coverage being adequate

### Requirement: New test sources satisfy the frozen source shape

New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits, Chinese comments and the incremental format ratchet. The change MUST NOT add a `tools/checks/check_*.py` script, change CI run steps, or change the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines.

#### Scenario: Source and repository gates pass

- **WHEN** the Java hot-swap shape gate, size gate, incremental format ratchet and repository check suite run
- **THEN** all report zero issues, every new test file passes the incremental ratchet, and the full build succeeds

### Requirement: Simulation determinism and frozen scope stay unchanged

Tests touching simulation-adjacent packages MUST NOT change the 20 Hz fixed step, seeded randomness or render-thread state ownership, and the frozen specification set MUST NOT carry a diff.

#### Scenario: Determinism and frozen scope remain intact

- **WHEN** a test touches a simulation-adjacent package and `git diff --stat` is inspected
- **THEN** the 20 Hz fixed step, seeded randomness and render-thread state ownership are unchanged, and no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff
