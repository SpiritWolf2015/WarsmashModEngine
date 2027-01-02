# melee-ai-full-development Specification

## Purpose

Defines the race build ladder, worker allocation, site validation, human
construction repair, hero budget reservation and attack threshold of the
three-tier melee AI.

## ADDED Requirements

### Requirement: Four-race build order uses evidenced War3 rawcodes

The change SHALL map each melee race to its worker, hall, barracks, altar,
supply, hero and soldier fourcc from `openwar3/src/ai/ids.ts`, and MUST
compare `War3ID` values by `.equals()` rather than reference identity.

#### Scenario: A human and an orc computer start on Echo Isles

- **WHEN** `CMeleeAIBuildOrder.forRace` is resolved for each player
- **THEN** human gets `hpea`/`htow`/`hbar`/`halt`/`hhou`/`Hpal`/`hfoo`
- **AND** orc gets `opeo`/`ogre`/`obar`/`oalt`/`otrb`/`Obla`/`ogru`

### Requirement: Economy reserves both gold and wood crews

The change SHALL target five gold miners and reserve at least two wood
cutters, SHALL count construction/repair workers as occupied so they are not
reassigned to gold, and SHALL NOT interrupt active harvest, build or repair
behaviors.

#### Scenario: A worker finishes or is pulled off construction

- **WHEN** the worker becomes idle
- **THEN** it is assigned to wood if the minimum wood crew is short
- **AND** otherwise fills an open gold slot before returning to wood

### Requirement: Structures are placed on validated sites and human sites are repaired

The change SHALL select build sites around the own hall via deterministic
spiral search validated by `AbstractCAbilityBuild.isBuildLocationObstructed`,
and SHALL dispatch `OrderIds.repair` for paused human construction only when
the original builder is no longer active on that site.

#### Scenario: A human farm is under construction

- **WHEN** the original peasant is walking or repairing the farm
- **THEN** the repair pass does not override it
- **AND** when the original builder is lost, a free worker is sent to repair

### Requirement: Hero budget precedes soldier spam and armies attack

The change SHALL reserve resources for the altar hero before training
additional soldiers, and SHALL issue attack orders only once at least three
combat units exist.

#### Scenario: An altar finishes while gold is below the hero cost

- **WHEN** the production pass runs
- **THEN** soldier training is deferred until the hero is queued or trained
- **AND** the command gate resets the shared target receiver before checking
  no-target orders
