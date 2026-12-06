# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

### Requirement: Network dependencies in release artifacts

Release images and the desktop distribution SHALL include the Netty and Protobuf runtime jars together with their license notices, so the packaged game and server can start without a Gradle-managed classpath.

#### Scenario: Packaged server starts
- **WHEN** the release image is produced and the lobby server is started from it
- **THEN** the server starts and accepts connections without a missing-class error

#### Scenario: Packaged client connects
- **WHEN** the desktop distribution is produced and the game is started from it
- **THEN** the client can connect to the lobby and enter a game
