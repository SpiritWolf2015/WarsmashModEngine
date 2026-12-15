# network-protocol-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the shared network protocol layer with in-memory channels and managed temporary files, so that a second module gains measurable coverage growth without starting real networks or weakening frozen gates.

## Requirements

### Requirement: Network protocol assertions use in-memory channels and managed temporary files

New test sources SHALL drive the protocol stack through in-memory buffers and an embedded channel, and SHALL use JUnit-managed temporary directories when a file is unavoidable. Tests MUST NOT open real sockets, require licensed game assets, a graphics context, X11 display or network access, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Embedded channel captures protocol envelopes

- **WHEN** a test writes a protocol message through an embedded channel instead of a network socket
- **THEN** it asserts the resulting envelope fields, protocol version and payload against fixed expected values

#### Scenario: Temporary files stay under test management

- **WHEN** a class under test requires a file path for map data
- **THEN** the test supplies a temporary path owned by the test framework and asserts the resulting sequence and checksum behavior without touching repository assets

### Requirement: Protocol writer and notifier semantics are asserted

New test sources SHALL assert concrete observable semantics of the client-to-server writer and the server-to-client notifier: field truncation at configured limits, envelope dispatch, subscriber fan-out counts, reason enums and out-of-sequence diagnostics.

#### Scenario: Writer truncates and dispatches messages

- **WHEN** username, channel name, message text or other bounded inputs exceed their configured limits
- **THEN** the tests assert the truncated values in the captured envelopes and the correct message type for each writer method

#### Scenario: Notifier fans out to every subscriber

- **WHEN** a notifier with several subscribers receives a server-to-client event
- **THEN** the tests assert that every subscriber observes the event with the same reason, token or payload values

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts, and the selected module's counts are reported separately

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
