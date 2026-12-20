# native-image-gap-detection Specification

## Purpose

Detects Native Image reachability and configuration gaps before a user hits them at runtime, using static consistency checks, build-time diagnostics post-processing and an automated networked-entry smoke scenario, while keeping the frozen repository check count and CI steps unchanged.

## Requirements

### Requirement: Dependency metadata compatibility matrix

The configuration gate SHALL mechanically verify the combination of a dependency version line and the reachability metadata repository version line. When a 4.2.x Netty line is combined with metadata repository 1.0.24, the gate SHALL require that the four conflicting Netty modules are excluded so upstream library-owned initialization configuration stays effective, and SHALL fail with an English diagnostic naming the missing exclusion.

#### Scenario: Conflicting exclusion removed
- **WHEN** the exclusion of the four conflicting Netty modules is removed while Netty 4.2.x and metadata repository 1.0.24 remain
- **THEN** the configuration gate fails with an English diagnostic naming the missing exclusion and the suite exits non-zero

#### Scenario: Version line changed without review
- **WHEN** the Netty version line or the metadata repository version line changes to a combination not covered by the compatibility matrix
- **THEN** the configuration gate reports an English diagnostic requiring a compatibility review instead of passing silently

#### Scenario: Consistent combination
- **WHEN** the dependency and metadata repository lines are consistent with the declared matrix
- **THEN** the configuration gate passes and reports the number of inspected items, with the check count and gate dimensions unchanged

### Requirement: Tracing agent path coverage declaration

The configuration gate SHALL verify that the declared tracing agent instrumentation tasks and merged configuration paths cover the menu, map loading, networking and save paths required by the authoritative AOT text, and SHALL fail with an English diagnostic naming any uncovered path.

#### Scenario: Single path only
- **WHEN** only one startup task is declared for tracing while the authoritative text requires four paths
- **THEN** the configuration gate fails with an English diagnostic naming the uncovered paths

#### Scenario: All four paths declared
- **WHEN** instrumentation and merged configuration paths declare all four required paths consistently
- **THEN** the configuration gate passes with the check count and gate dimensions unchanged

### Requirement: Build-time diagnostics post-processing

A successful native build SHALL produce a readable record of the actual build command line and the class initialization diagnostics, and a post-build check SHALL verify that key runtime-initialized classes are not initialized at build time and that upstream library-owned configuration files are not excluded by generated command-line exclusions. Failures SHALL produce English diagnostics and a non-zero exit.

#### Scenario: Upstream configuration excluded
- **WHEN** the generated build command line excludes library-owned initialization configuration for a networking module
- **THEN** the post-build check fails with an English diagnostic naming the excluded configuration and exits non-zero

#### Scenario: Key class initialized at build time
- **WHEN** the class initialization diagnostics mark a class that must be initialized at run time as build-time initialized
- **THEN** the post-build check fails with an English diagnostic naming that class and exits non-zero

#### Scenario: Clean build diagnostics
- **WHEN** the native build succeeds and its command line and diagnostics contain none of the guarded gaps
- **THEN** the post-build check passes and reports the number of inspected diagnostic items

### Requirement: Networked entry smoke scenario

The automated playthrough SHALL provide a networked-entry scenario that activates the Battle.net entry with X11 automation, asserts that the client log contains no class initialization failure or uncaught exception, and asserts that a connection to the lobby server port is established. Log and screenshot artifacts SHALL be written to the chosen output directory. When X11 automation tools are unavailable, the scenario SHALL report an English skip warning and MUST NOT claim a pass.

#### Scenario: Entry connects to lobby
- **WHEN** the networked-entry scenario runs with a lobby server listening on TCP 6119 and valid licensed assets
- **THEN** the scenario reports an OK result with the lobby connection established and writes log and screenshot artifacts

#### Scenario: Class initialization failure
- **WHEN** activating the entry produces a class initialization failure or an uncaught exception in the client log
- **THEN** the scenario reports an English ERROR, names the failure and exits non-zero

#### Scenario: No X11 automation tool
- **WHEN** the X11 automation tool is unavailable on the host
- **THEN** the scenario emits an English skip warning and does not report success
