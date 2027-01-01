# breath-of-frost-wave-and-repair-boundaries Specification

## Purpose

Defines the contract for wiring `Ucs3` / `Ucs4` / `Nbf5` with already
registered location, iteration and ticking buff shapes, and for recording the
`Ucs2` and `liq4` shape gaps precisely, under the archived 414-code ledger and
its verification chain.

## ADDED Requirements

### Requirement: Wave distance and final area reuse registered shapes

The change SHALL express `Ucs3` with `createLocationFromOffset` whose `dist`
is `getAbilityDataAsFloat C` and whose `angle` is `getAngleBetweenLocations`,
and SHALL express `Ucs4` as the `range` of a second
`iterateUnitsInRangeOfLocationMatchingCondition` via `getAbilityDataAsFloat D`.
The existing first iteration MUST keep `getAbilityArea` as its range, and no
id MAY be registered in more than one `abilityBehaviors` file.

#### Scenario: The area wave file is parsed

- **WHEN** `areaWaveAbilities.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `['ACbf']` entry has two range iterations with the declared callbacks
- **AND** the three counts of the archived ledger and `behavior_ids=305` are unchanged

### Requirement: Per-second damage reuses the ticking buff shape

The change SHALL express `Nbf5` with `createTimedTickingBuff`,
`periodicExecute` and `damageTarget(getAbilityDataAsFloat E)` inside the
iteration actions of both range iterations, and MUST keep every value read
through an ability data callback.

#### Scenario: Both iterations are parsed

- **WHEN** the `['ACbf']` entry is parsed
- **THEN** both iterations attach the same ticking poison-style buff structure
- **AND** the periodic damage reads `DataE` rather than a literal

### Requirement: Unshaped rows are recorded with their required seams

The record SHALL state that `Ucs2(B,最大伤害)` needs a spell-level cumulative
damage cap shape because the existing `getTotalDamageDealt` reads the
pre-damage listener result, and that `liq4(D,修理允许)` needs a repair-target
state readable by `CAbilityRepair.innerCheckCanTarget` plus a matching
abilitybuilder state action. The record MUST NOT claim either row is wired.

#### Scenario: Boundaries are reviewed

- **WHEN** `Ucs2` and `liq4` are reviewed against existing shapes
- **THEN** the gap list still contains both and the record names the missing seams
- **AND** `disableWorkerAbilities` and `addTargetAllowed` are documented as transformation and level-data shapes

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`areaWaveAbilities.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the three `ACbf` gap lines are closed and the record states the unchanged three counts
- **AND** `Ucs2` and `liq4` are recorded as seam gaps

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the file set listed in design D2.
It MUST NOT edit shared lines, gates, CI, AOT metadata, dependency versions
or production Java, and MUST NOT add `tools/checks/check_*.py`.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new check script exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates
and local commit through the Debian 13 VM full sync, red/green pair, full build
chain and map-load smoke. Results MUST be reported as measurements with local
commit hashes explicitly marked unpushed, and the change MUST NOT claim
frame-by-frame parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
