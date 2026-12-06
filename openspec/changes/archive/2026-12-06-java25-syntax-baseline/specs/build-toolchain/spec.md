# Spec Delta

## MODIFIED Requirements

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
