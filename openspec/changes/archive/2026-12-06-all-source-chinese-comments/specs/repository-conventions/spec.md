# Spec Delta

## MODIFIED Requirements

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
