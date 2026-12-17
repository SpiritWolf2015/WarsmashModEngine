# test-coverage-tracking Specification

## Purpose
Defines the observable contract for tracking unit-test coverage as a repeatable repository metric, so that coverage reports and a ratchet-style gate are produced by the normal build and the unified ops entry point.

## Requirements

### Requirement: Coverage reports are produced by the normal build

The normal build and check tasks SHALL produce a machine-readable XML coverage report for every Java module that has tests, containing line and branch counters. A module without tests SHALL NOT fail the build merely because it produces no coverage data.

#### Scenario: Build produces per-module reports

- **WHEN** the standard build command runs on a clean checkout
- **THEN** each module with tests has an XML report with non-zero covered lines and branch counters, and the build succeeds

#### Scenario: Desktop module reports are produced

- **WHEN** the desktop module has test sources and the build runs
- **THEN** its XML report has non-zero covered lines and branch counters and is produced alongside the other five modules' reports

#### Scenario: Module without tests is tolerated

- **WHEN** a Java module has no test sources and therefore no execution data
- **THEN** report generation for that module is skipped, no error is raised, and the other modules' reports remain available

### Requirement: A ratchet-style gate blocks coverage regressions

A coverage gate SHALL fail with an English diagnostic when a module's line coverage or the aggregate line coverage falls below a versioned minimum. The minimum MUST stay at or below the most recently measured baseline and MUST NOT be presented as evidence of improved coverage. Raising the minimum MUST wait for explicit human approval and MUST be applied consistently across the build configuration, the ops script and the documentation, with a fresh measurement recorded.

#### Scenario: Current baseline passes the gate

- **WHEN** the gate runs against the current test suite whose aggregate line coverage was measured at 5.01% after the regression tests were added
- **THEN** the gate passes, reports the measured value, and does not claim coverage improvement

#### Scenario: Injected regression fails the gate

- **WHEN** the versioned minimum is temporarily raised above the measured value and the gate is rerun
- **THEN** the gate exits non-zero with an English diagnostic naming the failing module or aggregate counter, and restoring the minimum returns the gate to green

#### Scenario: Approved raise stays below the measured baseline

- **WHEN** a conservative minimum below the freshly measured baseline is raised after explicit human approval
- **THEN** the build configuration, ops script constant and documentation carry the same value, the coverage command is rerun with a recorded measurement, and the threshold change is not presented as quality evidence without that measurement

### Requirement: Coverage metrics are reproducible through the ops entry point

The unified dev/ops script SHALL offer a coverage command that triggers report generation, aggregates the per-module XML reports, prints an English summary of line and branch coverage, and fails when the gate condition is violated. The normal verification chain SHALL include this command.

#### Scenario: Coverage command reports observable numbers

- **WHEN** the coverage command is invoked
- **THEN** it prints per-module and aggregate covered/total line counts, the resulting percentages, and the gate result in English, and exits zero when the gate passes

#### Scenario: Verification chain includes coverage

- **WHEN** the verification command runs
- **THEN** the coverage command is executed as one of its steps and a coverage failure stops the chain

### Requirement: Frozen repository constraints stay unchanged

The change MUST NOT add a `tools/checks/check_*.py` script, MUST NOT change the unified check entry point's auto-discovery, MUST NOT change CI run steps, and MUST NOT change the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. Coverage reports are build outputs and SHALL NOT be committed.

#### Scenario: Gate inventory and frozen markers unchanged

- **WHEN** the repository check suite, the native image configuration gate and `git diff --stat` are inspected
- **THEN** the summary still reports `16 checks`, the native image gate still reports its frozen markers and 8 dimensions, and no file under `tools/checks/` or `.github/workflows/` carries a diff

#### Scenario: Reports stay out of version control

- **WHEN** a build produces coverage reports and `git status --short` is inspected
- **THEN** no generated report file appears as a tracked or untracked repository change

### Requirement: Coverage command reports a handwritten-source view

The unified dev/ops script SHALL offer a diagnostic view of coverage that excludes generated sources, printing English per-module and aggregate covered/total line and branch counts for handwritten sources alongside the existing full-denominator numbers. ANTLR, JFlex/Bison and protoc outputs MUST be excluded by their sourcefile entries in the XML reports, and the versioned ratchet gate MUST keep using the full denominator.

#### Scenario: Generated sources are excluded from the diagnostic view

- **WHEN** the coverage command runs with the handwritten-source view enabled
- **THEN** it prints English per-module and aggregate line/branch counts that exclude ANTLR, JFlex/Bison and protoc generated sourcefiles, and the numbers are reproducible from the same XML reports

#### Scenario: Versioned gate is unaffected

- **WHEN** the handwritten-source view is produced
- **THEN** the existing full-denominator summary, the aggregate minimum check and the verification chain result are unchanged and no threshold constant is rewritten

### Requirement: Desktop coverage is included in the coverage command

The coverage command SHALL include the desktop module in the per-module and aggregate summaries and in the handwritten-source diagnostic view, using the same report layout as the other modules.

#### Scenario: Desktop appears in both denominator views

- **WHEN** the coverage command runs with and without the handwritten-source diagnostic view
- **THEN** both print an English desktop line/branch covered/total pair, and the aggregate counts are recomputed over all six modules

#### Scenario: Denominator growth is not reported as a quality change

- **WHEN** the aggregate percentage changes because the desktop denominator was added
- **THEN** the command reports the measured covered/total counts, the versioned minimum is not rewritten, and the change is not presented as evidence of coverage growth
