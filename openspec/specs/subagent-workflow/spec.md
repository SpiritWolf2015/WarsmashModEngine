# subagent-workflow Specification

## Purpose

Defines how AI assistants may be orchestrated into subagents in this repository, bounding authorization, file ownership, side effects and finding verification so parallel work cannot change shared state or silently pass as complete.

## Requirements

### Requirement: Explicit orchestration opt-in

Multi-agent orchestration SHALL start only when the user explicitly requests it or invokes a named workflow; ordinary tasks SHALL use a single agent. The leader SHALL only orchestrate and SHALL NOT write project files, and bypass-permission modes SHALL NOT be used.

#### Scenario: Ordinary task
- **WHEN** a task arrives without an explicit multi-agent request
- **THEN** no orchestration workflow starts and at most one agent is used

#### Scenario: Explicit orchestration request
- **WHEN** the user explicitly asks for multi-agent orchestration or names a workflow
- **THEN** the leader starts that workflow, only orchestrates, and does not write project files

### Requirement: Role ownership distributed with the repository

The repository SHALL ship version-controlled role definitions, each declaring its writable scope, forbidden paths, acceptance commands and prohibitions. The tool permissions declared for a role SHALL match its writable scope, read-only roles SHALL NOT receive write or edit tools, and every role SHALL inherit the permission deny list and the tool-call interceptor.

#### Scenario: Fresh checkout
- **WHEN** a developer checks out the repository on a new machine
- **THEN** the role definitions and workflows are present and loaded from the repository

#### Scenario: Read-only role attempts a write
- **WHEN** a read-only reviewer role is asked to modify a file
- **THEN** it has no write or edit tool available and can only produce a report

#### Scenario: Role tools contradict its scope
- **WHEN** a role defining no writable scope declares write tools, or a writable role declares none
- **THEN** the workflow configuration check fails with an English diagnostic naming the role

### Requirement: Disjoint file ownership before parallelism

Parallel subagent work SHALL proceed only when an ownership manifest maps each agent to a file set and the intersection of all sets is empty. Files listed as shared SHALL be modified only by the leader, and a subagent discovering a problem outside its own set SHALL report it instead of editing.

#### Scenario: Overlapping ownership
- **WHEN** two groups in a manifest claim the same file
- **THEN** the groups are merged or the work is serialized rather than run in parallel

#### Scenario: Shared file during a parallel phase
- **WHEN** a parallel phase would require changing a shared file
- **THEN** no subagent touches it and the leader handles it in a serial phase

#### Scenario: Out-of-scope finding
- **WHEN** a subagent finds a defect in another agent's file set
- **THEN** it records an out-of-scope finding in its report and does not edit that file

### Requirement: Side effects reserved for the leader

Staging and committing, the full check suite, the full build, OpenSpec archiving, and changes to CI or permission configuration SHALL be performed only by the leader after parallel work finishes. Subagents SHALL NOT perform them, and remote synchronization SHALL remain exclusive to the human developer with no exception and no indirect route.

#### Scenario: Subagent asked to commit
- **WHEN** a subagent is asked to stage, commit or archive during a parallel phase
- **THEN** it refuses and reports the request instead of performing it

#### Scenario: Merge verification
- **WHEN** all parallel groups report completion
- **THEN** the leader runs the full check suite and the full build once and inspects the resulting diff

#### Scenario: Remote synchronization request
- **WHEN** any orchestration step appears to require remote coordination
- **THEN** the workflow explains the need and waits for the human developer, without an automatic exemption

### Requirement: Structured findings and adversarial verification

Review workflows SHALL pin JSON field names in prompts and parse textual results, SHALL NOT rely on a structured-output tool, and SHALL lock the review scope before review. An empty scope SHALL abort the workflow. Every finding SHALL be checked by an adversarial verifier whose default verdict is refuted, and any result that is null or unparseable SHALL be treated as not confirmed and SHALL be logged as uncovered.

#### Scenario: Empty scope
- **WHEN** the scope-locking step returns no files
- **THEN** the workflow aborts instead of reporting a review over an empty range

#### Scenario: Unfounded finding
- **WHEN** a reviewer reports a finding whose file, line or evidence cannot be confirmed
- **THEN** the adversarial verifier refutes it and the finding is excluded from confirmed results

#### Scenario: Unparseable verification
- **WHEN** an adversarial verifier returns output that cannot be parsed
- **THEN** the finding is counted as not confirmed rather than as verified

#### Scenario: Agent returns no result
- **WHEN** one branch of a parallel or pipeline stage returns null
- **THEN** the workflow filters it out, logs the uncovered item, and does not claim full coverage

### Requirement: Workflow configuration gate

The local check entry point SHALL mechanically verify the authoritative workflow text and its references, the role definitions and their tool consistency, the review dimension set, the intact Git operation boundary, and the encoding baseline of the new configuration files. It SHALL fail with English diagnostics naming the missing item when any of these is removed, weakened or disconnected, and SHALL report the number of inspected items.

#### Scenario: Consistent repository
- **WHEN** the workflow text, roles, workflows, dimensions and permission configuration are consistent
- **THEN** the check passes and reports the number of inspected items

#### Scenario: Workflow weakened
- **WHEN** a role definition, a review dimension, the interceptor wiring or a deny entry is removed
- **THEN** the check fails with an English diagnostic naming the missing item and the suite exits non-zero

### Requirement: Workflow gate self-test

The workflow configuration check SHALL include an embedded self-test with passing and failing samples for every checked dimension, proving both that intact configuration passes and that each form of weakening is detected.

#### Scenario: Self-test covers both outcomes
- **WHEN** the check entry point runs the workflow configuration check
- **THEN** its self-test proves intact configuration passes and weakened configuration fails

### Requirement: Cross-platform CI parity for the workflow gate

CI SHALL run the same check entry point on a Linux runner and a Windows runner, with an explicit workflow-gate step on the conventions job and automatic discovery on the Windows verification job, producing the same result on both platforms.

#### Scenario: Explicit conventions step
- **WHEN** the conventions job runs on a pull request or a push to main
- **THEN** it executes the workflow configuration check as a visible step

#### Scenario: Windows discovery
- **WHEN** the Windows verification job runs the check entry point
- **THEN** it discovers and runs the same workflow configuration check without a separate script

#### Scenario: Same result on both platforms
- **WHEN** the same checkout is validated on Linux and Windows
- **THEN** the workflow configuration check reports PASS, FAIL or SKIP consistently on both
