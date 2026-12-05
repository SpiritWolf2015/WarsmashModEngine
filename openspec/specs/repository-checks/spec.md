# repository-checks Specification

## Purpose

Establishes automated static checks for repository content and their execution on pull requests, so configuration, protocol, link, and copyright defects are caught before merge.

## Requirements

### Requirement: Local repository check suite

The repository SHALL provide a locally runnable check entry point covering ini configuration, protocol definitions, documentation links, and source copyright headers. Each check MUST report its result and the suite MUST exit non-zero on any failure.

#### Scenario: Clean repository
- **WHEN** a maintainer runs the check entry point on a clean checkout
- **THEN** every check passes and a summary is printed

#### Scenario: Injected defect
- **WHEN** a broken documentation link, malformed ini entry, or missing copyright header is introduced
- **THEN** the corresponding check fails and the suite exits non-zero

### Requirement: Protobuf definition check

The check suite SHALL validate `.proto` definitions and their references when such files exist, and report an explicit skip when none exist.

#### Scenario: No proto files
- **WHEN** the suite runs on the current repository which contains no `.proto` files
- **THEN** the check reports a skip and the suite still passes

#### Scenario: Inconsistent definition
- **WHEN** a `.proto` file is added whose references do not match its definitions
- **THEN** the check fails with a diagnostic naming the file

### Requirement: Pull request validation

A CI workflow SHALL run the check suite and the full build on every pull request, and SHALL fail the check when either step fails.

#### Scenario: Pull request opened
- **WHEN** a pull request is opened or updated
- **THEN** the workflow triggers automatically and runs with the required JDK

#### Scenario: Non-compliant change
- **WHEN** a pull request introduces a defect detected by the check suite or breaks the build
- **THEN** the workflow reports failure and the change cannot pass validation

### Requirement: Check documentation

The contributor documentation SHALL describe how to run the checks locally and which items CI enforces.

#### Scenario: Following the docs
- **WHEN** a contributor consults the development documentation for checks
- **THEN** the documented command runs as written and lists the enforced checks
