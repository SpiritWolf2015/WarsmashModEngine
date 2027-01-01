# parasite-killunit-behavior Specification

## Purpose

Defines the contract for one minimal condition shape that gates Parasite death
summoning on the `KILLUNIT` bit of `Poi4`, plus the existing-shape wiring of
`Poi1` / `Poi2` / `Poi3`, under the archived 414-code ledger and its
verification chain.

## ADDED Requirements

### Requirement: The stacking-flag condition is minimal and registered

The change SHALL add exactly one `ABCondition` top-level type in its own
`.java` file, MUST register it as the `isStackingFlagSet` subtype in
`AbilityBuilderGsonBuilder.registerConditions`, and MUST keep the
hot-swap compatible Java 25 syntax subset with no lambda, method reference,
switch or nested type.

#### Scenario: The condition is parsed

- **WHEN** an `isStackingFlagSet` object is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** it resolves to the new condition type with `flags` and `flag` fields
- **AND** the change adds no other production Java top-level type

### Requirement: The condition reads stacking flags without new state

The condition SHALL read the integer through its `ABIntegerCallback` and MUST
return whether the bit for `flag` is set, using the same 1 / 2 / 4 / 8 bit
order as the archived stacking-key shape. It MUST NOT use a random source,
wall-clock time, threads or any new field on existing simulation classes.

#### Scenario: A bit is set

- **WHEN** `DataD` contains 9 and `flag` is `KILLUNIT`
- **THEN** the condition evaluates to true

#### Scenario: A bit is absent

- **WHEN** `DataD` contains 1 and `flag` is `KILLUNIT`
- **THEN** the condition evaluates to false

### Requirement: Parasite wires poison damage and death summoning

The change SHALL express `Poi1` with `periodicExecute` and
`damageTarget(getAbilityDataAsFloat A)`, `Poi2` / `Poi3` with existing
non-stacking stat buff shapes, and SHALL gate the death summon by
`isStackingFlagSet(flags=getAbilityDataAsInteger D, flag KILLUNIT)` inside
an existing death replacement effect. Summoned units MUST use
`getAbilityUnitId`, the buff caster's owner and the dying unit's location,
and MUST NOT register `ANpa` in any other `abilityBehaviors` file.

#### Scenario: The complex summons file is parsed

- **WHEN** `complexSummons.json` is parsed
- **THEN** `Poi1`~`Poi4` are read through the declared shapes in the `ANpa` entry
- **AND** the death replacement effect has a paired removal action

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** non-lethal damage, dispel resistance and per-attacker stacking are reviewed
- **THEN** they are recorded as boundaries without fabricated parity claims

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`complexSummons.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the four `ANpa` gap lines are closed and the record states the unchanged three counts
- **AND** remaining unshaped fields are recorded as boundaries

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
