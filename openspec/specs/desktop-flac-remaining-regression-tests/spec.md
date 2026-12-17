# desktop-flac-remaining-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining platform-independent FLAC logic inside the desktop module — LPC search dispatch in frame and linear-predictive encoders, remaining decoder failure equivalence classes, and frame-header/bit-stream/entropy-coding boundaries — with in-memory buffers and fixed sample arrays, so that coverage growth stays measurable under both denominators without a graphics context, audio device, licensed assets or weakening frozen gates.

## Requirements

### Requirement: LPC search dispatch produces observable estimates and encoded streams

New test sources SHALL drive frame and linear-predictive encoders with fixed sample arrays and distinct search options, and SHALL assert size estimates, selected orders, rice parameters, written bit streams and English failure reasons of invalid arguments. Tests MUST NOT require a graphics context, X11 display, audio device, licensed game assets, network access or a running simulation, and MUST NOT pass merely by touching lines without asserting results.

#### Scenario: Search options drive observable encoder results

- **WHEN** fixed constant, ramp, undulating and seeded sample arrays are encoded with distinct search options and bounded orders
- **THEN** size estimates, rice orders, written byte counts and encoded frame metadata are asserted against fixed expected values, and encoding followed by decoding reproduces each channel's samples

#### Scenario: Invalid encoder arguments fail with English reasons

- **WHEN** fixed out-of-range sample depths, orders, shifts or search options are supplied to encoder factories and constructors
- **THEN** each case throws an exception whose English message distinguishes the invalid argument, and valid cases return silently with assertable estimates

### Requirement: Remaining decoder failure equivalence classes are asserted

New test sources SHALL drive frame and stream decoders and low-level input readers with minimal, repeated or malformed in-memory buffers, and SHALL assert resulting defaults, seek positions, bit positions and English failure reasons without weakening assertions.

#### Scenario: Malformed frames and metadata are observable

- **WHEN** fixed malformed sync codes, reserved bits, UTF-8 numbers, code words, CRCs, subframes or truncated in-memory buffers are supplied separately
- **THEN** each input throws an exception with an assertable English reason, seeks and bit positions remain assertable, and no test silently accepts a default value in place of a failure

#### Scenario: Audio block and seek boundaries are observable

- **WHEN** fixed in-memory FLAC streams are read at valid, boundary and out-of-range sample positions
- **THEN** returned block sizes, sample values, stream-end status and metadata dispatch outcomes are asserted against fixed expected values

### Requirement: Frame-header and entropy-coding boundaries remain assertable

New test sources SHALL drive frame-header code dispatch, seek tables, stream info, Rice entropy coding and bit-stream helpers with fixed in-memory values, and SHALL assert field values, CRC results, byte counts, defaults and English failure reasons.

#### Scenario: Header and bit-stream boundaries are observable

- **WHEN** fixed header field combinations, CRC values, bit widths and Rice residual arrays are supplied
- **THEN** decoded fields, CRC-8/CRC-16 values, alignment padding, byte counts and equivalence-class dispatch are asserted against fixed expected values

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
