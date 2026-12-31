# unit-classification-condition-shape Specification

## Purpose

Defines the contract for adding two minimal unit-classification conditions and
wiring the `Iob3` / `Iob4` hit chances with already registered seeded-random
abilitybuilder shapes, under the archived 414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: Classification conditions are minimal and registered

The change SHALL add exactly two `ABCondition` top-level types, each in its own
`.java` file, MUST register them as `isUnitHero` and `isUnitSummoned` subtypes in
`AbilityBuilderGsonBuilder`, and MUST keep the hot-swap compatible Java 25 syntax
subset and the H1/H2/H3/H4 and 2000/200 effective-line gates unchanged.

#### Scenario: The condition factory is created

- **WHEN** `AbilityBuilderGsonBuilder.create()` parses a condition of either new type
- **THEN** the parsed object is the matching condition type with an `ABUnitCallback` unit
- **AND** no new top-level type, lambda, method reference or switch syntax exists

### Requirement: The two hit chances reuse registered seeded-random shapes

The change SHALL express `Iob3` and `Iob4` exclusively with already registered
`if`, `and`, `not`, `f<`, `randomBoundedFloat`, `rawFloat`, `rawString`,
`storeValueLocally`, `getStoredFloatByKey`, `getAbilityDataAsFloat`,
`addBonusDamageDealt`, `getAttackedUnit` and the two new condition shapes.
The random value MUST be drawn once from the seeded simulation random generator,
and every field value MUST be read through an ability data callback.

#### Scenario: The AIsb entry is parsed

- **WHEN** the `AIsb` entry is parsed
- **THEN** `addBonusDamageDealt(DataA)` is gated on the stored roll and the target class
- **AND** `Iob5` remains recorded as a boundary

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`unitAttackModifiers.json` semantic-row gap list before and after the batch, counting
`dataField` / `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` /
`targetRangeField` as used columns. The batch MUST NOT change code ownership or the
three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `Iob3` / `Iob4` gap lines are closed and the record states the unchanged three counts
- **AND** `Iob5` and the remaining unshaped fields are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the two new condition types,
`AbilityBuilderGsonBuilder.java`, `unitAttackModifiers.json`,
`UnitAttackModifierConfigurationTest.java`, the new contract test, the two
documentation files listed in design D2 and its own change artifacts.
It MUST NOT edit shared lines, gates, CI, AOT metadata or dependency versions.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new `tools/checks/check_*.py` exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and
local commit through the Debian 13 VM full sync, red/green pair, full rebuild with
coverage and changed-line gates, and map-load smoke. Results MUST be reported as
measurements with local commit hashes explicitly marked unpushed, and the change
MUST NOT claim frame-by-frame parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
