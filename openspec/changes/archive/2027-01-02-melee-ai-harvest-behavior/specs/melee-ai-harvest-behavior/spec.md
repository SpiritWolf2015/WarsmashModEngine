# melee-ai-harvest-behavior Specification

## Purpose

Defines the worker harvesting and combat-unit attack passes of the
three-tier melee AI through the shared player order gate.

## ADDED Requirements

### Requirement: Workers harvest gold instead of idling

The change SHALL identify workers by `CAbilityHarvest` and mines by
`CAbilityGoldMine`, issue target harvest orders to the nearest mine and
immediate return-resource orders when carrying, and MUST NOT reissue the
same order while the matching harvest behavior is active.

#### Scenario: A worker is idle near a gold mine

- **WHEN** a harvest pass runs
- **THEN** the worker receives a harvest order through the command port
- **AND** an already-harvesting worker is not interrupted

### Requirement: Combat units attack while workers are excluded

The change SHALL exclude workers and buildings from the army attack
pass and exclude gold mines and workers from enemy targeting.

#### Scenario: An army pass runs

- **WHEN** a combat unit has a hostile target
- **THEN** it receives an attack order through the command port

### Requirement: Cast pass must not interrupt worker harvesting

The change SHALL exclude `CAbilityHarvest` workers from the cast pass,
so human militia conversion abilities cannot repeatedly reset peasant
harvest behavior, and SHALL count the target building collision radius
in `CBehaviorHarvest.isWithinRange` so miners can reach the mine.

#### Scenario: A cast pass runs on a human worker with militia

- **WHEN** a worker owns a `CAbilityAbilityBuilderGenericActive` ability
  such as `militia` / `militiaconvert`
- **THEN** the cast pass skips that worker
- **AND** its active harvest / return-resource cycle continues uninterrupted

### Requirement: The D4 chain is applied

The change SHALL record gates, openspec validation and the changed-line
gate before archiving.

#### Scenario: The chain runs

- **WHEN** host and VM checks run
- **THEN** no remote synchronization command is executed
