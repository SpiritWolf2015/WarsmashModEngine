# containerized-game-server-startup Specification

## Purpose

Defines how the containerized game server starts from the packaged server distribution and accepts the `start` command on standard input, so the UDP 6115 service keeps the same startup semantics as the local server without depending on a Gradle-managed classpath.

## Requirements

### Requirement: Game server starts from the runtime image

The compose server service SHALL start the game server from the runtime image's native executable instead of a Gradle-managed project or a Java classpath, without mounting the repository sources or a dependency cache.

#### Scenario: Server service runs without Gradle
- **WHEN** the server service is run
- **THEN** the game server process starts from the native executable with no Gradle wrapper, daemon, JRE or mounted repository present

#### Scenario: Runtime image shared with lobby
- **WHEN** the compose configuration is inspected
- **THEN** the server and lobby services use the same runtime image target and neither mounts the Gradle cache

### Requirement: Game server standard input

The game server container SHALL accept `start` on standard input from both an interactive terminal and a piped non-TTY run, so that `startGame()` is called.

#### Scenario: Piped start in a non-TTY run
- **WHEN** `start` is piped into a non-TTY run of the server service
- **THEN** `startGame()` is called and an observable `sending finishedTurn` log line is produced

#### Scenario: Interactive start
- **WHEN** a developer runs the server service interactively and types `start`
- **THEN** `startGame()` is called with the same observable log line

### Requirement: Game server port and service boundary

The game server container SHALL keep the UDP 6115 endpoint and SHALL NOT add a container-side Gradle development entry point or a graphics stack.

#### Scenario: UDP 6115 preserved
- **WHEN** the server service is started with published ports
- **THEN** UDP 6115 is mapped and the game server binds it

#### Scenario: Service set unchanged
- **WHEN** the compose configuration is inspected after this change
- **THEN** the named services remain compiling, testing, checking, game server and lobby, with no additional Gradle development service or display forwarding
