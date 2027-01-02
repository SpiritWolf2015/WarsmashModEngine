# abilitybuilder-cast-id-evidence Specification

## Purpose

Defines the evidence-based contract for supplying `castId` on `abilityBehaviors`
active ability ids from the 1.27a assets and the project's authoritative
`OrderIds` field-name set, and for making the six ability constructors tolerate
a missing `castId` without changing the dispatch or lockstep behavior.

## ADDED Requirements

### Requirement: Cast ids come from a verifiable asset anchor

The change SHALL add `castId` only to ids whose `Units\AbilityData.slk`
`comments` tail normalizes to exactly one lowercase-starting `OrderIds.java`
field name (the 421-name subset of the 715-name authoritative set, matching
every pre-existing `castId`), and MUST use that field name verbatim.
It MUST NOT add `castId` to the 98 ids whose order string is not verifiable
under that evidence rule, including the 9 underscore-prefixed candidates.

#### Scenario: The configuration files are parsed

- **WHEN** every `core/assets/abilityBehaviors/*.json` is parsed through
  `AbilityBuilderGsonBuilder.create()`
- **THEN** exactly 69 previously missing ids carry a `castId`
- **AND** each value equals a `public static final int` field name of `OrderIds`
- **AND** no id is registered in more than one file

#### Scenario: Unverifiable ids stay absent

- **WHEN** the remaining `NORMAL_*` ids are reviewed
- **THEN** 98 ids have no `castId` and are recorded as boundaries
- **AND** no order name is inferred from substring matching or a skill name

### Requirement: Constructors tolerate a missing cast id

Each of the six ability constructors SHALL leave `orderId` at its default 0
when `config.getCastId()` is null instead of dereferencing it, using the
existing `if (config.getCastId() != null)` null-check shape;
`CAbilityAbilityBuilderActiveToggle` SHALL guard `config.getUncastId()`
with the same shape. The change MUST NOT modify
`OrderIdUtils`, `CAbilityData.getAbilityType` or the 20 Hz fixed step.

#### Scenario: An ability without cast id is created

- **WHEN** an ability builder active ability with a null `castId` is created
- **THEN** construction completes with `orderId == 0`
- **AND** no `NullPointerException` is raised from `OrderIdUtils.getOrderId`

#### Scenario: Existing cast ids keep their meaning

- **WHEN** any of the 50 pre-existing `castId` values is converted
- **THEN** the resulting order id equals `OrderIdUtils.getOrderId(castId)`
- **AND** the number of registered ability ids is unchanged

### Requirement: The evidence contract is mechanically checked

The change SHALL add a contract test that reflects over `OrderIds` field names,
asserts the 69 added values and the 98 missing ids, and asserts that every
`castId` in every configuration file belongs to the reflected name set.
The batch MUST NOT change the `112 + 212 + 90 = 414` ledger,
`behavior_ids=305`, `todo=0` or the skeleton count.

#### Scenario: A batch is measured

- **WHEN** the contract test and the ledger audit run after the change
- **THEN** the three ledger counts and `behavior_ids` are unchanged
- **AND** the record states the 69 / 98 split and the remaining boundaries

### Requirement: The change owns an exclusive file set

The change SHALL confine its edits to the file set listed in design D2.
It MUST NOT edit shared lines, gates, CI, AOT metadata, dependency versions
or `OrderIdUtils`, and MUST NOT add `tools/checks/check_*.py`.

#### Scenario: The verification chain runs

- **WHEN** the milestone D4 chain runs on the host and in the VM
- **THEN** the 16 gates, openspec validation and the changed-line gate are reported as measured
- **AND** no remote synchronization command is executed
