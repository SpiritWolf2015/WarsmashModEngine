# speed-stat-buff-wiring Specification

## Purpose

Defines the contract for splitting a four-id shared channel entry and wiring speed
fields with already registered non-stacking stat buff shapes, under the archived
414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: The shared channel entry is split before per-code wiring

The change SHALL split `['ANsu','Aams','Apsh','Auhf']` into `['ANsu','Aams']`,
`['Apsh']` and `['Auhf']` in the same file, MUST NOT register any id in more than one
`abilityBehaviors` file, and MUST keep `['ANsu','Aams']`'s existing actions unchanged.
All three entries MUST remain `NORMAL_NOTARGET` with non-empty `onEndCasting`.

#### Scenario: The channel file is parsed

- **WHEN** `channelAbilities.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** `Apsh` and `Auhf` appear in their own entries and no id is declared twice
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Speed fields reuse registered stat buff shapes

The change SHALL express `Hbn1`, `Hbn2` and `Uhf1` exclusively with already
registered `AbilityBuilderGsonBuilder` stat buff and float callback shapes.
Every value MUST be read through an ability data callback rather than a literal,
and buffs MUST be attached and removed with the buff lifecycle.

#### Scenario: The Apsh and Auhf entries are parsed

- **WHEN** the `Apsh` and `Auhf` entries are parsed
- **THEN** their speed values are read through `getAbilityDataAsFloat` with the named fields
- **AND** each created stat buff has a matching removal action

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `Uhf2` and the remaining shared-entry gaps are reviewed
- **THEN** they are recorded as boundaries without invented values

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`channelAbilities.json` semantic-row gap list before and after the batch, counting
`dataField` / `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` /
`targetRangeField` as used columns. The batch MUST NOT change code ownership or the
three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the three speed gap lines are closed and the record states the unchanged three counts
- **AND** `Uhf2` and the remaining shared-entry gaps are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to
`core/assets/abilityBehaviors/channelAbilities.json`,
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
