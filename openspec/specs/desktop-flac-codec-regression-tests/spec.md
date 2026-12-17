# desktop-flac-codec-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the platform-independent FLAC frame header, stream info, seek table, bit stream, Rice entropy coding, subframe encoders and decoder boundaries inside the desktop module from in-memory buffers, so that coverage growth stays measurable under both denominators without a graphics context, audio device, licensed assets or weakening frozen gates.

## Requirements

### Requirement: FLAC metadata and frame headers round trip through in-memory buffers

New test sources SHALL write stream info, seek tables and frame headers to in-memory bit streams and parse them back, and SHALL assert concrete field values, default values, written byte counts, CRC values and equivalence-class dispatch. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Header and metadata fields are observable

- **WHEN** a test writes a stream info block, a seek table block or a frame header with fixed field values to an in-memory buffer and parses it back
- **THEN** it asserts the resulting block size, sample rate, sample depth, channel assignment, sample offset, MD5 hash, seek point fields, byte counts and CRC values against fixed expected values, including non-default and boundary-valued code branches

#### Scenario: Encoder options drive observable sample round trips

- **WHEN** a test encodes fixed constant, ramp or seeded sample arrays with distinct search options and decodes the resulting in-memory FLAC stream
- **THEN** it asserts each channel's sample values, block sizes and end-of-stream status against the fixed input, and asserts the selected size estimates or option fields where the encoder exposes them

### Requirement: Boundary and malformed inputs are asserted with English failure reasons

New test sources SHALL drive value checks, UTF-8 coded numbers, Rice parameters, low-level input readers, frame decoders and metadata dispatch with minimal, repeated or malformed in-memory buffers, and SHALL assert the resulting defaults, empty collections, dispatched handler or English failure reason without weakening assertions.

#### Scenario: Value checks and option constructors reject invalid fields

- **WHEN** fixed invalid field combinations are supplied to stream info, seek table, frame info and search option checks
- **THEN** each case throws an exception whose English message distinguishes the invalid field, and the valid case returns silently with assertable defaults

#### Scenario: Decoder and low-level input failures are observable

- **WHEN** fixed malformed frame headers, subframes, metadata blocks or truncated in-memory buffers are supplied separately
- **THEN** each input throws an exception with an assertable English reason, seeks and bit positions remain assertable, and no test silently accepts a default value in place of the failure

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts and the desktop module's counts are reported separately, stating that the denominator stays at six modules

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values, the desktop minimum stays at zero, and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
