# poison-stacking-key-shape Specification

## Purpose

Defines the contract for one minimal string callback shape that derives a
non-stacking stat buff key from the `Poi4` / `Spo4` stacking-flags column,
under the archived 414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: The stacking key shape is minimal and registered

The change SHALL add exactly one `ABStringCallback` top-level type in its own
`.java` file, MUST register it as the `getStackingKeyFromAbilityData` subtype in
`AbilityBuilderGsonBuilder.registerStringCallbacks`, and MUST keep the
hot-swap compatible Java 25 syntax subset with no lambda, method reference,
switch or nested type.

#### Scenario: The callback is parsed

- **WHEN** a `getStackingKeyFromAbilityData` object is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** it resolves to the new callback type with `dataField`, `flag` and `nonStackingKey` fields
- **AND** the change adds no other production Java top-level type

### Requirement: The callback reads stacking flags without new state

The callback SHALL read the integer from `LEVELDATA` / `CURRENTLEVEL` at the
`dataField` index, MUST treat `-` as zero, and MUST return the existing
`ALLOW_STACKING_KEY` when the bit for `flag` is set or the `nonStackingKey`
callback otherwise. It MUST NOT use a random source, wall-clock time, threads
or any new field on existing simulation classes.

#### Scenario: A bit is set

- **WHEN** `DataD` contains 3 and `flag` is `MOVEMENT`
- **THEN** the callback returns `ALLOW_STACKING_KEY`

#### Scenario: A bit is absent

- **WHEN** `DataD` contains 1 and `flag` is `MOVEMENT`
- **THEN** the callback returns the configured `nonStackingKey`

### Requirement: The four poison entries use the new shape

The change SHALL replace the four `getAllowStackingKey` occurrences in the two
poison entries of `unitAttackModifiers.json` with the new shape carrying
`dataField D` and `MOVEMENT` / `ATTACKRATE` flags, MUST keep the ticking poison
damage, `negativeFloat` value callbacks and paired removal actions unchanged,
and MUST NOT register any id in more than one `abilityBehaviors` file.

#### Scenario: The attack modifier file is parsed

- **WHEN** `unitAttackModifiers.json` is parsed
- **THEN** `Poi4` / `Spo4` are read through the new shape in both entries
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`unitAttackModifiers.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the four stacking-type gap lines are closed and the record states the unchanged three counts
- **AND** `ANpa` and remaining unshaped fields are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the file set listed in design D2.
It MUST NOT edit shared lines, gates, CI, AOT metadata or dependency versions,
and MUST NOT change `CUnit` buff merging or add `tools/checks/check_*.py`.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new check script exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates
and local commit through the Debian 13 VM full sync, red/green pair, full build
chain, coverage gates and map-load smoke. Results MUST be reported as
measurements with local commit hashes explicitly marked unpushed, and the
change MUST NOT claim frame-by-frame parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
