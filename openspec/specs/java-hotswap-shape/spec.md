# java-hotswap-shape Specification

## Purpose

Keeps Java source structurally compatible with JVM hot-update by requiring one top-level type per file and banning compiler-generated synthetic shapes, enforced as a full-scan hard gate over the whole source tree.

## Requirements

### Requirement: One top-level type per source file

Every Java source file SHALL declare exactly one top-level type. A top-level type SHALL NOT contain any other declared type, including nested classes, nested interfaces, nested enums, nested annotations, local classes, and anonymous inner classes. Additional types SHALL live in their own source files.

#### Scenario: Compliant source file

- **WHEN** the shape check scans a Java file declaring exactly one top-level type and no nested types
- **THEN** the file passes the check

#### Scenario: Nested or anonymous type introduced

- **WHEN** a Java file declares a nested type or instantiates an anonymous inner class
- **THEN** the check fails with a diagnostic naming the file, line, and rule

### Requirement: No lambda or method reference

Java source SHALL NOT contain lambda expressions or method references. Callbacks, comparators, and similar constructs SHALL be expressed as named top-level types or explicit loops and named method calls.

#### Scenario: Lambda introduced

- **WHEN** a Java file gains a lambda expression
- **THEN** the check fails with a diagnostic naming the file and line

#### Scenario: Method reference introduced

- **WHEN** a Java file gains a method reference or constructor reference
- **THEN** the check fails with a diagnostic naming the file and line

### Requirement: No switch syntax

Java source SHALL NOT use any `switch` statement or `switch` expression, regardless of the switched type, colon or arrow label syntax, or the presence of a default branch. Equivalent behavior SHALL be expressed with if-else chains, equality comparisons, or named strategy types.

#### Scenario: Switch introduced

- **WHEN** a Java file gains a switch statement or switch expression
- **THEN** the check fails with a diagnostic naming the file and line

#### Scenario: If-else equivalent

- **WHEN** the same branching behavior is written with if-else chains instead of switch
- **THEN** the file passes the check

### Requirement: Full-scan hot-swap shape gate

The repository check suite SHALL scan every handwritten Java source file on every run and SHALL fail when any shape violation exists. Generated and build-output Java sources, such as ANTLR, Bison, JFlex, and protobuf output under `build/generated-src`, SHALL be excluded. The check SHALL NOT exempt existing violations through an allowlist or incremental baseline, and SHALL report the number of files inspected.

#### Scenario: Generated sources excluded

- **WHEN** generated or build-output Java files exist in the repository
- **THEN** the shape check excludes them and reports only handwritten sources

#### Scenario: Violation anywhere in the tree

- **WHEN** any Java source file in the repository contains a shape violation
- **THEN** the check fails and the suite exits non-zero

#### Scenario: Zero violations

- **WHEN** the shape check runs over the whole Java source tree with no violations
- **THEN** it passes and reports the number of files inspected

### Requirement: Hot-swap compatible syntax subset

Java source MAY use Java 25 syntax only when the construct is erased at compile time or affects only method bodies and the constant pool. Constructs that declare new types, generate synthetic members, or change the class schema SHALL remain forbidden. H1/H2/H3 and the 2000/200 effective-line limits SHALL continue to apply without exception.

#### Scenario: Method-body-only syntax accepted
- **WHEN** a handwritten Java file uses local variable type inference, text blocks, instanceof pattern matching, or statements before an explicit constructor invocation
- **THEN** the hot-swap shape gate reports no shape violation for that construct

#### Scenario: Schema-changing syntax rejected
- **WHEN** a handwritten Java file declares a record or a sealed type, or uses a compact source file with an instance main method
- **THEN** the hot-swap shape gate fails with an English diagnostic naming the forbidden construct

#### Scenario: Existing red lines unchanged
- **WHEN** a handwritten Java file gains a lambda, method reference, nested type, or any switch syntax
- **THEN** the corresponding H1, H2 or H3 check still fails and names the file

### Requirement: Structural syntax gate coverage

The full-scan hot-swap shape check SHALL additionally detect structural syntax that generates types or synthetic members, including record declarations, sealed types and permits clauses, module import declarations, and compact source files. It SHALL include embedded self-test cases proving each forbidden construct is reported and each allowed construct is not, and SHALL report the number of files inspected.

#### Scenario: Record as the only top-level type
- **WHEN** a Java file declares a record as its sole top-level type
- **THEN** the check fails with an English diagnostic naming the record declaration

#### Scenario: Self-test covers both outcomes
- **WHEN** the check entry point runs the hot-swap shape check
- **THEN** its self-test proves every forbidden construct is reported and every allowed construct is not
