# orb-spells-chance-threshold Specification

## Purpose

Defines the contract for splitting the shared `AIpb` / `AIsb` / `Afak` entry and
wiring the `Iob2` hit chance with already registered seeded-random abilitybuilder
shapes, under the archived 414-code ledger and its verification chain.

## Requirements

### Requirement: The shared entry is split before per-code wiring

The change SHALL split `['AIpb','AIsb','Afak']` into `['AIpb','Afak']` and
`['AIsb']` in the same file, MUST NOT register any id in more than one
`abilityBehaviors` file, and MUST keep `['AIpb','Afak']`'s existing actions
unchanged. Both entries MUST remain `PASSIVE` with non-empty `onAddAbility`.

#### Scenario: The attack modifier file is parsed

- **WHEN** `unitAttackModifiers.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** `AIsb` appears in its own entry and no id is declared twice
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: The hit chance reuses registered seeded-random shapes

The change SHALL express `Iob2` exclusively with `if`, `f<`, `randomBoundedFloat`,
`rawFloat`, `getAbilityDataAsFloat`, `addBonusDamageDealt`,
`createAttackPreDamageListener` and `addAttackPreDamageListener` shapes already
registered in `AbilityBuilderGsonBuilder`. Every value MUST be read through an
ability data callback rather than a literal, and randomness MUST come from the
seeded simulation random generator.

#### Scenario: The AIsb entry is parsed

- **WHEN** the `AIsb` entry is parsed
- **THEN** `addBonusDamageDealt(DataA)` is gated on `randomBoundedFloat(100) < DataB`
- **AND** `Iob3` / `Iob4` are recorded as target-classification boundaries

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`unitAttackModifiers.json` semantic-row gap list before and after the batch, counting
`dataField` / `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` /
`targetRangeField` as used columns. The batch MUST NOT change code ownership or the
three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `AIsb` `Iob2` gap line is closed and the record states the unchanged three counts
- **AND** `Iob3` / `Iob4` / `Iob5` are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to
`core/assets/abilityBehaviors/unitAttackModifiers.json`,
`UnitAttackModifierConfigurationTest.java`, the two documentation files listed in
design D2 and its own change artifacts. It MUST NOT edit shared lines, gates, CI,
AOT metadata, dependency versions or the file sets of any archived change.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new `tools/checks/check_*.py` exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and
local commit through the Debian 13 VM full sync, red/green pair, full build chain and
map-load smoke. Results MUST be reported as measurements with local commit hashes
explicitly marked unpushed, and the change MUST NOT claim frame-by-frame parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
