# Spec Delta

## ADDED Requirements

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
