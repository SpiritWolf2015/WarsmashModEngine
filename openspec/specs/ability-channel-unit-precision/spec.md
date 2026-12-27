# ability-channel-unit-precision Specification

## Purpose

Defines the precision contract for the 65 approximate wirings in the channel, area and unit-active group, with a file set disjoint from the other derived groups and the milestone's single verification chain.

## Requirements

### Requirement: The group uses the 414-code ledger without redefining it

The change SHALL take exactly the 65 asset codes of its fourteen `abilityBehaviors` files as its input code set, SHALL exclude the two non-asset ids `Bmil` and `ushd` found in `humanUnitActives.json` and `undeadUnitActives.json` from that set, and SHALL report the before/after counts of all three milestone states so that they always sum to 414.

#### Scenario: The ledger is recomputed after a batch

- **WHEN** an approximate-wiring batch lands and the milestone ledger is recomputed
- **THEN** the three counts still sum to 414, no code appears in two states, and the record states the 36 item skeletons as a subset of the skeleton total
- **AND** the record states that it uses the 414-code universe from milestone design D1

### Requirement: Precision wiring reads confirmed semantic rows

A landed code MUST have its behaviour justified by a named `useSpecific` row of 1.27a `AbilityMetaData.csv`, and MUST read its values through existing abilitybuilder data callbacks rather than literals. Target type SHALL come from the ability's own data and hit eligibility SHALL use the existing common judgement rather than per-code hardcoded checks.

#### Scenario: A precision configuration is inspected

- **WHEN** an upgraded entry in one of the group's files is parsed
- **THEN** its values come from existing ability data callbacks and the batch record names the semantic row and wiring shape for each landed code
- **AND** no id is registered in more than one `abilityBehaviors` file and no unseeded RNG, wall-clock time or thread scheduling is introduced

### Requirement: The group owns a disjoint file set

The change SHALL confine its edits to the fourteen configuration files and four matching configuration contract tests listed in its design. It MUST NOT edit the files of the P1, P2, P3 or P5 groups, and it MUST remain independently validatable with `openspec validate --strict` and independently archivable.

#### Scenario: Two derived groups are compared

- **WHEN** the file sets of this group and another approximate-wiring group are compared
- **THEN** their configuration and test file sets have an empty intersection and shared lines remain untouched

### Requirement: The milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and local commit through the Debian 13 VM full sync, red/green pair, full build chain and native smoke. Results MUST be reported as measurements with local commit hashes explicitly marked unpushed.

#### Scenario: The group is applied

- **WHEN** its implementation is complete
- **THEN** its acceptance record states the gate counts, the openspec result, the red/green outcome, the coverage result, the native smoke assertion and the FX binding id count
- **AND** the milestone derived-change list entry for P4 is marked complete with a local commit hash

### Requirement: Frozen boundaries stay frozen

The change SHALL NOT add a `tools/checks/check_*.py` script, change the 16-check count, the 8 review dimensions, CI steps, AOT metadata, the dependency version line, the hot-swap Java 25 syntax subset or the 2000 and 200 effective-line limits, enable `abilities_main`, or copy source code from the MIT-licensed reference project.

#### Scenario: The change is reviewed before archival

- **WHEN** `python tools/check_all.py` and `openspec validate --strict` run
- **THEN** the check count remains 16 and no new check script or competing ledger exists
