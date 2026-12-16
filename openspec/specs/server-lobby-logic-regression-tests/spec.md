# server-lobby-logic-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the lobby server business logic with in-memory recording contexts and embedded channels, so that a third module gains measurable coverage growth without opening real ports or weakening frozen gates.

## Requirements

### Requirement: Lobby semantics are asserted through in-memory recording contexts

New test sources SHALL drive the lobby business logic through named in-memory implementations of its connection context, tracker and user manager, and SHALL assert concrete observable semantics such as session lifetime, game and channel membership, failure reasons and tracker events. Tests MUST NOT open real TCP or UDP ports, require licensed game assets, a graphics context, X11 display or network access, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Session and game transitions are observable

- **WHEN** a test performs handshake, account creation, login, channel join, game creation and game join against an in-memory context
- **THEN** it asserts the resulting context callbacks, failure reasons and tracker events, including the rejected-session and duplicate-name branches, against fixed expected values

#### Scenario: Bounded files stay under test management

- **WHEN** a class under test requires a file path for map data
- **THEN** the test supplies a temporary path owned by the test framework and asserts the resulting sequence, checksum and send-map behavior without touching repository assets

### Requirement: Server-to-client envelopes and field truncation are asserted

New test sources SHALL capture server-to-client envelopes through an embedded channel and SHALL assert the protocol version, payload type and concrete field values, including truncation of bounded inputs at their configured limits.

#### Scenario: Every writer event produces the expected envelope

- **WHEN** a writer method emits a server-to-client event through an embedded channel
- **THEN** the captured envelope asserts the expected payload type, protocol version and field values against fixed expected values

#### Scenario: Overlong inputs are truncated

- **WHEN** welcome message, channel name, game name, map name, user name or message text exceeds its configured limit
- **THEN** the captured envelope asserts the truncated value and the remaining fields stay unchanged

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts, the selected module's counts are reported separately, and the absence of generated sources in that module is stated

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
