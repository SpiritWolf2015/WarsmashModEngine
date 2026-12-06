# repository-checks Specification

## Purpose

Establishes automated static checks for repository content and their execution on pull requests, so configuration, protocol, link, and copyright defects are caught before merge.

## Requirements

### Requirement: Local repository check suite

The repository SHALL provide a locally runnable check entry point covering ini configuration, protocol definitions, documentation links, source copyright headers, encoding baseline, check script conventions, commit messages, OpenSpec artifact validation, Java hot-swap shape, and Java source size. Each check MUST report PASS, FAIL, or SKIP with English diagnostics, and the suite MUST exit non-zero on any failure.

#### Scenario: Clean repository
- **WHEN** a maintainer runs the check entry point on a clean checkout
- **THEN** every check passes and a summary is printed

#### Scenario: Injected defect
- **WHEN** a broken documentation link, malformed ini entry, or missing copyright header is introduced
- **THEN** the corresponding check fails and the suite exits non-zero

#### Scenario: New convention defect
- **WHEN** a tracked text file gains a BOM or a check script prints a Chinese diagnostic
- **THEN** the corresponding convention check fails and names the file

#### Scenario: Conditional check skipped
- **WHEN** a check has no applicable input, such as no `.proto` files or no commit base
- **THEN** it reports SKIP and the suite does not fail

#### Scenario: Custom root
- **WHEN** the entry point runs with an explicit repository root argument
- **THEN** it evaluates that root and produces the same result as running from the default root

#### Scenario: Java source defect
- **WHEN** a Java file gains a lambda, nested type, switch, or exceeds the effective-line limits
- **THEN** the corresponding Java check fails and names the file

#### Scenario: Full-scan coverage
- **WHEN** the entry point runs on a checkout whose Java sources are unchanged relative to the base branch
- **THEN** the Java shape and size checks still evaluate every Java file

### Requirement: Protobuf definition check

The check suite SHALL validate `.proto` definitions and their references when such files exist, and report an explicit skip when none exist.

#### Scenario: No proto files
- **WHEN** the suite runs on the current repository which contains no `.proto` files
- **THEN** the check reports a skip and the suite still passes

#### Scenario: Inconsistent definition
- **WHEN** a `.proto` file is added whose references do not match its definitions
- **THEN** the check fails with a diagnostic naming the file

### Requirement: Pull request validation

A CI workflow SHALL run the check suite and the full build on every pull request and on pushes to the main branch, and SHALL fail the check when either step fails. The check suite MUST run in a dedicated conventions job that does not require the JDK or Gradle, with read-only permissions, a full checkout history, and pinned tool versions.

#### Scenario: Pull request opened
- **WHEN** a pull request is opened or updated
- **THEN** the workflow triggers automatically and runs with the required JDK

#### Scenario: Non-compliant change
- **WHEN** a pull request introduces a defect detected by the check suite or breaks the build
- **THEN** the workflow reports failure and the change cannot pass validation

#### Scenario: Conventions job fails fast
- **WHEN** a pull request violates an encoding, script, commit message, or OpenSpec artifact convention
- **THEN** the conventions job fails and reports that result independently of the build job

#### Scenario: Cross-platform verification
- **WHEN** a pull request is validated on both a Linux runner and a Windows runner
- **THEN** the check suite produces the same result on both platforms

#### Scenario: Push to main
- **WHEN** a commit is pushed to the main branch
- **THEN** the workflow triggers and runs the same conventions and build jobs

### Requirement: Check documentation

The contributor documentation SHALL describe how to run the checks locally and which items CI enforces.

#### Scenario: Following the docs
- **WHEN** a contributor consults the development documentation for checks
- **THEN** the documented command runs as written and lists the enforced checks
