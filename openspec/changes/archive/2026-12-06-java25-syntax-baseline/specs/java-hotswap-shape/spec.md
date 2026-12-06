# Spec Delta

## ADDED Requirements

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
