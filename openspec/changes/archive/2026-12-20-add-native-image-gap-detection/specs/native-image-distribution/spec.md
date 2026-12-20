# Spec Delta

## MODIFIED Requirements

### Requirement: Native image configuration gate

The local check entry point SHALL mechanically verify the authoritative AOT text and its references, the native build wiring, dependency version lines, metadata and resource manifests, CI jobs, and the encoding baseline of new configuration files. It SHALL fail with English diagnostics naming any missing, weakened or disconnected item, SHALL include an embedded self-test with passing and failing samples for every checked dimension, and SHALL report the number of inspected items.

#### Scenario: Consistent repository
- **WHEN** the native build wiring, metadata, CI and authoritative text are consistent
- **THEN** the check passes and reports the number of inspected items

#### Scenario: Configuration weakened
- **WHEN** a deny entry, a native build argument, a metadata pattern or a CI job is removed
- **THEN** the check fails with an English diagnostic naming the missing item and the suite exits non-zero

#### Scenario: Self-test covers both outcomes
- **WHEN** the check entry point runs the native image configuration check
- **THEN** its self-test proves intact configuration passes and weakened configuration fails

## ADDED Requirements

### Requirement: Extended configuration consistency checks

The configuration gate SHALL additionally verify the dependency version and metadata repository compatibility matrix, the declared tracing agent path coverage against the four paths in the authoritative text, and a whitelist of classes that must be initialized at run time, while keeping the 16-check count, 8 gate dimensions, automatic discovery and existing CI steps unchanged.

#### Scenario: Extended check weakened
- **WHEN** a compatibility exclusion, a declared tracing path or a whitelist entry is removed
- **THEN** the check fails with an English diagnostic naming the missing item and the suite exits non-zero

#### Scenario: Declared path coverage falls short
- **WHEN** the declared tracing agent instrumentation and merged configuration paths cover fewer than the four paths required by the authoritative text
- **THEN** the check fails with an English diagnostic naming the uncovered paths and the suite exits non-zero

#### Scenario: Extended check consistent
- **WHEN** the compatibility matrix, path coverage and runtime-initialization whitelist are consistent with the authoritative text
- **THEN** the check passes and reports the number of inspected items with the check count and gate dimensions unchanged
