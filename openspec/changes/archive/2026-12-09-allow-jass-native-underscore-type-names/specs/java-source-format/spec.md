# Spec Delta

## ADDED Requirements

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
