# core-unit-type-value-object-contracts-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the `CUnitType` value-object field surface, build-ability visitor dispatch and MDLX particle-emitter value accessors in core, with reflection-generated fixed constructor arguments and in-memory targets, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: Unit type value object remains assertable

New test sources SHALL construct `CUnitType` with reflection-generated fixed arguments covering every declared parameter type, and SHALL assert every declared getter against the fixed constructor value, with the documented `getCargoCapacity` constant handled explicitly. Tests MUST NOT require a graphics context, a `CSimulation` state or licensed assets, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Unit type fields round-trip

- **WHEN** fixed strings, ids, numbers, booleans, lists and enum sets are supplied through the constructor
- **THEN** every getter is asserted against its fixed expected value and the getter count is asserted above a fixed lower bound

### Requirement: Build-ability visitor dispatch remains assertable

New test sources SHALL enumerate every public `accept` overload of both build-ability disable visitors, and SHALL assert that trivial overloads return null while overloads that read the supplied ability reject null with a `NullPointerException`. Tests MUST NOT require concrete ability instances, a graphics context or a running simulation.

#### Scenario: Accept overloads have observable results

- **WHEN** a null ability is supplied to every `accept` overload of both visitors
- **THEN** the overload count and the number of declared null-rejection failures are asserted against fixed expected values

### Requirement: MDLX particle-emitter value accessors remain assertable

New test sources SHALL drive `MdlxParticleEmitter` setters and getters with fixed floats and strings, and SHALL assert declared defaults and exact round-trips. Tests MUST NOT require a graphics context, a model viewer or licensed assets.

#### Scenario: Particle-emitter fields round-trip

- **WHEN** fixed emission, gravity, longitude, latitude, path, life-span and speed values are supplied
- **THEN** default values and setter/getter round-trips are asserted against fixed expected values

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
