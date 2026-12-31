# damage-reduction-chance-threshold Specification Delta

## MODIFIED Requirements

### Requirement: The damage-reduction chance reuses registered seeded-random shapes

The change SHALL express `Ssk1` exclusively with already registered
`AbilityBuilderGsonBuilder` seeded-random and damage-modification shapes.
The chance value MUST be read through an ability data callback rather than a literal,
and randomness MUST come from the seeded simulation random generator.
The gated hit action MUST read `Ssk3` as the ignored damage amount and `Ssk2`
as the minimum damage instead of setting the damage multiplier to zero.

#### Scenario: The Assk entry is parsed

- **WHEN** the `Assk` entry is parsed
- **THEN** the hit action is gated on `randomBoundedFloat(100) < DataA`
- **AND** the action reduces damage by `DataC` with a floor of `DataB`
- **AND** the listener is attached and removed with the buff lifecycle

#### Scenario: Semantic rows without shapes are recorded

- **WHEN** `Ssk4` / `Ssk5` are reviewed
- **THEN** they are recorded as target-classification boundaries
