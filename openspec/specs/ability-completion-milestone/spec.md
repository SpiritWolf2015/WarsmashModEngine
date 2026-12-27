# ability-completion-milestone Specification

## Purpose

Defines the milestone contract for completing the remaining ability behaviours and spell presentation against a single 414-code ledger, with disjoint derived changes and one verification chain.

## Requirements

### Requirement: The ledger uses the 414 asset codes as its only universe

The milestone SHALL classify all 414 distinct base `code`s into exactly one of three mutually exclusive states: Java hardcoded behaviour, field-level approximate wiring, or timed-state skeleton. The 36 item-ability skeletons SHALL be recorded as a subset of the 97 skeletons. Each derived change MUST report the before/after counts of all three states.

#### Scenario: The ledger is recomputed for a batch

- **WHEN** a derived change lands and the ledger is recomputed
- **THEN** the three counts still sum to 414, no code appears in two states, and the record states the 36 item skeletons as a subset of the skeleton total
- **AND** the counts come from read-only statistics over `core/assets/abilityBehaviors/*.json` and `CAbilityData.java`

### Requirement: Every implementation change derives from this milestone

Each derived change MUST name `2026-12-27-ability-completion-milestone` in its proposal, MUST declare its own code set and file set in its design, MUST register itself in this milestone's derived-change list, and MUST write its completion result back to that list. A derived change MUST NOT create a competing ledger or redefine the acceptance chain.

#### Scenario: A derived change is proposed

- **WHEN** a new implementation change for the remaining abilities is created
- **THEN** its proposal references this milestone by name and its design declares a code set and a file set that are consistent with the milestone manifest

### Requirement: Derived groups have disjoint file sets

Implementation work SHALL be split into groups whose `abilityBehaviors` file sets and matching configuration contract test file sets do not intersect. The presentation-binding group runs after the behaviour groups. Each group MUST be independently validatable with `openspec validate --strict` and independently archivable.

#### Scenario: Two groups are compared

- **WHEN** the manifest of two behaviour groups is inspected
- **THEN** the intersection of their file sets is empty and each group has its own spec delta and acceptance record
- **AND** shared lines (`CODEBUDDY.md`, root `build.gradle`, `settings.gradle`, `.github/workflows/ci.yml`, `tools/check_all.py`) are untouched

### Requirement: One verification chain applies to every derived change

Each derived change SHALL pass the verification chain fixed in this milestone's design D4, from the local gates and local commit through the Debian 13 VM full sync, red/green pair, full build chain and native smoke. Results MUST be reported as measurements only, with local commit hashes explicitly marked unpushed.

#### Scenario: A derived change is applied

- **WHEN** its implementation is complete
- **THEN** its acceptance record states the gate counts, the openspec result, the red/green outcome, the coverage result and the native smoke assertion
- **AND** pure configuration changes reuse the existing native binary while Java changes rebuild it

### Requirement: Presentation binding is tracked separately from renderer availability

The milestone SHALL treat the five presentation mechanisms (effect models, buff art, lightning, ubersplats, sound) as a tracked binding count over `abilityBehaviors` configurations, distinct from the existing renderer classes. A derived change MUST NOT claim presentation completeness merely because `viewer5`, `CEffectType`, `UberSplat` or `LightningEffectModel` exist.

#### Scenario: Presentation progress is measured

- **WHEN** a derived change reports presentation progress
- **THEN** it states the number of configuration ids with FX-related actions and the specific art or buff-row fields bound, rather than citing renderer classes as evidence

### Requirement: Frozen boundaries stay frozen

No derived change SHALL add a `tools/checks/check_*.py` script, change the 16-check count, the 8 review dimensions, CI steps, AOT metadata, the dependency version line, the hot-swap Java 25 syntax subset or the 2000/200 effective-line limits, enable `abilities_main`, introduce unseeded RNG, wall-clock time or thread scheduling into simulation logic, or copy source code from the MIT-licensed reference project.

#### Scenario: A derived change is reviewed

- **WHEN** the change is validated before archival
- **THEN** `python tools/check_all.py` still reports 16 checks and no new check script exists, and the change's design restates the frozen boundaries
