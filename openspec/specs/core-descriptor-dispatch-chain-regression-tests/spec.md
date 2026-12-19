# core-descriptor-dispatch-chain-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent core dispatch chains — MDX static replacement tables and array descriptors, rawcode and ability-target visitors, command-card and melee-UI activation receivers, and the residual upgrade-effect dispatch chain — with fixed in-memory inputs, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: MDX descriptors and static tables remain assertable

New test sources SHALL drive MDX array descriptors, node descriptors, batch and material value objects, generic-object variants, replaceable-id tables, shader constants and small enums with fixed strings, null references and in-memory lists, and SHALL assert created array sizes, node identity, HD flags, field values, declared mappings and enum values. Tests MUST NOT require a graphics context, an `MdxModel` or licensed assets, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Descriptors and static tables return fixed values

- **WHEN** fixed sizes, shader names, replacement ids and enum names are supplied to the descriptor, batch, material and static-table classes
- **THEN** created array lengths, node identity, HD flags, declared id-to-string mappings, shader prefixes and enum values are asserted against fixed expected values, and missing ids are asserted as null

### Requirement: Rawcode and ability-target dispatch remains assertable

New test sources SHALL drive both rawcode visitors through every public `accept` overload, and SHALL drive the ability-target interface constants, named anon visitors, instance visitors and the JASS handle visitor with fixed null targets and fixed handle ids. Tests SHALL assert null returns for trivial overloads, the declared contract that non-trivial overloads require a non-null ability object, point-target coordinates and handle/scope round-trips, without a running simulation.

#### Scenario: Every accept overload has an observable result

- **WHEN** a null target is supplied to every public `accept` overload of both rawcode visitors and to the targeting visitor constants
- **THEN** trivial overloads are asserted to return null, overloads that read an alias are asserted to reject null with a `NullPointerException`, and the point-target still-alive and widget visitors are asserted to return their declared constants

### Requirement: Activation receivers and requirement text remain assertable

New test sources SHALL drive the command-card preview callback and the melee-UI activation receiver with a real `FrameTemplateEnvironment`, fixed in-memory strings and named recorders, and SHALL assert requirement-text accumulation, hero-level formatting, disabled/omit/mana/cooldown flags, player indices, error keys and sound-lookup keys. Tests MUST NOT start an audio device, a window or a `CSimulation` game state.

#### Scenario: Receiver flags and recorded keys are observable

- **WHEN** fixed requirement strings, levels, error keys, cooldown values and named `CommandErrorListener` / `UiSoundLookup` recorders are supplied
- **THEN** requirement text, formatted hero-level text, reset behavior, boolean flags, cooldown getters and the recorded player indices and error/sound keys are asserted against fixed expected values

### Requirement: Residual upgrade-effect dispatch remains assertable

New test sources SHALL drive `CUpgradeData` with in-memory `DataTable` and `Element` fixtures carrying fixed `effectN` / `baseN` / `modN` / `codeN` fields, and SHALL assert the resulting `CUpgradeType` effect class names, class and race parsing, level names and cache reuse. Tests SHALL only add equivalence classes not already asserted by existing upgrade-data tests, and MUST NOT require licensed assets or real SLK files.

#### Scenario: Remaining effect ids produce typed effects

- **WHEN** fixed four-character effect ids, short ids and unknown ids are supplied through in-memory upgrade objects
- **THEN** the produced effect class names, level data and accessors are asserted against fixed expected values, and short or unknown ids are asserted to produce no effects

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts and the core module's counts are reported separately, stating that the denominator stays at six modules

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values, the core minimum stays at 8.8, and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
