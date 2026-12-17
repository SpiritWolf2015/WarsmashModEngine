# desktop-audio-logic-regression-tests Specification

## Purpose

Defines the observable contract for asserting the desktop WAV container reader and FLAC metadata and sample round trips from in-memory data, so that the only Java module without JUnit tests gains a reproducible headless regression baseline without a graphics context, audio device or licensed assets.

## Requirements

### Requirement: WAV PCM headers and sample data are asserted from in-memory input

Desktop WAV reading logic SHALL expose channel count, sample rate and remaining data length from an in-memory byte stream, and SHALL return sample data limited by the remaining length until it reaches the end of the data chunk.

#### Scenario: Valid 16-bit PCM header is parsed

- **WHEN** a fixed byte array containing valid RIFF / WAVE / fmt / data chunks for one or two 16-bit PCM channels is supplied
- **THEN** the channel count, sample rate and remaining data length equal the fixed constructed values, and the bytes returned by successive reads equal the constructed sample data byte for byte

#### Scenario: Data chunk boundary is respected

- **WHEN** the sample data length is not a multiple of the read buffer size and extra bytes follow the data chunk
- **THEN** the final read returns only the bytes within the remaining length, the following read returns the end-of-stream marker, and the extra bytes never enter the sample data

### Requirement: Invalid WAV inputs are rejected with observable reasons

Non-conforming WAV inputs SHALL fail with assertable English failure reasons instead of silently returning defaults or swallowing the error.

#### Scenario: Format and layout equivalence classes fail

- **WHEN** fixed streams with a missing RIFF or WAVE marker, a non-PCM format code, a channel count other than 1 or 2, a sample depth other than 16 bits, or a missing fmt or data chunk are supplied separately
- **THEN** each input throws an exception whose English message distinguishes the format, channel, depth and missing-chunk failures

#### Scenario: Truncated chunk data fails

- **WHEN** a chunk declares a length larger than the bytes actually available
- **THEN** reading fails with an end-of-stream exception and the incomplete chunk is not returned as valid sample data

### Requirement: FLAC metadata and sample round trips are asserted in memory

FLAC metadata and audio blocks SHALL be encoded into an in-memory byte array and decoded back, with stream-info fields, sample values, block sizes and end-of-stream status asserted, without files, network access or audio devices.

#### Scenario: Encoded samples round-trip through the decoder

- **WHEN** fixed sample arrays, a fixed sample rate / channel count / sample depth and fixed encoder options are written as in-memory FLAC data, then all metadata blocks and audio blocks are read back
- **THEN** the stream-info sample rate, channel count, sample depth and total sample count, each block size and every channel's sample values equal the fixed input, and the end of stream returns zero

#### Scenario: Metadata and magic failures are observable

- **WHEN** in-memory streams with an invalid magic string, a first block that is not stream info, duplicate stream info, a duplicate seek table, or an audio read before all metadata is consumed are supplied separately
- **THEN** each input throws an exception with an assertable English reason, and on the valid path the metadata block types and data are assertable in order

### Requirement: Desktop audio tests stay platform-independent and deterministic

New test sources SHALL use only in-memory inputs and fixed expected values, MUST NOT start a game window, OpenGL context, audio device, real network port or licensed War3 assets, and MUST NOT change the 20 Hz fixed step, seeded randomness or render-thread state ownership.

#### Scenario: Headless execution passes on the CI build

- **WHEN** the full build and desktop tests run in an environment without a display or audio device
- **THEN** all assertion-based tests pass and no window, device or asset-availability failure occurs

#### Scenario: Fixed inputs produce fixed assertions

- **WHEN** the same fixed byte array or sample array is used to rerun the tests
- **THEN** the asserted values stay identical and no unseeded randomness, wall-clock time or thread scheduling dependency is introduced
