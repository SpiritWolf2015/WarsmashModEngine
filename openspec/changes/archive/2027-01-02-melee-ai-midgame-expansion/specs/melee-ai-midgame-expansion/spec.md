# melee-ai-midgame-expansion Specification

## Purpose

Defines town hall tier upgrades, expansion site selection, hero skill spending,
second hero / tier-two production, and valid attack orders for the three-tier
melee AI.

## ADDED Requirements

### Requirement: Attack orders carry the attack ability handle

The change SHALL resolve `CAbilityAttack.getHandleId()` for every combat unit
before issuing `OrderIds.attack`, and SHALL target enemy or neutral hostile
units without reissuing an identical order while the unit is already attacking
that target.

#### Scenario: A hero and footmen are idle after the main mine is exhausted

- **WHEN** the army pass runs
- **THEN** each combat unit receives a valid attack order through the command port
- **AND** the order is not rejected as an unknown ability

### Requirement: Town halls upgrade and expansions are founded

The change SHALL upgrade tier-one halls to tier two and tier two to tier three
when resources and supply allow, and SHALL place a new town hall near a distant
unowned gold mine with valid build pathing.

#### Scenario: Gold and lumber accumulate after the opening

- **WHEN** the mid-game pass runs
- **THEN** the main hall upgrades in order
- **AND** a town hall is placed beside an expansion mine within the expansion limit

### Requirement: Heroes gain skills and tier-two production continues

The change SHALL spend hero skill points via `CAbilityHero.selectHeroSkill`,
SHALL train a second hero and tier-two soldiers once the hall is upgraded, and
SHALL maintain at least three wood cutters with global tree fallback.

#### Scenario: A hero levels up and nearby trees are depleted

- **WHEN** skill points are available or wood is short
- **THEN** skills are learned deterministically
- **AND** workers are reassigned to the nearest available tree without a hard radius cutoff

### Requirement: Human construction cannot stall at full health

The change SHALL allow `CAbilityHumanRepair` and `CBehaviorHumanRepair` to
complete paused construction whose life has reached maximum but whose
construction progress is still below its build time.

#### Scenario: A human barracks is orphaned at full health and 99.999% progress

- **WHEN** a free worker is sent to repair it
- **THEN** the repair order is accepted
- **AND** construction finishes
