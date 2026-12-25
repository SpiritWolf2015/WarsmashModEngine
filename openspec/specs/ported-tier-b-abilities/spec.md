# ported-tier-b-abilities Specification

## Purpose

Defines the staged contract for porting thirteen tier-B hero abilities from the W3AndroidEngine fork, including the core simulation API prerequisites and shared infrastructure that must be supplied before the abilities are wired.

## Requirements

### Requirement: Core API prerequisites are identified before ability porting

The change SHALL record the missing `CTimer`, `CBuffTimed`, `CSimulation`, `CUnit`, `CAbilitySpellBase`, `AbstractCAbilityTypeDefinition` and `CTimedCircleFogModifier` APIs, together with the shared infrastructure classes, before any of the thirteen abilities is wired. Core API additions MUST NOT introduce unseeded RNG, wall-clock time, thread scheduling or a change to the 20 Hz fixed step.

#### Scenario: Prerequisites are staged and verified

- **WHEN** a prerequisite batch lands
- **THEN** `:core:compileJava`, the check suite and the full build run on the Debian 13 VM with zero issues before the dependent ability batch starts

#### Scenario: Approximate-port boundaries are recorded

- **WHEN** a ported ability omits pause compensation, summon events, detection levels or save-game serialization
- **THEN** the omission is documented as a boundary without claiming full War3 parity

### Requirement: Ported tier-B rawcodes resolve to their concrete abilities

Each of `AEtq`, `AHdr`, `ANab`, `ANdh`, `ANef`, `ANeg`, `ANfd`, `ANfl`, `ANhs`, `ANst`, `AOvd`, `AOmi` and `AUls` SHALL have a `CAbilityTypeDefinition` once its batch lands, and `createAbility()` SHALL return the matching concrete class rather than `CAbilityGenericDoNothing`.

#### Scenario: A batch of rawcodes is looked up with in-memory editor data

- **WHEN** an in-memory `FixedObjectData` supplies the rawcodes of a landed batch and `CAbilityData` is constructed
- **THEN** `createAbility()` returns the matching class for every rawcode in that batch and reports its distinct base order id

#### Scenario: A missing registration stays observable

- **WHEN** one registration entry of a landed batch is removed and the same lookups run
- **THEN** the corresponding assertions fail, so the regression tests do not pass vacuously

### Requirement: Ported classes satisfy the frozen Java gates

Each ported class SHALL be a single top-level type in its own file and SHALL use a named `AbilityConstructor` (or a dedicated `CAbilityTypeDefinition` for `ANeg`). Lambda expressions, method references, switch syntax, nested types and anonymous classes MUST NOT be used. The 16-check count, 8 review dimensions, incremental format ratchet and effective-line limits MUST stay unchanged.

#### Scenario: Repository and test commands report success

- **WHEN** `core:test`, the check suite, strict OpenSpec validation and the full build run after a batch
- **THEN** the JUnit report lists the batch assertions with zero failures and all checks report zero issues
