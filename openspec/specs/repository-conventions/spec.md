# repository-conventions Specification

## Purpose

Defines the repository-wide conventions for source encoding, comment and runtime output languages, cross-platform check scripts, commit messages, and OpenSpec artifacts, and requires that these conventions be enforced by automated checks rather than by review alone.

## Requirements

### Requirement: UTF-8 encoding baseline

Every tracked text file SHALL be UTF-8 without BOM, use LF line endings, end with a newline, and contain no trailing whitespace. Binary files and generated build output MUST be excluded from this baseline.

#### Scenario: Clean repository

- **WHEN** the encoding check runs over the tracked file set on a clean checkout
- **THEN** it passes and reports the number of files inspected

#### Scenario: BOM or CRLF introduced

- **WHEN** a tracked text file is committed with a UTF-8 BOM, CRLF line endings, a missing final newline, or trailing whitespace
- **THEN** the check fails with a diagnostic naming the file and the violation

### Requirement: Comment and runtime output languages

All natural-language comments in hand-written Java and Python sources SHALL be in Simplified Chinese; runtime diagnostics, logs, notes, status lines and summaries SHALL be in English. Generated third-party sources, license or copyright headers, Javadoc tags and symbol lines are exempt. Chinese documentation under `docs/` MUST NOT be subject to the runtime output rule.

#### Scenario: Running the check suite

- **WHEN** a maintainer runs the repository check entry point
- **THEN** every diagnostic, note, status line, and summary is in English

#### Scenario: Chinese diagnostic introduced

- **WHEN** a check script is changed to print a Chinese diagnostic at runtime
- **THEN** the script convention check fails with a diagnostic naming the file and line

#### Scenario: English comment in any hand-written source

- **WHEN** any hand-written Java or Python source file contains a natural-language English comment
- **THEN** the comment language check fails with an English diagnostic naming the file and line

#### Scenario: Exempt comment

- **WHEN** a generated source, a copyright or license header within the first 30 lines, a Javadoc tag line, or a pure symbol line contains English text
- **THEN** the comment language check does not report it

### Requirement: Cross-platform check scripts

Repository check scripts SHALL depend only on the Python standard library and be runnable on both Windows and Linux without shell-specific wrappers. Platform-specific script extensions MUST NOT be added to the repository for check logic.

#### Scenario: Windows and Linux execution

- **WHEN** the same check entry point runs on a Windows runner and on a Linux runner
- **THEN** both runs produce the same pass or fail result for the same checkout

#### Scenario: Shell command introduced

- **WHEN** a check script is changed to invoke an external command as a string through a shell, or calls `python` by name instead of the running interpreter
- **THEN** the script convention check fails

### Requirement: Commit message convention

Commit messages SHALL contain a Chinese description. The check MUST evaluate only commits newer than a supplied base commit and SHALL skip when no base is available.

#### Scenario: Chinese commit message

- **WHEN** the commit message check runs with a base commit whose later commits all have Chinese descriptions
- **THEN** the check passes

#### Scenario: Non-Chinese commit message

- **WHEN** a commit after the base commit has no Chinese characters in its description
- **THEN** the check fails naming the offending commit

#### Scenario: No base available

- **WHEN** the check runs locally without a base commit
- **THEN** it reports a skip and does not fail the suite

### Requirement: OpenSpec artifact validation

OpenSpec change artifacts SHALL pass strict validation both locally and in CI before the change is considered ready to apply or archive.

#### Scenario: Valid change artifacts

- **WHEN** strict validation runs on the current change with complete artifacts
- **THEN** validation passes with no errors

#### Scenario: Incomplete artifact

- **WHEN** a required artifact is removed or a scenario is malformed
- **THEN** strict validation fails and blocks the check suite
