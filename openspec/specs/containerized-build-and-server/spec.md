# containerized-build-and-server Specification

## Purpose

Defines a reproducible headless container environment for building, testing, checking and running the Warsmash servers on Linux, including the image layering, compose entry points, cache and asset boundaries that keep the container path equivalent to the existing local commands.

## Requirements

### Requirement: Containerized toolchain

The container image SHALL provide an open-source JDK 25 and the headless prerequisites for the Gradle 9.3.0 wrapper, without changing the project's required JDK or Gradle version lines.

#### Scenario: Full build inside the container
- **WHEN** a developer runs the containerized build entry point for `./gradlew build`
- **THEN** all six modules compile under JDK 25 with the Gradle 9.3.0 wrapper and the build completes without errors

#### Scenario: Open-source base distribution
- **WHEN** the image is built from its declared base
- **THEN** the base is an open-source Debian 13 distribution, the JDK 25 comes from an open-source Temurin release and no closed-source JDK distribution is referenced

### Requirement: Multi-stage image layers

The image build SHALL separate a build stage from a runtime stage; the runtime stage SHALL contain only the server native executables and their runtime resources, and SHALL NOT contain a JRE, Java classpath artifacts, the repository sources or build intermediates.

#### Scenario: Runtime stage carries no sources
- **WHEN** the runtime image is inspected after the build
- **THEN** the repository source tree, Gradle build outputs and wrapper distribution caches are absent from it

#### Scenario: Server output available at runtime
- **WHEN** the build stage produces the server executables
- **THEN** the runtime stage contains both native executables and can launch them without the Gradle project, a JRE or a fat jar present

### Requirement: Named workflow entry points

The compose configuration SHALL expose named services for compiling, running JUnit tests, running repository checks and starting a server, each executing the same command as its local counterpart.

#### Scenario: Compile service
- **WHEN** the compile service is run
- **THEN** it executes the equivalent of `./gradlew build` on the mounted repository

#### Scenario: Test service
- **WHEN** the test service is run
- **THEN** it executes the equivalent of `:shared:test` and `:server:test`, running the JUnit suites

#### Scenario: Repository check service
- **WHEN** the check service is run
- **THEN** it executes the equivalent of `python tools/check_all.py` and reports `[PASS]` / `[FAIL]` / `[SKIP]` results

#### Scenario: Server service
- **WHEN** the server service is run
- **THEN** it starts a server with the same startup semantics as `./gradlew server:run` or the packaged server distribution

### Requirement: Source and cache reuse

The repository sources and dependency caches SHALL be supplied through mounts or named volumes so repeated runs pick up source changes and cached dependencies without rebuilding the image.

#### Scenario: Source change without image rebuild
- **WHEN** a developer edits a source file in the mounted repository and reruns a workflow service
- **THEN** the run observes the change without rebuilding the image

#### Scenario: Cached dependencies reused
- **WHEN** a workflow service is run a second time on the same host
- **THEN** the Gradle dependency cache is reused from the named volume instead of being downloaded again

### Requirement: Headless server runtime

The server container SHALL run headless and SHALL declare the game server UDP 6115 and lobby server TCP 6119 endpoints, preserving the existing server startup semantics.

#### Scenario: Game server binds UDP 6115
- **WHEN** the game server is started in the container
- **THEN** it binds UDP 6115 and `start` on standard input still calls `startGame()`

#### Scenario: Lobby server binds TCP 6119
- **WHEN** the lobby server is started in the container
- **THEN** it binds TCP 6119 and waits for connection-close events

### Requirement: War3 asset boundary

Licensed War3 assets SHALL NOT be copied into any image; they SHALL be provided at runtime through a read-only mount and referenced by an ini that uses forward slashes.

#### Scenario: No assets in the image
- **WHEN** any image produced by this change is inspected
- **THEN** no licensed MPQ, BLP or other War3 asset files are present in its layers

#### Scenario: Mounted assets resolvable
- **WHEN** assets are mounted read-only and an ini with forward-slash paths is supplied
- **THEN** the data sources in `[DataSources]` resolve against the mounted paths

### Requirement: Headless scope boundary

The containerized environment SHALL cover only headless operations and SHALL NOT provide an OpenGL 3.3 or X11 forwarding stack; existing artifacts, repository checks and CI jobs SHALL remain unchanged.

#### Scenario: No graphics stack
- **WHEN** the image definition or compose services are inspected
- **THEN** no Mesa/OpenGL/X11 packages, `DISPLAY` forwarding or graphical client launch examples are declared

#### Scenario: Existing gates and artifacts untouched
- **WHEN** the repository checks and CI configuration are inspected after this change
- **THEN** the 16 discovered checks, the CI jobs and the jlink / fat jar / native artifacts remain as before
