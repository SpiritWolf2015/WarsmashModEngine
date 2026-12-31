# damage-reduction-chance-threshold Specification

## Purpose

Defines the contract for splitting a nine-id shared skeleton entry and wiring the
`Ssk1` damage-reduction chance with already registered seeded-random abilitybuilder
shapes, under the archived 414-code ledger and its verification chain.

## Requirements

### Requirement: The shared skeleton entry is split before per-code wiring

The change SHALL split the nine-id shared `NORMAL_UNITTARGET` entry in
`precisionAlignedBatch4.json` into `['Assk']` and the remaining eight ids in the same
file, MUST NOT register any id in more than one `abilityBehaviors` file, and MUST keep
the remaining eight ids' existing actions unchanged. Both entries MUST remain
`NORMAL_UNITTARGET` with non-empty `onEndCasting`.

#### Scenario: The skeleton file is parsed

- **WHEN** `precisionAlignedBatch4.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** `Assk` appears in its own entry and no id is declared twice
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: The damage-reduction chance reuses registered seeded-random shapes

The change SHALL express `Ssk1` exclusively with already registered
`AbilityBuilderGsonBuilder` seeded-random and damage-modification shapes.
The chance value MUST be read through an ability data callback rather than a literal,
and randomness MUST come from the seeded simulation random generator.
The gated hit action MUST read `Ssk3` as the ignored damage amount and `Ssk2`
as the minimum damage instead of setting the damage multiplier to zero.

#### Scenario: The Assk entry is parsed

- **WHEN** the `Assk` entry is parsed
- **THEN** the hit action is gated on `randomBoundedFloat(100) < DataA`
- **AND** the action reduces damage by `DataC` with a floor of `DataB`
- **AND** the listener is attached and removed with the buff lifecycle

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `Ssk4` / `Ssk5` are reviewed
- **THEN** they are recorded as target-classification boundaries

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`precisionAlignedBatch4.json` semantic-row gap list before and after the batch, counting
`dataField` / `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` /
`targetRangeField` as used columns. The batch MUST NOT change code ownership or the
three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `Assk` `Ssk1` gap line is closed and the record states the unchanged three counts
- **AND** `Ssk2` / `Ssk3` / `Ssk4` / `Ssk5` are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to
`core/assets/abilityBehaviors/precisionAlignedBatch4.json`,
`PrecisionAlignedBatch4ConfigurationTest.java`, the two documentation files listed in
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
