# ported-tier-a-abilities Specification

## Purpose

Defines the observable contract for porting four tier-A hero abilities from the W3AndroidEngine fork into this project's hardcoded ability registry, rewritten to satisfy the project's Java gates and adapted to this project's simulation APIs.

## Requirements

### Requirement: Ported tier-A rawcodes resolve to their concrete abilities

`AEer`, `ANdc`, `ANtm` and `AOfs` SHALL each have a `CAbilityTypeDefinition` after `registerCodes()` has run, and `createAbility()` for each SHALL return the matching concrete class (`CAbilityEntanglingRoots`, `CAbilityDarkConversion`, `CAbilityTransmute`, `CAbilityFarSight`) rather than `CAbilityGenericDoNothing`.

#### Scenario: Four rawcodes are looked up with in-memory editor data

- **WHEN** an in-memory `FixedObjectData` supplies a `GameObject` for each rawcode with `code`, `levels` and the fields needed by `populate()`, and `CAbilityData` is constructed
- **THEN** `createAbility()` returns the matching class for every rawcode and `getBaseOrderId()` equals `entanglingroots`, `darkconversion`, `transmute` and `farsight` respectively

#### Scenario: A missing registration stays observable

- **WHEN** one of the four registration entries is removed and the same lookups run
- **THEN** the corresponding assertions fail, so the regression tests do not pass vacuously

### Requirement: Ported classes satisfy the frozen Java gates

Each ported class SHALL be a single top-level type in its own file, SHALL use a named `AbilityConstructor` for registration, and MUST NOT use lambda expressions, method references, switch syntax, nested types or anonymous classes. API differences SHALL be absorbed inside the ported classes; `CSimulation` and `CUnit` MUST NOT be modified.

#### Scenario: Named constructors are independently assertable

- **WHEN** each new constructor's `create(handleId, alias)` is called directly
- **THEN** it returns the matching class, and the repository's hot-swap shape and size gates report zero issues

#### Scenario: Approximate-port boundaries are recorded

- **WHEN** the ported classes are inspected
- **THEN** missing summon events, food counting, detection levels and pause compensation are documented as boundaries, without claiming full War3 parity

### Requirement: Frozen gates and deterministic behavior stay unchanged

The 16-check count, 8 review dimensions, incremental format ratchet and effective-line limits MUST stay unchanged; the 20 Hz step, seeded randomness and render-thread ownership MUST stay unchanged. No asset SLK or temporary extraction program SHALL be written into the repository.

#### Scenario: Repository and test commands report success

- **WHEN** `core:test`, the check suite, strict OpenSpec validation and the full build run on the Debian 13 VM
- **THEN** the JUnit report lists the new assertions with zero failures, all checks report zero issues and `git status` shows no asset or temporary files
