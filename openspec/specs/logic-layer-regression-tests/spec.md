# logic-layer-regression-tests Specification

## Purpose

Defines the observable contract for regression tests over pure logic classes, so that boundary and round-trip assertions expose defects, repairs stay behavior-equivalent, and coverage growth is measurable without weakening frozen gates.

## Requirements

### Requirement: Pure logic classes have regression assertions

Classes with no dependency on windowing, input or OpenGL SHALL have unit tests covering boundary values, empty or null streams, serialization round-trips and equivalence classes. These tests SHALL execute as part of the normal build and SHALL NOT require a graphics context or X11 display.

#### Scenario: Boundary and empty-stream inputs

- **WHEN** the normal build runs the test suite
- **THEN** the pure logic tests execute and assert defined behavior for boundary values, empty or null streams and default collection values without a graphics context

#### Scenario: Round-trip and equivalence assertions

- **WHEN** a test writes a value through the serialization or parsing path and reads it back
- **THEN** the round-trip preserves the value and equivalent input forms produce equal results

### Requirement: Defects exposed by assertions are fixed as equivalent rewrites

A defect revealed by a failing regression assertion SHALL be repaired by a structure-equivalent rewrite that keeps the class schema, method signatures, 20 Hz lockstep fixed step, seeded randomness and render-thread state ownership unchanged. Each repair SHALL pass the gates and be recorded as its own local commit.

#### Scenario: Failing assertion turns green after a minimal repair

- **WHEN** a new assertion fails on a pure logic class and the smallest equivalent rewrite is applied
- **THEN** the assertion passes, the format ratchet and repository checks pass, and no new type, field or method is introduced

#### Scenario: Determinism and gate inventory stay intact

- **WHEN** a repair touches a simulation-adjacent pure logic class
- **THEN** the 20 Hz fixed step, seeded randomness and render-thread state ownership are unchanged, and the repository check suite still reports 16 checks

### Requirement: Coverage growth is measurable and the minimum is raised only by approval

After the tests are added, the aggregate line coverage SHALL exceed the first measured baseline of 3.57% and the coverage command SHALL reproduce the numbers. Raising the versioned minimum MUST wait for explicit human approval and MUST be applied consistently across the build configuration, the ops script and the documentation, with a fresh measurement recorded.

#### Scenario: Measured growth is reproducible

- **WHEN** the coverage command runs after the tests are added
- **THEN** it prints per-module and aggregate covered/total line counts above the 3.57% baseline in English, and the gate passes without claiming coverage is adequate

#### Scenario: Minimum is raised only after approval

- **WHEN** the versioned minimum is raised after explicit approval
- **THEN** the build configuration, ops script constant and documentation carry the same value, a fresh measurement is recorded, and no threshold change is presented as evidence of improved quality without the measurement

### Requirement: Frozen gates and source shape stay unchanged

New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits, Chinese comments, English runtime output and the incremental format ratchet. The change MUST NOT add a `tools/checks/check_*.py` script, change CI run steps, or change the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines.

#### Scenario: Source and repository gates pass

- **WHEN** the Java hot-swap shape gate, size gate, incremental format ratchet and repository check suite run
- **THEN** all report zero issues, every new test file passes the incremental ratchet, and the full build succeeds

#### Scenario: Frozen scope remains untouched

- **WHEN** `git diff --stat` and the native image configuration gate are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the gate still reports its frozen markers and 8 dimensions
