# native-image-distribution Specification

## Purpose

Defines a JRE-free GraalVM Native Image artifact for the desktop game, with the reachability metadata, runtime initialization boundary, native library distribution, cross-platform CI and configuration gate needed to keep closed-world AOT builds reproducible and verifiable.

## Requirements

### Requirement: Native executable without a JRE

The repository SHALL provide a `nativeCompile` task that produces a self-contained executable with no bundled or required JRE, using `--no-fallback` so that any dependency on a JVM fails the build. The existing jlink image and fat jar tasks SHALL remain available unchanged as rollback artifacts.

#### Scenario: Native artifact built
- **WHEN** `./gradlew nativeCompile` runs on a supported host with a matching GraalVM and C toolchain
- **THEN** it produces a single executable that starts without any JRE on the machine

#### Scenario: Fallback image rejected
- **WHEN** the image build cannot close the world and would emit a JVM-dependent fallback
- **THEN** the build fails instead of producing a fallback executable

#### Scenario: Existing artifacts preserved
- **WHEN** the native build tooling is added
- **THEN** `desktop:runtime` and `desktop:dist` still produce their jlink image and fat jar

### Requirement: Reachability metadata and resources

Reflection, JNI, resources, ServiceLoader providers and dynamic proxy targets used at runtime SHALL be declared in versioned native-image configuration. The ImageIO SPI providers, Gson-registered types, JNI entry points, icon and logging resources, and platform native library patterns SHALL be included, and metadata SHALL be collected with the tracing agent over representative game paths.

#### Scenario: Traced configuration complete
- **WHEN** the tracing agent has run over menu, map loading, networking and save paths and the merged config is used
- **THEN** the native executable resolves its registered SPI, reflection, JNI and resource targets at runtime

#### Scenario: Metadata weakened
- **WHEN** a required provider, resource pattern or reflection entry is removed from the configuration
- **THEN** the configuration gate fails with an English diagnostic naming the missing item

### Requirement: Build-time initialization boundary

Classes whose state is populated at runtime from `warsmash.ini`, temporary directories or other external inputs SHALL be initialized at run time. Constants derived only from source literals MAY be initialized at build time. External map and asset sources read through the DataSource virtual file system SHALL remain outside the closed world.

#### Scenario: ini-driven constants respected
- **WHEN** a native executable starts with an ini specifying different Emulator constants
- **THEN** the runtime values take effect rather than values frozen at image build time

#### Scenario: External assets loaded
- **WHEN** the native executable loads a map through the configured MPQ, CASC or folder data sources
- **THEN** assets are read from those external sources without being embedded in the image

### Requirement: Native library distribution and graphics capabilities

The native artifact SHALL ship its LWJGL/OpenGL/OpenAL shared libraries alongside the executable and arrange for them to be loaded before application startup. LWJGL SHALL be a version with official Native Image compatibility, and OpenGL 3.3 context creation and capability resolution SHALL work on the render thread.

#### Scenario: Libraries loaded on a clean machine
- **WHEN** the native executable starts on a machine without a JVM and with only the shipped libraries present
- **THEN** the shared libraries load and an OpenGL 3.3 context is created

#### Scenario: Graphics extensions bound
- **WHEN** the launcher binds instanced arrays, dynamic shadow and wireframe extensions
- **THEN** capability resolution succeeds and the game renders without a capabilities error

### Requirement: Cross-platform native CI

CI SHALL build the native executable on each supported target platform (Windows and Linux) with a host matching the target, since cross-compilation is unsupported, and SHALL run the same configuration check entry point on the conventions job and through automatic discovery on the Windows verification job. The macOS hosted runner SHALL NOT be used for CI native builds.

#### Scenario: Per-platform release build
- **WHEN** a release is prepared for Windows or Linux
- **THEN** a separate native build runs on each matching runner with its own C toolchain

#### Scenario: Explicit configuration step
- **WHEN** the conventions job runs on a pull request or push to main
- **THEN** it executes the native image configuration check as a visible step and the Windows job discovers the same check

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

### Requirement: Dependency and license baseline

New build tooling and libraries SHALL use their current latest stable release lines, with versions verified against the relevant release metadata and compatibility proven in the build. The AOT runtime license combination with AGPL-3.0 SHALL be reviewed under the project's ADR process and recorded in the license notices.

#### Scenario: Version line chosen
- **WHEN** a GraalVM, Native Build Tools, LWJGL or reachability metadata repository version is selected
- **THEN** it is the latest stable line compatible with JDK 25 and Gradle 9.3, not an older mainline or a preview

#### Scenario: License reviewed
- **WHEN** a native executable is prepared for distribution
- **THEN** the SubstrateVM runtime licensing and third-party notices are reviewed and recorded

### Requirement: Acceptance and rollback

The native artifact SHALL be accepted only after a no-fallback build starts, creates an OpenGL 3.3 context, plays audio and loads a map using local War3 assets, and after a direct measurement of frame times and 20 Hz step stability relative to HotSpot produces observable output with only measured curves and relative conclusions. No profile-guided build step SHALL be required. If acceptance fails, the jlink image SHALL remain the default artifact.

#### Scenario: Smoke test passes
- **WHEN** the native executable runs with local 1.27a assets and a temporary ini
- **THEN** it launches, renders, plays audio and loads the map without a JVM

#### Scenario: Performance regression
- **WHEN** the direct measurement has no observable output or shows frame times or 20 Hz step stability worse than HotSpot
- **THEN** the change is not promoted and the jlink image remains the default artifact
