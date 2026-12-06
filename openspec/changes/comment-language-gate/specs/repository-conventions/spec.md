# Spec Delta

## MODIFIED Requirements

### Requirement: Comment and runtime output languages

Source comments and docstrings in repository tooling and in newly added or modified source files (including `.proto` and hand-written Java) SHALL be written in Simplified Chinese; runtime output, diagnostics, logs, notes, status lines and summaries SHALL be written in English. Chinese documentation under `docs/` MUST NOT be subject to the runtime output rule. Pre-existing English comments in transcribed third-party sources are exempt from retroactive changes.

#### Scenario: Running the check suite
- **WHEN** a maintainer runs the repository check entry point
- **THEN** every diagnostic, note, status line, and summary is in English

#### Scenario: Chinese diagnostic introduced
- **WHEN** a check script is changed to print a Chinese diagnostic at runtime
- **THEN** the script convention check fails with a diagnostic naming the file and line

#### Scenario: English comment in new source
- **WHEN** a newly added `.proto` or managed Java source file contains an English-only comment
- **THEN** the comment language check fails with an English diagnostic naming the file and line

#### Scenario: New source without a Chinese comment
- **WHEN** a newly added managed Java source file contains no Simplified Chinese comment at all
- **THEN** the comment language check fails naming the file
