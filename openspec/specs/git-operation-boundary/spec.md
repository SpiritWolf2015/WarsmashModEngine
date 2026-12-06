# git-operation-boundary Specification

## Purpose

Defines the boundary between AI assistants and the human developer for Git operations, and the enforced checks that keep remote synchronization exclusively manual, so shared remote state is never changed by an agent.

## Requirements

### Requirement: Local Git operations permitted for AI

AI assistants SHALL perform local Git operations that do not change remote state, including read-only inspection and local writes such as staging and committing. After a local commit, the assistant SHALL report the local commit hash and state that the commit was not pushed, without prompting the developer repeatedly.

#### Scenario: Local inspection and commit
- **WHEN** an assistant inspects history or records a local commit during a task
- **THEN** the operation completes locally and the remote repository is unchanged

#### Scenario: Commit reported without pushing
- **WHEN** an assistant finishes a local commit
- **THEN** it reports the commit hash and that the change remains local, leaving the push decision to the developer

### Requirement: Remote synchronization reserved for the human developer

Every command that exchanges state with a remote repository SHALL be executed only by the human developer; AI assistants MUST NOT run any such command. There SHALL be no exception.

#### Scenario: Remote sync command attempted
- **WHEN** an assistant attempts a push (including force, tags, all and mirror variants), fetch, pull, clone, submodule update, remote add/set-url/remove/rename/prune, or a hosting-CLI PR/release/issue command
- **THEN** the attempt is refused and the human developer performs it manually

#### Scenario: No exception
- **WHEN** a task appears to require remote coordination such as creating a remote branch or opening a PR
- **THEN** the assistant explains the need and waits for the developer to act manually, without an automatic exemption

### Requirement: Indirect remote synchronization prohibited

AI assistants SHALL NOT reach a remote repository through an indirect route such as a script, CI configuration, Git alias, or an IDE or MCP "sync/publish" entry point.

#### Scenario: Indirect remote sync attempted
- **WHEN** a push is wrapped in a script, CI step, Git alias, or an IDE or MCP sync entry point and executed
- **THEN** the prohibition still applies and the assistant does not use that route

### Requirement: Tool-level enforcement

The repository SHALL ship a version-controlled permission configuration with an explicit deny list for remote-syncing commands and a tool-call interceptor that rejects those commands before execution. The deny list SHALL take precedence over bypass modes, the interceptor SHALL print an English refusal reason, and the configuration SHALL NOT be editable by AI assistants. Local Git commands MUST NOT be rejected by the interceptor.

#### Scenario: Configuration distributed
- **WHEN** a developer checks out the repository on a new machine
- **THEN** the permission configuration and interceptor are present and loaded from the repository

#### Scenario: Blocked command rejected
- **WHEN** a tool call contains a remote-syncing command
- **THEN** it is denied with an English reason naming the human-only boundary

#### Scenario: Local command allowed
- **WHEN** a tool call contains only local Git commands
- **THEN** the interceptor does not deny it

#### Scenario: Self-modification blocked
- **WHEN** an assistant attempts to edit the permission configuration or Git internals
- **THEN** the edit is denied by the permission configuration

### Requirement: Boundary configuration gate

The local check entry point SHALL mechanically verify that the authoritative boundary text, the permission configuration, the interceptor wiring, and the set of blocked command patterns stay consistent, and SHALL fail with English diagnostics when any item is missing, weakened, or disconnected. The check SHALL include an embedded self-test with passing and failing samples for every blocked pattern.

#### Scenario: Consistent repository
- **WHEN** the boundary text, permission configuration, interceptor, and blocked patterns are consistent
- **THEN** the check passes and reports the number of inspected items

#### Scenario: Boundary weakened
- **WHEN** a deny entry is removed, the interceptor is disconnected, or the authoritative boundary text is deleted
- **THEN** the check fails with an English diagnostic naming the missing item

#### Scenario: Self-test covers both outcomes
- **WHEN** the check entry point runs the boundary check
- **THEN** its self-test proves each blocked pattern is refused and local commands pass

### Requirement: Cross-platform CI parity

CI SHALL run the same check entry point on a Linux runner and a Windows runner, with an explicit boundary-check step on the conventions job and automatic discovery on the Windows job, producing the same result on both platforms.

#### Scenario: Explicit conventions step
- **WHEN** the conventions job runs on a pull request or a push to main
- **THEN** it executes the boundary check as a visible step

#### Scenario: Windows discovery
- **WHEN** the Windows verification job runs the check entry point
- **THEN** it discovers and runs the same boundary check without a separate script

#### Scenario: Same result on both platforms
- **WHEN** the same checkout is validated on Linux and Windows
- **THEN** the boundary check reports PASS, FAIL, or SKIP consistently on both
