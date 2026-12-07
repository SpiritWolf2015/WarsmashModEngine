# repository-checks Specification

## Purpose

Establishes automated static checks for repository content and their execution on pull requests, so configuration, protocol, link, and copyright defects are caught before merge.

## Requirements

### Requirement: Local repository check suite

The local check entry point SHALL cover ini configuration, protocol definitions, documentation links, source copyright headers, encoding baseline, check script conventions, comment language over all hand-written sources, Java source format, Git boundary, Subagent workflow, commit messages, OpenSpec artifact validation, Java hot-swap shape, and Java source size. Each check MUST report PASS, FAIL, or SKIP with English diagnostics, and the suite MUST exit non-zero on any failure.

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

#### Scenario: Comment language full scan
- **WHEN** the comment language check runs on a checkout with any hand-written Java file containing an English comment
- **THEN** it reports every offending file and line without using an allowlist

#### Scenario: Comment language self-test
- **WHEN** the check entry point runs the comment language check
- **THEN** its self-test covers English comments, Chinese comments, license header exemption, generated source exclusion, Javadoc tag lines, symbol lines, and string literals

#### Scenario: Comment language on both platforms
- **WHEN** the check suite runs on a Linux runner and a Windows runner
- **THEN** the comment language check produces the same result on both

#### Scenario: Java format defect in changed file
- **WHEN** a Java file changed relative to the base gains space indentation, trailing whitespace, or a wildcard import
- **THEN** the format check fails with an English diagnostic naming the file and line

#### Scenario: Java format baseline unchanged
- **WHEN** no handwritten Java file changed relative to the base branch
- **THEN** the format check reports SKIP and the suite does not fail

#### Scenario: Git boundary configuration defect
- **WHEN** a deny entry, the interceptor wiring, or the authoritative boundary text is removed or weakened
- **THEN** the boundary check fails with an English diagnostic naming the missing item and the suite exits non-zero

#### Scenario: Git boundary baseline clean
- **WHEN** the permission matrix, interceptor, and blocked command patterns are intact
- **THEN** the boundary check passes and reports the number of inspected items

#### Scenario: Subagent workflow configuration defect
- **WHEN** a role definition, a review dimension, or the authoritative workflow text is removed or weakened
- **THEN** the workflow configuration check fails with an English diagnostic naming the missing item and the suite exits non-zero
#### Scenario: Subagent workflow baseline clean
- **WHEN** the role definitions, workflows, review dimensions, and permission configuration are intact
- **THEN** the workflow configuration check passes and reports the number of inspected items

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

#### Scenario: Git boundary gate on CI
- **WHEN** the conventions job runs on a pull request or a push to main
- **THEN** an explicit boundary-check step runs on Linux and the Windows verification job discovers the same check through the shared entry point

#### Scenario: Subagent workflow gate on CI
- **WHEN** the conventions job runs on a pull request or a push to main
- **THEN** an explicit workflow configuration check step runs on Linux and the Windows verification job discovers the same check through the shared entry point

### Requirement: Check documentation

The contributor documentation SHALL describe how to run the checks locally and which items CI enforces.

#### Scenario: Following the docs
- **WHEN** a contributor consults the development documentation for checks
- **THEN** the documented command runs as written and lists the enforced checks
