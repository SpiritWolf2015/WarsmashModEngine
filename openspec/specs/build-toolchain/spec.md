# build-toolchain Specification

## Purpose

Describes the JDK and Gradle versions required to build and run the project, which build tasks are available for producing runnable artifacts, and the runtime compatibility guarantees developers can rely on across the supported desktop platforms.

## Requirements

### Requirement: JDK 25 toolchain

The project SHALL require JDK 25 as the compile and runtime JDK, while source code MUST stay within the hot-swap compatible Java 25 syntax subset defined by the `java-hotswap-shape` capability.

#### Scenario: Full build with JDK 25
- **WHEN** a developer runs `./gradlew build` (or `gradlew.bat build` on Windows) with JDK 25 installed
- **THEN** all six modules compile successfully and the build completes without errors

#### Scenario: Java 8 syntax preserved
- **WHEN** source files are compiled with the JDK 25 toolchain
- **THEN** the compiled source set stays within the hot-swap compatible Java 25 syntax subset, with no construct that declares new types or generates synthetic members, and H1/H2/H3 red lines still enforced

#### Scenario: Hot-swap compatible syntax subset enforced
- **WHEN** source files are compiled with the JDK 25 toolchain
- **THEN** no construct that generates new types or synthetic members (records, sealed types, lambdas, method references, nested types, switch syntax, compact source files, module import declarations) is present in the compiled source set, while method-body-only syntax such as var, text blocks and instanceof pattern matching is permitted

### Requirement: Gradle 9.x wrapper

The project SHALL use a Gradle 9.x wrapper so that the build is compatible with JDK 25.

#### Scenario: Wrapper distribution
- **WHEN** the Gradle wrapper is invoked
- **THEN** it downloads and runs a Gradle 9.x distribution (9.3 or newer)

#### Scenario: Existing developer commands unchanged
- **WHEN** a developer uses the documented commands (`desktop:runGame`, `desktop:runViewer`, `desktop:debug`, `server:run`)
- **THEN** the commands execute with the same semantics as before the upgrade

### Requirement: Runnable game task

The project SHALL provide a task that starts the game with the working directory set to `core/assets` and the `warsmash.ini` configuration loaded.

#### Scenario: Game starts with a test map
- **WHEN** `./gradlew desktop:runGame -Pargs="-loadfile <map> -window"` is executed with valid War3 assets configured
- **THEN** the game launches in windowed mode and loads the specified map

### Requirement: ANTLR generated parsers compile

The generated parser sources for FDF and JASS SHALL compile and execute correctly under JDK 25.

#### Scenario: Parser sources compile from grammar
- **WHEN** a clean build runs the ANTLR generation tasks
- **THEN** generated sources in `build/generated-src` compile without errors and the parser modules load successfully

### Requirement: Third-party runtime compatibility

The project SHALL run its third-party dependencies (LibGDX/LWJGL native, XStream, Gson, ANTLR runtime, Netty, Protobuf runtime) on JDK 25, applying JVM flags where strong encapsulation requires them.

#### Scenario: Native libraries load
- **WHEN** the game starts on a supported desktop platform (Windows or Linux, x86-64 or ARM)
- **THEN** LWJGL native libraries load and OpenGL 3.3 context creation succeeds

#### Scenario: XStream reflection access
- **WHEN** the server serializes or deserializes user data with XStream on JDK 25
- **THEN** no `InaccessibleObjectException` is thrown and data round-trips correctly

#### Scenario: Network libraries on JDK 25
- **WHEN** a clean build compiles and runs the Netty and Protobuf runtime on JDK 25
- **THEN** channel bootstrap and message encode/decode succeed without reflection or module-access failures

### Requirement: Build task set documentation

The project documentation SHALL describe the available build tasks and the required JDK version.

#### Scenario: Documentation reflects toolchain
- **WHEN** a developer consults `docs/development/build-and-test.md`
- **THEN** the documented JDK requirement and build task list match the actual Gradle configuration

### Requirement: Network dependencies in release artifacts

Release images and the desktop distribution SHALL include the Netty and Protobuf runtime jars together with their license notices, so the packaged game and server can start without a Gradle-managed classpath.

#### Scenario: Packaged server starts
- **WHEN** the release image is produced and the lobby server is started from it
- **THEN** the server starts and accepts connections without a missing-class error

#### Scenario: Packaged client connects
- **WHEN** the desktop distribution is produced and the game is started from it
- **THEN** the client can connect to the lobby and enter a game

### Requirement: Native image artifact

The project SHALL provide a third runnable artifact built with GraalVM Native Image that starts without a JRE, alongside the existing jlink runtime image and fat jar. The native build SHALL use a GraalVM and Native Build Tools release line compatible with JDK 25 and Gradle 9.3, and SHALL fail rather than emit a JVM-dependent fallback image.

#### Scenario: JRE-free startup
- **WHEN** a developer runs `./gradlew nativeCompile` and launches the resulting executable on a machine with no JVM installed
- **THEN** the game starts and the same `-window` / `-nolog` / `-loadfile` / `-ini` arguments are honored

#### Scenario: Toolchain compatibility
- **WHEN** the native build tooling is invoked with the project's JDK 25 and Gradle 9.3 wrapper
- **THEN** the build completes without a class-file-version or plugin incompatibility error

#### Scenario: Build task documentation
- **WHEN** a developer consults the documented build tasks
- **THEN** the native artifact task, its platform requirements and the remaining jlink/fat jar tasks are described

### Requirement: Containerized build entry points

The project SHALL provide containerized entry points for compiling, running JUnit tests, running repository checks and starting servers on Linux, with results equivalent to the documented local `./gradlew` commands and without changing the required JDK 25 or Gradle 9.3.0 wrapper version lines.

#### Scenario: Container build matches local build
- **WHEN** a developer builds the project through the containerized entry point instead of a locally installed JDK
- **THEN** all six modules compile and the build completes with the same outcome as `./gradlew build`

#### Scenario: Version lines unchanged
- **WHEN** `./gradlew --version` is run inside the container
- **THEN** it reports the Gradle 9.3.0 wrapper distribution and a JDK 25 launcher JVM, matching `docs/development/build-and-test.md`
