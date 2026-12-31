# cloud-fog-chance-threshold Specification

## Purpose

Defines the contract for splitting the shared `ANrc` / `Aclf` entry and wiring the
`Nsi2` miss chance with already registered seeded-random abilitybuilder shapes,
under the archived 414-code ledger and its verification chain.

## Requirements

### Requirement: The shared entry is split before per-code wiring

The change SHALL split `['ANrc','Aclf']` into two entries in the same file, MUST NOT
register any id in more than one `abilityBehaviors` file, and MUST keep `ANrc`'s
existing actions unchanged. The `Aclf` entry MUST keep the same ability type and
channel actions as the original shared entry.

#### Scenario: The channel file is parsed

- **WHEN** `channelAbilities.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** `ANrc` and `Aclf` appear in separate entries with no duplicate id
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: The miss chance reuses registered seeded-random shapes

The change SHALL express `Nsi2` exclusively with `createTimedBuff` action slots,
`createAttackPreDamageListener`, `if`, `f<`, `randomBoundedFloat`, `rawFloat`,
`getAbilityDataAsFloat`, `preDamageListenerSetMiss`, `addAttackPreDamageListener` and
`removeAttackPreDamageListener` shapes already registered in
`AbilityBuilderGsonBuilder`. Every value MUST be read through an ability data
callback rather than a literal, and randomness MUST come from the seeded simulation
random generator.

#### Scenario: The Aclf entry is parsed

- **WHEN** the `Aclf` entry is parsed
- **THEN** `preDamageListenerSetMiss` is gated on `randomBoundedFloat(100) < DataB`
- **AND** the listener is added on buff add and removed on buff remove

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`channelAbilities.json` semantic-row gap list before and after the batch, counting
`dataField` / `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` /
`targetRangeField` as used columns. The batch MUST NOT change code ownership or the
three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `Aclf` `Nsi2` gap line is closed and the record states the unchanged three counts
- **AND** `Nsi1` / `Nsi3` / `Nsi4` and `Nrc1` / `Nrc2` are recorded as shape boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to `core/assets/abilityBehaviors/channelAbilities.json`,
`ChannelAbilitiesConfigurationTest.java`, the two documentation files listed in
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
