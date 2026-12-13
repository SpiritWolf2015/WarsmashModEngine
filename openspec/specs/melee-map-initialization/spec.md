# melee-map-initialization Specification

## Purpose

Defines the observable contract for initializing a melee map after loading: starting units, starting resources and destructables, the 3D scene, and the behavior when a JASS initialization thread cannot be spawned.

## Requirements

### Requirement: Melee starting units and resources are present

After a melee map is loaded with 1.27a MPQ assets, every configured player's start location SHALL have its starting town hall, five worker units and a usable gold mine (pre-placed destructable). These objects SHALL be selectable and usable through the game UI, and the simulation SHALL advance them through the seeded 20 Hz fixed step.

#### Scenario: 1.27a melee map load

- **WHEN** `LostTemple.w3x` is loaded with 1.27a assets and a melee configuration
- **THEN** the run log and a screenshot show the town hall, five workers and a gold mine at the start location, no large black area remains in the 3D scene, and the units respond to selection and orders

#### Scenario: Deterministic repeated load

- **WHEN** the same map and the same seed are loaded twice
- **THEN** the starting unit counts, gold mine state and initial resources are identical between runs, with no wall-clock time, unseeded RNG or thread scheduling introduced

#### Scenario: Supported asset versions stay intact

- **WHEN** the same initialization path runs with 1.32.10 DDS/CASC assets
- **THEN** the melee initialization still completes and no BLP-only assumption breaks the DDS path

### Requirement: Missing JASS initialization entry points are observable and non-blocking

If a JASS thread entry point expected by the environment does not exist, the engine SHALL emit a bounded English diagnostic naming the missing function and SHALL continue assembling and running the remaining initialization threads. It SHALL NOT surface an uncaught `IllegalStateException` as `JassException: Exception on Line -1`, and it SHALL NOT skip the map's `main` thread because of an optional `abilities_main` thread.

#### Scenario: Optional entry point absent

- **WHEN** the environment attempts to spawn an optional initialization thread whose function is not declared by the loaded scripts
- **THEN** one bounded English diagnostic names that function, the map's `main` thread is still queued and executed, and the run continues to the melee game screen

#### Scenario: Scene initialization continues

- **WHEN** an optional model or texture resource is missing during doodad/destructable loading
- **THEN** the diagnostic is bounded (at most once per path), the remaining doodads/destructables still load, and no null-stream exception escapes into the LWJGL application thread

### Requirement: Initialization diagnostics are bounded

Initialization SHALL NOT flood the log with per-object failures. Missing optional resources and missing optional entry points SHALL each produce a bounded, deduplicated English diagnostic, while genuinely required resources keep their existing failure behavior.

#### Scenario: Full map load log volume

- **WHEN** a full `LostTemple.w3x` load completes
- **THEN** the log has no repeated `IllegalArgumentException: input == null!` stack traces for the same missing path and no repeated "unable to spawn jass thread" errors for the same function
