# Spec Delta

## MODIFIED Requirements

### Requirement: Multi-stage image layers

The image build SHALL separate a build stage from a runtime stage; the runtime stage SHALL contain only the server native executables and their runtime resources, and SHALL NOT contain a JRE, Java classpath artifacts, the repository sources or build intermediates.

#### Scenario: Runtime stage carries no sources
- **WHEN** the runtime image is inspected after the build
- **THEN** the repository source tree, Gradle build outputs and wrapper distribution caches are absent from it

#### Scenario: Server output available at runtime
- **WHEN** the build stage produces the server executables
- **THEN** the runtime stage contains both native executables and can launch them without the Gradle project, a JRE or a fat jar present
