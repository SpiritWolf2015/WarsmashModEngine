# Spec Delta

## MODIFIED Requirements

### Requirement: Game server starts from the runtime image

The compose server service SHALL start the game server from the runtime image's native executable instead of a Gradle-managed project or a Java classpath, without mounting the repository sources or a dependency cache.

#### Scenario: Server service runs without Gradle
- **WHEN** the server service is run
- **THEN** the game server process starts from the native executable with no Gradle wrapper, daemon, JRE or mounted repository present

#### Scenario: Runtime image shared with lobby
- **WHEN** the compose configuration is inspected
- **THEN** the server and lobby services use the same runtime image target and neither mounts the Gradle cache
