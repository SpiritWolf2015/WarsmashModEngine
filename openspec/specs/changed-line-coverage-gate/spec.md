# changed-line-coverage-gate Specification

## Purpose

Defines the observable contract for a changed-line coverage gate that keeps newly modified production code tested without forcing a legacy codebase to reach an overall coverage target, while preserving the frozen repository gates.

## Requirements

### Requirement: Changed production lines are measured against coverage data

The coverage command SHALL compute the ratio of covered changed lines to all instrumented changed lines from the diff against the configured base and print English per-file and aggregate counts. Generated sources, test sources and non-instrumented lines MUST be excluded from the denominator, and the numbers MUST be reproducible from the same XML reports.

#### Scenario: Instrumented changed lines form the denominator

- **WHEN** the coverage command runs after a build whose JaCoCo XML reports exist and whose Java sources changed relative to the base
- **THEN** it prints English covered/total changed-line counts and the resulting ratio, counting only lines with a JaCoCo line entry and treating covered instructions as covered

#### Scenario: Generated and test sources are excluded

- **WHEN** the diff contains changes to ANTLR, JFlex/Bison or protoc outputs, to test sources, or to comments and imports
- **THEN** those lines are absent from the denominator and the reported numbers match the handwritten-source diagnostic view

### Requirement: Changed-line gate fails below its versioned minimum

When the ratio falls below the versioned minimum, the command SHALL exit non-zero with an English diagnostic naming the files and uncovered line numbers. Raising the minimum MUST wait for explicit human approval and MUST NOT be presented as evidence of overall coverage adequacy.

#### Scenario: Uncovered changed lines fail the gate

- **WHEN** a production Java change leaves instrumented changed lines uncovered so that the ratio drops below the versioned minimum
- **THEN** the command exits non-zero with an English diagnostic naming the files and uncovered line numbers, and the verification chain stops

#### Scenario: Minimum is raised only after approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constant keeps its value, the gate passing is not reported as coverage being adequate, and the existing aggregate and per-module ratchet gates keep their behavior

### Requirement: Small and empty diffs report SKIP

The gate SHALL report an English SKIP and not fail when the base cannot be resolved, git is unavailable, no instrumented changed lines exist, or the number of instrumented changed lines is below the versioned small-change threshold. Diagnostic switches MUST NOT weaken the versioned gate defaults.

#### Scenario: Empty diff skips

- **WHEN** the working tree has no Java changes relative to the base or the base cannot be resolved
- **THEN** the command reports SKIP with an English reason and the existing coverage gate still runs normally

#### Scenario: Small diff below threshold skips

- **WHEN** the diff has fewer instrumented changed lines than the versioned small-change threshold
- **THEN** the command reports SKIP with the counted lines and does not fail the build

#### Scenario: Diagnostic switches preserve defaults

- **WHEN** a maintainer uses the dry-run, minimum-override or skip-gate diagnostic switches
- **THEN** the default invocation and the verification chain still enforce the versioned minimum and no threshold constant is rewritten

### Requirement: Frozen gates and determinism stay unchanged

The change MUST NOT add a `tools/checks/check_*.py` script, change CI run steps, or change the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. It MUST NOT change the 20 Hz fixed step, seeded randomness or render-thread state ownership.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Determinism and frozen scope remain intact

- **WHEN** `git diff --stat` and the native image configuration gate are inspected
- **THEN** the 20 Hz fixed step, seeded randomness and render-thread state ownership are unchanged, and no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff
