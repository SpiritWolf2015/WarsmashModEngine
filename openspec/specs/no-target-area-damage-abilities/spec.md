# no-target-area-damage-abilities Specification

## Purpose

Defines the observable contract for wiring no-target area-damage hero skills selected from the 1.27a asset SLKs through a newly written general Java implementation, and records that the `abilities_main` JASS chain is verified but deliberately left disabled.

## Requirements

### Requirement: Area-damage rawcodes resolve to distinct concrete abilities

`AUfn`, `ANbf` and `AEfk` SHALL each have a `CAbilityTypeDefinition` after `registerCodes()` has run, and `createAbility()` for each SHALL return the matching concrete subclass (`CAbilityFrostNova`, `CAbilityBreathOfFire`, `CAbilityFanOfKnives`) rather than `CAbilityGenericDoNothing`.

#### Scenario: Three rawcodes are looked up with in-memory editor data

- **WHEN** an in-memory `FixedObjectData` supplies a `GameObject` for each rawcode with `code`, `levels` and the fields needed by `populate()`, and `CAbilityData` is constructed
- **THEN** `createAbility()` returns the matching subclass for every rawcode and `getBaseOrderId()` equals `frostnova`, `breathoffire` and `fanofknives` respectively

#### Scenario: A missing registration stays observable

- **WHEN** one of the three registration entries is removed and the same lookups run
- **THEN** the corresponding assertions fail, so the regression tests do not pass vacuously

### Requirement: A new general implementation drives the area damage

A new `CAbilityNoTargetAreaDamageBase` SHALL read `DataA` and `Area` from the ability editor data and SHALL damage enemy units in range through a separate `CAreaDamageSpellEnum`. It MUST NOT add slow buffs, attack-speed reduction or cone-shaped targeting, and MUST NOT reuse `CAbilityThunderClap` or its enumerator. Each rawcode SHALL use a named top-level `AbilityConstructor`; lambda expressions and method references MUST NOT be used.

#### Scenario: Named constructors are independently assertable

- **WHEN** each new constructor's `create(handleId, alias)` is called directly
- **THEN** it returns the matching subclass, and no two of the three abilities report the same base order id

#### Scenario: Determinism and thread ownership stay intact

- **WHEN** the new damage path is inspected
- **THEN** it uses `CSimulation` range enumeration and `CUnit.damage`, with no unseeded RNG, wall-clock time, thread scheduling or change to the 20 Hz fixed step

### Requirement: The JASS chain is verified but stays disabled and gates stay frozen

The `abilities_main` chain SHALL be documented as complete except for `abilitiesDefaults.j` not being in `JASS_FILE_LIST`. The change MUST NOT enable that chain, change `JASS_FILE_LIST`, or modify ini `JassFileList`, so `RegisterAbilityStructType` cannot overwrite the Java registrations. The 16-check count, 8 review dimensions, incremental format ratchet and effective-line limits MUST stay unchanged; no asset SLK or temporary extraction program SHALL be written into the repository.

#### Scenario: Repository and test commands report success

- **WHEN** `core:test`, the check suite, strict OpenSpec validation and the full build run on the Debian 13 VM
- **THEN** the JUnit report lists the new assertions with zero failures, all checks report zero issues, `CommonEnvironment.main()` still reports the bounded missing-thread diagnostic for `abilities_main`, and `git status` shows no asset or temporary files
