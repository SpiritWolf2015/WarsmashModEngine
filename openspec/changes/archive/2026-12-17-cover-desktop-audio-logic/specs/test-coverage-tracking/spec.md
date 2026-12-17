# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

### Requirement: Desktop coverage is included in the coverage command

The coverage command SHALL include the desktop module in the per-module and aggregate summaries and in the handwritten-source diagnostic view, using the same report layout as the other modules.

#### Scenario: Desktop appears in both denominator views

- **WHEN** the coverage command runs with and without the handwritten-source diagnostic view
- **THEN** both print an English desktop line/branch covered/total pair, and the aggregate counts are recomputed over all six modules

#### Scenario: Denominator growth is not reported as a quality change

- **WHEN** the aggregate percentage changes because the desktop denominator was added
- **THEN** the command reports the measured covered/total counts, the versioned minimum is not rewritten, and the change is not presented as evidence of coverage growth
