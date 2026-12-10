# Spec Delta

## ADDED Requirements

### Requirement: Containerized build entry points

The project SHALL provide containerized entry points for compiling, running JUnit tests, running repository checks and starting servers on Linux, with results equivalent to the documented local `./gradlew` commands and without changing the required JDK 25 or Gradle 9.3.0 wrapper version lines.

#### Scenario: Container build matches local build
- **WHEN** a developer builds the project through the containerized entry point instead of a locally installed JDK
- **THEN** all six modules compile and the build completes with the same outcome as `./gradlew build`

#### Scenario: Version lines unchanged
- **WHEN** `./gradlew --version` is run inside the container
- **THEN** it reports the Gradle 9.3.0 wrapper distribution and a JDK 25 launcher JVM, matching `docs/development/build-and-test.md`
