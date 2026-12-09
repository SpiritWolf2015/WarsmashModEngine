# Spec Delta

## ADDED Requirements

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
