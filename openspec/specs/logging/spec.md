# logging Specification

## Purpose

Defines the observable logging behavior of the application: diagnostic output is routed through one configurable logging facility, exception detail survives the migration, and logging never influences simulation state.

## Requirements

### Requirement: Unified diagnostic output

All application diagnostic output SHALL go through the project's single logging facility. Direct console output calls MUST NOT remain in the Java source set, except for runtime stream-redirection setup and standard-input handling.

#### Scenario: Full source scan
- **WHEN** a maintainer scans all module source directories for direct console output calls
- **THEN** no such calls remain outside the declared redirection and input-handling exceptions

#### Scenario: Startup diagnostics
- **WHEN** the game or server starts and emits startup diagnostics
- **THEN** the messages are emitted through the logging facility and remain visible to the operator

### Requirement: Configurable log level and output

The logging configuration SHALL let an operator control level and output destination, with console and file output switchable independently.

#### Scenario: No-log mode
- **WHEN** the game is launched with `-nolog`
- **THEN** no timestamped log directory or file is created and console output is still available

#### Scenario: Default launch
- **WHEN** the game is launched without `-nolog`
- **THEN** diagnostics are written to a log file and remain visible on the console

### Requirement: Exception diagnostics preserved

Caught exceptions SHALL record their stack traces through the logging facility rather than printing them directly or discarding them.

#### Scenario: Runtime exception
- **WHEN** an exception is caught in any module
- **THEN** its stack trace appears in the configured log destination

#### Scenario: Build after migration
- **WHEN** a full build runs after the migration
- **THEN** it completes without errors and no file retains a direct stack-trace print

### Requirement: Logging isolated from simulation

Logging MUST NOT alter simulation state, the command sequence, or the 20 Hz fixed step. Log level and log content MUST NOT be used as simulation branch conditions.

#### Scenario: Different log levels
- **WHEN** the same map and the same command sequence run with different log levels
- **THEN** the simulation advances identically in both runs

#### Scenario: Timestamps in logs
- **WHEN** log records carry timestamps or thread names
- **THEN** those values appear only in log output and are never read by simulation logic
