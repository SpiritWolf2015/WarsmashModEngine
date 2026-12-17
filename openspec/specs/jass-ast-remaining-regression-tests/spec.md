# jass-ast-remaining-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining handwritten JASS interpreter AST logic — arithmetic sign overloads, expression and statement rewriting, struct method tables, scope resolution and statement-to-instruction appending — with in-memory AST assembly and named recorders, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, a running simulation or weakening frozen gates.

## Requirements

### Requirement: Arithmetic sign overloads and boundary equivalence classes are asserted

New test sources SHALL drive each arithmetic sign constant with fixed in-memory JASS value combinations and SHALL assert the resulting value type, numeric or boolean result, predicted type, short-circuit value and English failure reason of unsupported operand combinations. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Typed overloads produce observable values

- **WHEN** fixed integer, real, string, boolean, handle, code and struct value pairs are supplied to the arithmetic, comparison and boolean sign overloads
- **THEN** each call returns an assertable JassValue of the expected concrete type with the expected value, and `predictType` and `getShortCircuitValue` return the expected type or singleton

#### Scenario: Unsupported operand combinations fail with English reasons

- **WHEN** a fixed combination of boolean, string, handle, code or struct operands is supplied to a sign that does not support it
- **THEN** the call throws an exception whose English message names the unsupported operand kind, and null-handle and struct equality boundaries remain assertable without weakening the assertions

### Requirement: Expression rewriting and struct method tables preserve observable structure

New test sources SHALL drive the expression and statement rewrite visitor and struct method-table assembly with fixed in-memory AST nodes and SHALL assert identity preservation, replaced node fields, member inheritance, method-table indices and visitor dispatch outcomes against fixed expected values.

#### Scenario: Rewrite visitor preserves identity or rebuilds nodes

- **WHEN** a fixed expression or statement tree with and without a new-expression node is visited by the rewrite visitor
- **THEN** unchanged trees return the same instance, changed trees return a new instance whose children, identifiers, argument lists and new struct type are asserted field by field

#### Scenario: Struct method tables and scope resolution are observable

- **WHEN** fixed method definition blocks, struct member types and scope hierarchies are assembled in memory
- **THEN** method-table indices, inherited members, default allocate/create/destroy/onDestroy/deallocate methods, scope lookup results, callback counts and English failure reasons are asserted against fixed expected values

### Requirement: Statement-to-instruction appending is asserted with in-memory assembly

New test sources SHALL drive the instruction-appending statement visitor with fixed statement nodes and SHALL assert the appended instruction sequence, loop and branch targets, local and global slots and failure reasons without starting a JASS program, graphics context or simulation.

#### Scenario: Statement dispatch appends an assertable instruction sequence

- **WHEN** fixed if, loop, return, set, call, array assignment, local definition, exitwhen and throw statements are appended in memory
- **THEN** the resulting instruction list has assertable instruction types, order and jump or slot targets, and minimal or malformed statement inputs produce assertable English failure reasons

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts and the jassparser module's counts are reported separately, stating that the denominator stays at six modules

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values, the jassparser minimum stays at 35%, and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
