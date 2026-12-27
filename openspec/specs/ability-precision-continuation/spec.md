# ability-precision-continuation Specification

## Purpose

Defines the continuation contract for landing confirmed AbilityMetaData semantic rows onto existing abilitybuilder shapes after the ability completion milestone, with an exclusive file set and the milestone's single verification chain.

## Requirements

### Requirement: The continuation uses the archived 414-code ledger without redefining it

The change SHALL take the 212 field-approximate wirings of the archived milestone's
`112 + 212 + 90 = 414` ledger as its input universe, SHALL exclude the two non-asset
ids `Bmil` and `ushd`, and SHALL recompute the three counts, `behavior_ids=305`,
`todo=0` and the presentation-binding id count after every batch.

#### Scenario: A batch is measured

- **WHEN** a precision batch lands and the ledger is recomputed
- **THEN** the three counts still sum to 414 and no code appears in two states
- **AND** the batch record states that a field-precision upgrade does not change code ownership

### Requirement: Precision wiring reads confirmed semantic rows through existing shapes

A landed code MUST be justified by a named `useSpecific` row of 1.27a
`Units\AbilityMetaData.csv` and MUST read every value through an existing
abilitybuilder data callback. The change SHALL reuse existing action, callback and
template vocabulary only, and SHALL record any semantic row without an existing
action or stat-buff shape as an explicit shape boundary instead of inventing a value.

#### Scenario: An upgraded entry is inspected

- **WHEN** an upgraded entry in one of the change's files is parsed
- **THEN** its values come from existing ability data callbacks rather than literals
- **AND** the batch record names the semantic row and the reused wiring shape for each landed code
- **AND** no id is registered in more than one `abilityBehaviors` file

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the three configuration files and three
configuration contract tests listed in design D2, plus the two documentation files
when behaviour changes. It MUST NOT edit shared lines, gates, CI, AOT metadata,
dependency versions or the file sets of any archived change.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** their configuration and test file sets have an empty intersection and shared lines remain untouched

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and
local commit through the Debian 13 VM full sync, red/green pair, full build chain
and native smoke. Results MUST be reported as measurements with local commit hashes
explicitly marked unpushed, and the change MUST NOT claim frame-by-frame parity.

#### Scenario: A batch is validated

- **WHEN** a batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage and native smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
