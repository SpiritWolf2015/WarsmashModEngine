# dispatch-registry-entry Specification

## Purpose

Defines the contract for a reproducible test of the single dispatch entry,
per-code semantic registry and common primitives, as the first derived child
change of the openwar3 dispatch-layer module.

## ADDED Requirements

### Requirement: Every ability behavior file is parseable

The change SHALL add one contract test that parses every
`assets/abilityBehaviors/*.json` through `AbilityBuilderGsonBuilder.create()`,
MUST assert the accumulated entry count and unique id count, and MUST fail on
any id declared in more than one file.

#### Scenario: The registry is parsed

- **WHEN** the contract test runs over all ability behavior files
- **THEN** all entries parse and the id set has no duplicates
- **AND** the 414-code three-way ledger and `behavior_ids=305` stay unchanged

### Requirement: Common primitives are registered

The contract SHALL assert that representative actions, float callbacks and
conditions resolve through the registered type adapters, covering numeric,
effect, query and state primitive groups of the abilitybuilder vocabulary.

#### Scenario: Representative shapes are parsed

- **WHEN** representative shape JSON is parsed into its base type
- **THEN** each resolves to a concrete registered primitive
- **AND** no new production Java type is added

### Requirement: The dispatch entry uses the base code

The contract SHALL assert that `CAbilityData.getAbilityType` reads the
`code` SLK tag and looks up `codeToAbilityTypeDefinition`,
without changing the three registration paths.

#### Scenario: The dispatch source is reviewed

- **WHEN** the static text contract is evaluated
- **THEN** the base-code lookup is present
- **AND** the test changes no production source

### Requirement: The archived milestone verification chain is used verbatim

The change SHALL pass the chain fixed in the parent module, from local gates
and local commit through VM sync, red/green pair, full build chain and
map-load smoke. Results MUST be reported as measurements with local commit
hashes explicitly marked unpushed.

#### Scenario: A batch is validated

- **WHEN** the batch is submitted to the verification chain
- **THEN** the record reports the 16 gates, openspec validation, targeted test,
  red/green pair, coverage and map-load smoke as measured outputs
- **AND** remaining boundaries are recorded without fabricated pass conclusions
