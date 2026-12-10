# java-source-format Specification

## Purpose

Defines the Java source formatting conventions for handwritten files and the incremental, cross-platform gate that enforces them, so mechanical layout disputes are settled by a check rather than by review.

## Requirements

### Requirement: TAB indentation baseline

Handwritten Java sources SHALL use TAB characters for indentation and SHALL NOT use spaces for indentation, including continuation lines. Whitespace inside string, character, comment, and Javadoc content SHALL NOT be treated as indentation.

#### Scenario: TAB indented file
- **WHEN** a changed Java file indents its code and continuation lines with TAB characters
- **THEN** the format check reports no indentation violation for that file

#### Scenario: Space indentation introduced
- **WHEN** a changed Java file gains a line indented with spaces instead of TAB characters
- **THEN** the format check fails with an English diagnostic naming the file and line

#### Scenario: Whitespace inside literals
- **WHEN** a Java string, character literal, or comment contains leading spaces
- **THEN** the format check does not report an indentation violation for that content

### Requirement: Enumerated formatting rules

Changed handwritten Java sources SHALL satisfy the enumerable formatting rules: no trailing whitespace, exactly one final newline, no more than two consecutive blank lines, no line longer than 120 characters except for package or import lines, URLs, and lines with an unbreakable long string literal, no wildcard or unused imports, imports grouped and ordered, K&R braces with braces on every control body, and Javadoc or comments adjacent to the element they describe.

#### Scenario: Clean changed file
- **WHEN** a changed Java file satisfies every enumerated formatting rule
- **THEN** the format check passes for that file and reports the number of files inspected

#### Scenario: Injected formatting defect
- **WHEN** a changed Java file gains trailing whitespace, a wildcard import, or a control statement without braces
- **THEN** the format check fails with an English diagnostic naming the file and line

#### Scenario: Documented exemption
- **WHEN** a changed Java file contains a long log template, SQL string, or URL exceeding 120 characters
- **THEN** the format check does not report a line-length violation for that line

### Requirement: Incremental format gate

The format check SHALL evaluate only handwritten Java files changed relative to a supplied base revision, defaulting to `origin/main`. Existing violations in unchanged files SHALL NOT be reported, and the check SHALL report SKIP without failing the suite when no base revision is available or no Java file changed.

#### Scenario: Only changed files inspected
- **WHEN** the check runs with a base revision and only a few Java files changed
- **THEN** it inspects exactly those changed handwritten Java files and reports that count

#### Scenario: Baseline unavailable
- **WHEN** the check runs locally with no resolvable base revision
- **THEN** it reports SKIP and the suite does not fail

#### Scenario: Defect in changed file
- **WHEN** a Java file changed relative to the base violates a formatting rule
- **THEN** the check fails and the suite exits non-zero

### Requirement: Generated sources excluded from format gate

Java sources produced by code generators or vendored from third-party generators SHALL NOT be inspected by the format check. The check SHALL reuse the exclusion rules of the other Java source gates, including build output directories and files carrying a generator header.

#### Scenario: Generated sources present
- **WHEN** generated or build-output Java files exist in the repository
- **THEN** the format check excludes them and reports only handwritten sources

#### Scenario: Handwritten file with generated-looking comment
- **WHEN** a changed handwritten Java file contains an auto-generated TODO comment
- **THEN** it remains in scope for the formatting rules

### Requirement: Format gate self-test and cross-platform parity

The format check SHALL include an embedded self-test covering each enumerated rule with both passing and failing samples, SHALL print English diagnostics and notes, and SHALL produce the same result on Windows and Linux for the same checkout.

#### Scenario: Self-test runs
- **WHEN** the check entry point runs the format check
- **THEN** its self-test passes before any file is inspected

#### Scenario: Both platforms
- **WHEN** the check suite runs on a Linux runner and a Windows runner
- **THEN** the format check produces the same result on both

#### Scenario: Script conventions unchanged
- **WHEN** the check script conventions gate inspects the new check script
- **THEN** it passes with Chinese docstrings and comments and no Chinese runtime strings

### Requirement: Mechanical split type names exempt from PascalCase

The format check SHALL accept existing mechanical-split Java type names of the form `JassNative<digits>_<PascalCase>` as valid type names. Any other type name containing an underscore or starting with a lowercase letter SHALL still fail the naming rule, and the exemption SHALL NOT relax any other formatting rule or the incremental base revision.

#### Scenario: Existing mechanical split name passes
- **WHEN** a changed Java file declares `class JassNative642_TriggerRegisterUnitEvent`
- **THEN** the format check reports no type-name naming violation for that declaration

#### Scenario: Other underscore names still fail
- **WHEN** a changed Java file declares `class Bad_Class` or `class sample`
- **THEN** the format check fails with an English diagnostic naming the file, line and `FMT_NAMING`

#### Scenario: Self-test covers the exemption
- **WHEN** the format check's embedded self-test runs
- **THEN** it proves the mechanical split name passes and a non-exempt underscore name fails, with all other self-test cases unchanged

#### Scenario: Other rules and base unchanged
- **WHEN** the format check runs with `--base origin/main` on an exempt-named file that still has unused imports
- **THEN** it still reports the unused-import diagnostics and still inspects only changed handwritten Java files

### Requirement: Constructor call type names exempt from method naming

The format check SHALL NOT report a method-name naming violation for a constructor call of the form `new <Type>(`, where `<Type>` is a PascalCase type name. All other method declarations with an underscore or a leading uppercase letter SHALL still fail the naming rule, and the exemption SHALL NOT relax any other formatting rule, the incremental base revision or the mechanical split type name exemption.

#### Scenario: Constructor call passes
- **WHEN** a changed Java file contains `new War3ID(skill)` inside a method body
- **THEN** the format check reports no `FMT_NAMING` violation for the constructor call expression

#### Scenario: Other non-camelCase method names still fail
- **WHEN** a changed Java file declares `public int Get_Value()` or `class Bad_Class`
- **THEN** the format check fails with an English diagnostic naming the file, line and `FMT_NAMING`

#### Scenario: Self-test covers the exemption
- **WHEN** the format check's embedded self-test runs
- **THEN** it proves the constructor call expression passes and a non-exempt method or type name fails, with all other self-test cases unchanged

#### Scenario: Other rules and base unchanged
- **WHEN** the format check runs with `--base origin/main` on a changed file that has unused imports or an out-of-order import group
- **THEN** it still reports those diagnostics and still inspects only changed handwritten Java files
