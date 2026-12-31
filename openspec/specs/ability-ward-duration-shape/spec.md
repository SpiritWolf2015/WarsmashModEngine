# ability-ward-duration-shape Specification

## Purpose

Defines the contract for adding a one-shot `onAddActions` slot to the AURA ability-builder
template and using it to express the `Apl3` ward lifetime with already registered shapes,
under the archived 414-code ledger and its verification chain.

## Requirements

### Requirement: The AURA template exposes a one-shot on-add action slot

The AURA template SHALL accept an optional `onAddActions` list in its template fields,
SHALL receive it through `CAbilityTypeAbilityTemplateBuilder.createAbility()` and
SHALL execute each action exactly once in `onAdd()`, before any aura group tick,
using the template's `localStore`. All other template types and action slots MUST keep
their existing behaviour, and the change MUST NOT add lambda, method reference,
anonymous or nested type or switch syntax.

#### Scenario: An AURA ability is added to a unit

- **WHEN** `CAbilityAbilityBuilderAuraTemplate.onAdd()` runs with a configured `onAddActions` list
- **THEN** each action runs once with the template's `localStore` and the added unit as caster
- **AND** an absent `onAddActions` list leaves `onAdd()` behaviour unchanged

### Requirement: The ward lifetime reads the confirmed Apl3 row through existing shapes

`Aapl` SHALL express `Apl3`（灾祸守卫持续时间，`DataC`）with
`createTimedLifeBuff` whose `duration` is `getAbilityDataAsFloat C`, combined with
`createUnit(getAbilityUnitId)` and `addBuff(getLastCreatedUnit, getLastCreatedBuff)`.
The change MUST NOT invent a literal duration or a new action / callback / condition / template type.

#### Scenario: The Aapl entry is parsed

- **WHEN** `hostileDotAuras.json` is parsed through `AbilityBuilderGsonBuilder.create()`
- **THEN** the `Aapl` entry has an `onAddActions` list containing the three existing shapes
- **AND** `getAbilityDataAsFloat C` appears in the timed-life buff duration

### Requirement: Semantic-row gaps and the archived ledger are measured

The change SHALL recompute the `112 + 212 + 90 = 414` ledger,
`audit-abilities --asset-codes` counts, the presentation-binding id count and the
`hostileDotAuras.json` semantic-row gap list before and after the batch. The batch MUST
NOT change code ownership or the three counts.

#### Scenario: The batch is measured

- **WHEN** the gap list is recomputed after the change
- **THEN** the `hostileDotAuras.json` gap list is empty and the record states the unchanged three counts

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the four abilitybuilder Java files,
`core/assets/abilityBehaviors/hostileDotAuras.json`, its configuration contract test,
the new template contract test and helper, the two documentation files listed in design D2
and its own change artifacts. It MUST NOT edit shared lines, gates, CI, AOT metadata,
dependency versions or the file sets of any archived change.

#### Scenario: Two file sets are compared

- **WHEN** this change's file set and an archived change's file set are compared
- **THEN** the shared lines remain untouched and no new `tools/checks/check_*.py` exists

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in milestone design D4, from local gates and
local commit through the Debian 13 VM full sync, red/green pair, full build chain and
map-load smoke. Because this change touches production Java, the VM MUST rebuild and
coverage / changed-line gates MUST be reported as measured outputs with local commit
hashes explicitly marked unpushed. The change MUST NOT claim frame-by-frame parity.

#### Scenario: The batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted tests,
  red/green pair, coverage, changed-line gate and map-load smoke as measured outputs
- **AND** remaining boundaries and out-of-scope findings are recorded without fabricated pass conclusions
