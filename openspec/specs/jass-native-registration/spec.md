# jass-native-registration Specification

## Purpose

Defines the contract that natives declared by the loaded `common.j` have registered implementations in the JASS runtime, and that any remaining gap is reported observably instead of silently returning a type's null value.

## Requirements

### Requirement: Declared natives have registered implementations

The JASS runtime SHALL provide and register an implementation for every native declared by the loaded `common.j` that map scripts can call, including `CreateTimer` and `CreateGroup`. Calling such a native SHALL execute its implementation rather than the null-value fallback, and the run log SHALL NOT contain `Call to native function that was declared but had no native implementation:` for those names.

#### Scenario: CreateTimer and CreateGroup called from a map script

- **WHEN** a loaded map script calls `CreateTimer` and `CreateGroup` during simulation
- **THEN** both calls return values of their declared handle types through registered implementations, the no-implementation error-level line is absent, and the resulting simulation objects are usable by subsequent script calls

#### Scenario: Lockstep determinism preserved

- **WHEN** timer natives are exercised across repeated runs with the same seed and the same script
- **THEN** timer events are driven by the seeded 20 Hz simulation step only, with no wall-clock time, unseeded RNG or thread scheduling introduced, and game state stays on the render thread

### Requirement: Unregistered natives are observable

The JASS runtime SHALL emit a bounded English diagnostic listing every native that is declared but not registered when native registration is checked. The empty placeholder check MUST NOT be the only signal of such a gap, and the check SHALL be verifiable by a deterministic local assertion rather than by visual log inspection alone.

#### Scenario: A declared native lacks an implementation

- **WHEN** registration is checked while one declared native has no implementation
- **THEN** a bounded English diagnostic names that native, no per-call null-value fallback is used to hide it, and the diagnostic is produced without changing the frozen JVM hot-swap source rules or the 16 repository checks

#### Scenario: All declared natives registered

- **WHEN** registration is checked after the gap is closed with 1.27a `common.j`
- **THEN** the diagnostic lists no unregistered native and the check completes without altering simulation behavior
