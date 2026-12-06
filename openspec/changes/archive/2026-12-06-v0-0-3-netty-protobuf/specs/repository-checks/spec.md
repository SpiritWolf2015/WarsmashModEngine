# Spec Delta

## MODIFIED Requirements

### Requirement: Protobuf definition check

The check suite SHALL validate the repository's actual `.proto` definitions and their references, and the Protobuf forward/backward compatibility test SHALL run as part of validation; an explicit skip is reported only when no `.proto` files exist.

#### Scenario: No proto files
- **WHEN** the suite runs on a checkout which contains no `.proto` files
- **THEN** the check reports a skip and the suite still passes

#### Scenario: Inconsistent definition
- **WHEN** a `.proto` file is added whose references do not match its definitions
- **THEN** the check fails with a diagnostic naming the file

#### Scenario: Actual proto set
- **WHEN** the suite runs on the migrated repository containing lobby and game `.proto` files
- **THEN** the check reports the number of files and definitions instead of skipping, and the suite passes

#### Scenario: Compatibility regression
- **WHEN** a `.proto` change reuses a removed field number or repurposes an existing field number
- **THEN** the compatibility test fails and the check suite exits non-zero

### Requirement: Pull request validation

A CI workflow SHALL run the check suite and the full build on every pull request and on pushes to the main branch, and SHALL fail the check when either step fails. The check suite MUST run in a dedicated conventions job that does not require the JDK or Gradle, with read-only permissions, a full checkout history, and pinned tool versions. The Protobuf compatibility test MUST run in the build job.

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

#### Scenario: Protobuf compatibility on CI
- **WHEN** a pull request changes a `.proto` file
- **THEN** the build job runs the compatibility test and fails on a wire-incompatible change
