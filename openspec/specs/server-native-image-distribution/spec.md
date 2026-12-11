# server-native-image-distribution Specification

## Purpose

Defines JRE-free GraalVM Native Image executables for both Warsmash servers, with the versioned reachability metadata, container runtime image, Linux CI and configuration gate needed to keep the closed-world server artifact reproducible, verifiable and rollback-safe.

## Requirements

### Requirement: Server native executables

The repository SHALL produce self-contained native executables for both the game server and the lobby server that start without a JRE, and SHALL fail the build rather than emit a JVM-dependent fallback image.

#### Scenario: Both server executables built
- **WHEN** the server native build runs on a Linux host with a matching GraalVM and C toolchain
- **THEN** it produces two executables that start without any JRE on the machine

#### Scenario: Fallback image rejected
- **WHEN** the server native build cannot close the world and would emit a JVM-dependent fallback
- **THEN** the build fails instead of producing a fallback executable

### Requirement: Server reachability metadata

Reflection, JNI, resources, ServiceLoader providers and dynamic proxy targets used by the server paths SHALL be declared in versioned native-image configuration. The configuration SHALL be collected with the tracing agent over both server startup paths and merged with the reachability metadata repository.

#### Scenario: Traced configuration complete
- **WHEN** the tracing agent has run over the game server and lobby server paths and the merged config is used
- **THEN** the native executables resolve their registered providers, reflection, JNI and resource targets at runtime

#### Scenario: Metadata weakened
- **WHEN** a required provider, resource pattern or reflection entry is removed from the server configuration
- **THEN** the configuration gate fails with an English diagnostic naming the missing item

### Requirement: JRE-free server runtime image

The container runtime stage SHALL start both servers from native executables on an open-source Debian 13 base and SHALL NOT contain a JRE, Java classpath artifacts or the repository sources.

#### Scenario: No JRE in the runtime image
- **WHEN** the runtime image is inspected after the build
- **THEN** no JRE installation, Java launcher or fat jar is present in its layers

#### Scenario: Ports and standard input preserved
- **WHEN** the server and lobby services are started from the runtime image
- **THEN** UDP 6115 and TCP 6119 are bound and `start` on standard input still calls `startGame()`

### Requirement: Server native CI and configuration gate

CI SHALL build the server native executables on a Linux host matching the container target, since cross-compilation is unsupported. The local check entry point SHALL mechanically verify their wiring, metadata and CI job while keeping the 16-check count, 8 gate dimensions and automatic discovery unchanged.

#### Scenario: Linux server native CI job
- **WHEN** a pull request or push to main is built
- **THEN** a Linux job builds both server executables with `--no-fallback` and publishes them as artifacts, while the existing desktop native jobs remain unchanged

#### Scenario: Server wiring weakened
- **WHEN** a server binary declaration, metadata file or server CI job is removed
- **THEN** the configuration gate fails with an English diagnostic and the suite exits non-zero without changing the check count

### Requirement: Acceptance and rollback

The server native artifact SHALL be accepted only after measured startup, port binding, standard input behavior and a JRE-free image inspection on the Debian 13 virtual machine, reporting only observed results and relative conclusions with no invented pass verdict. If acceptance fails, the JRE and fat jar runtime image SHALL remain the default server container artifact.

#### Scenario: Measured acceptance
- **WHEN** both native server containers are exercised on the Debian 13 virtual machine
- **THEN** the observed startup, port, standard input and image-size results are reported without numeric thresholds or unverified claims

#### Scenario: Rollback on failure
- **WHEN** the closed world cannot be closed or the measured acceptance fails
- **THEN** the JRE and fat jar runtime image is recorded as the default server container artifact and the desktop jlink and fat jar artifacts remain available
