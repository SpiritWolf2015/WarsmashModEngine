# ability-spell-presentation-binding Specification

## Purpose

Defines the serial presentation-binding contract for the five spell FX mechanisms, tracking binding counts over abilityBehaviors configurations separately from renderer availability and using the milestone's single verification chain.

## Requirements

### Requirement: Presentation progress is a binding count, not renderer availability

The change SHALL measure progress only by the number of `abilityBehaviors` configuration ids carrying FX-related actions and by the specific art or buff-row fields bound, and MUST NOT cite `viewer5`, `CEffectType`, `UberSplat` or `LightningEffectModel` classes as evidence that presentation is wired. The baseline of 45 ids out of 302 and the single `createLightningEffect` id MUST be restated in the acceptance record.

#### Scenario: Presentation progress is measured

- **WHEN** a presentation-binding batch lands
- **THEN** the acceptance record states the before/after number of configuration ids with FX-related actions and lists the art or buff-row fields bound
- **AND** every record also reports the three milestone ledger states so that they still sum to 414

### Requirement: Five presentation mechanisms are bound

The change SHALL bind the five mechanisms described in `openwar3/docs/spell-fx.md` — effect models, buff art, lightning, ubersplats and sound — and SHALL implement the reading and dispatch of buff-row `Targetart` / `Effectart` / `Specialart` and `Buffart` / `Bufftip` / `Buffubertip`, `LightningEffect` and `UberSplatData.slk`. Bindings that cannot be completed MUST be recorded as explicit remaining boundaries.

#### Scenario: An art row is resolved for a landed code

- **WHEN** a configuration or the art data loader resolves a landed ability's presentation
- **THEN** the binding names its mechanism and field, reads the value from asset data rather than a literal, and leaves the 16-check count and 8 review dimensions unchanged
- **AND** no claim of completeness is made for a mechanism whose reading or dispatch is not implemented

### Requirement: The presentation group runs after the behaviour groups

The change SHALL start only after P2, P3 and P4 are complete, and SHALL be the only derived group allowed to edit all `abilityBehaviors` configurations and matching configuration contract tests. It MUST remain independently validatable with `openspec validate --strict` and independently archivable.

#### Scenario: The group is scheduled

- **WHEN** the milestone derived-change list is inspected
- **THEN** P5 is marked as serial after P2/P3/P4 and no behaviour group edits a file outside its own manifest

### Requirement: The milestone verification chain is used verbatim with a rebuilt native binary

The change SHALL pass the chain fixed in milestone design D4, from local gates and local commit through the Debian 13 VM full sync, red/green pair, full build chain and native smoke. If production Java changes, the native binary MUST be rebuilt before the smoke. Results MUST be reported as measurements with local commit hashes explicitly marked unpushed.

#### Scenario: The group is applied

- **WHEN** its implementation is complete
- **THEN** its acceptance record states the gate counts, the openspec result, the red/green outcome, the coverage result, the native smoke assertion and the FX binding id count
- **AND** the milestone derived-change list entry for P5 is marked complete with a local commit hash

### Requirement: Frozen boundaries stay frozen

The change SHALL NOT add a `tools/checks/check_*.py` script, change the 16-check count, the 8 review dimensions, CI steps, AOT metadata, the dependency version line, the hot-swap Java 25 syntax subset or the 2000 and 200 effective-line limits, enable `abilities_main`, or copy source code from the MIT-licensed reference project. Any new Java MUST stay within the hot-swap compatible Java 25 syntax subset with H1/H2/H3/H4 as hard gates.

#### Scenario: The change is reviewed before archival

- **WHEN** `python tools/check_all.py`, `check_java_format.py --base origin/main` and `openspec validate --strict` run
- **THEN** the check count remains 16 and every new or modified Java file passes the format ratchet, hot-swap shape and source-size gates
