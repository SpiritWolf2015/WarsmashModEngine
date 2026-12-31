# hardened-skin-damage-shape Specification

## Purpose

Defines the contract for one minimal damage-quantity internal action and wiring
the `Ssk2` / `Ssk3` fields with already registered abilitybuilder shapes, under the
archived 414-code ledger and its verification chain.

## ADDED Requirements

### Requirement: The damage-quantity action is minimal and registered

The change SHALL add exactly one `ABAction` top-level type in its own `.java` file,
MUST register it as the `reduceDamageTaken` subtype in `AbilityBuilderGsonBuilder`,
and MUST keep the hot-swap compatible Java 25 syntax subset and the H1/H2/H3/H4
and 2000/200 effective-line gates unchanged.

#### Scenario: The action factory is created

- **WHEN** `AbilityBuilderGsonBuilder.create()` parses a `reduceDamageTaken` action
- **THEN** the parsed object carries `amount` and `minimum` float callbacks
- **AND** no new top-level type, lambda, method reference or switch syntax exists

### Requirement: Minimum and ignored damage reuse registered shapes

The change SHALL express `Ssk2` and `Ssk3` exclusively with already registered
`if`, `f<`, `randomBoundedFloat`, `rawFloat`, `getAbilityDataAsFloat`,
`createDamageTakenModificationListener`, `addDamageTakenModificationListener`,
`removeDamageTakenModificationListener` and the new action shape.
Every field value MUST be read through an ability data callback, and the action
MUST NOT invent asset numbers or break the existing base-damage multiplier chain.

#### Scenario: The Assk entry is parsed

- **WHEN** the `Assk` entry is parsed
- **THEN** the hit action reads `DataC` as the ignored amount and `DataB` as the minimum
- **AND** `Ssk4` / `Ssk5` remain recorded as boundaries

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities` counts, the presentation-binding id count and the
`precisionAlignedBatch4.json` semantic-row gap list before and after the batch.
The batch MUST NOT change code ownership or the three counts.

#### Scenario: A batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `Ssk2` / `Ssk3` gap lines are closed and the record states the unchanged three counts
- **AND** `Ssk4` / `Ssk5` and remaining unshaped fields are recorded as boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the new action type,
`AbilityBuilderGsonBuilder.java`, `precisionAlignedBatch4.json`,
`PrecisionAlignedBatch4ConfigurationTest.java`, the new contract test, the two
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
