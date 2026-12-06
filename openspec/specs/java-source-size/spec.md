# java-source-size Specification

## Purpose

Bounds Java class and method size with effective-line limits so oversized classes and methods are detected automatically, and requires those limits to be enforced as a full-scan hard gate.

## Requirements

### Requirement: Effective-line limits

A single Java class SHALL NOT exceed 2000 effective lines and a single method SHALL NOT exceed 200 effective lines. Only comments and blank lines SHALL be excluded from the count; string, character, and text-block content SHALL count as code, and import and package lines SHALL count toward the class total. Exactly 2000 or 200 effective lines is compliant; 2001 or 201 SHALL fail.

#### Scenario: Boundary values

- **WHEN** a class has 2000 effective lines and a method has 200 effective lines
- **THEN** the size check passes

#### Scenario: Limit exceeded

- **WHEN** a class reaches 2001 effective lines or a method reaches 201 effective lines
- **THEN** the check fails with a diagnostic naming the file, line, and effective-line count

#### Scenario: Comments excluded

- **WHEN** a file contains many comment lines and blank lines but few code lines
- **THEN** only the code lines count toward the limits

### Requirement: Effective-line counting scope

Class lines SHALL be the effective lines of the whole file. Method lines SHALL run from the signature line through the matching closing brace, inclusive. Method detection SHALL cover constructors and package-private methods, and SHALL NOT treat control statements or field initializers as methods.

#### Scenario: Counting a long method

- **WHEN** a method body spans many code lines between its signature and its closing brace
- **THEN** every effective line in that range counts toward the 200-line limit

#### Scenario: Field initializer present

- **WHEN** a file contains field initializers and control statements
- **THEN** they are not reported as method-size violations

### Requirement: Generated Java sources excluded

Java source files produced by code generators or vendored from third-party generators SHALL NOT be inspected by the size check. Build output directories such as `build/generated-src`, ANTLR, Bison, JFlex, and protobuf generated sources, and files carrying a generator header SHALL be excluded. Handwritten sources that merely mention auto-generated code in a comment SHALL remain in scope.

#### Scenario: Generated sources present

- **WHEN** generated or build-output Java files exist in the repository
- **THEN** the size check excludes them and reports only handwritten sources

#### Scenario: Handwritten file with generated-looking comment

- **WHEN** a handwritten Java file contains an auto-generated TODO comment
- **THEN** it remains in scope and its effective lines are counted

### Requirement: Full-scan size gate

The repository check suite SHALL evaluate the effective-line limits for every Java source file on every run and SHALL fail when any file exceeds them. The check SHALL NOT exempt existing violations through an allowlist or incremental baseline, and SHALL report the number of files inspected.

#### Scenario: Oversized file introduced

- **WHEN** any Java source file in the repository exceeds a class or method limit
- **THEN** the check fails and the suite exits non-zero

#### Scenario: Zero violations

- **WHEN** the size check runs over the whole Java source tree with no oversized class or method
- **THEN** it passes and reports the number of files inspected
