# native-image-reflection-pool-metadata Specification

## Purpose

Defines the versioned reachability contract for LibGDX reflection-pool constructors in closed-world Native Image builds: the pool type observed at startup MUST be registered with its no-arg constructor, guarded by the 16th configuration gate, and proven by a rebuilt helper-free executable, without broadening the registration set or changing frozen build parameters.

## Requirements

### Requirement: GlyphRun pool constructor in versioned metadata

Versioned native-image configuration SHALL register the no-arg constructor of `com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun`, the single pool type named by the startup failure, in both the unified and classic metadata formats. Existing metadata entries MUST remain unchanged.

#### Scenario: Unified metadata declares the no-arg constructor
- **WHEN** `reachability-metadata.json` is parsed with a Python standard-library JSON read and its `reflection` array is inspected
- **THEN** exactly one entry names `com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun`, its `methods` contains `{"name": "<init>", "parameterTypes": []}`, the array grows from 313 to 314 entries, and all pre-existing 313 entries are unchanged

#### Scenario: Classic metadata declares the constructors
- **WHEN** `reflect-config.json` is parsed with a Python standard-library JSON read and the `git diff` of the metadata directory is inspected
- **THEN** exactly one entry names `com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun` with `allDeclaredConstructors: true`, the array grows from 6 to 7 entries, and no existing classic entry changes

### Requirement: Configuration gate guards the pool constructor

The 16th configuration gate SHALL extend its `METADATA_MARKERS` and embedded true-red / true-green self-test to cover the pool constructor marker, atomically with the metadata entry. Its `AUTHORITY_MARKERS`, `BUILD_MARKERS`, `VERSION_MARKERS`, `FROZEN_MARKERS`, `FROZEN_CHECKS`, `GATE_DIMENSIONS` 8 dimensions, `check_all.py` auto-discovery and 16-check count MUST remain unchanged.

#### Scenario: Intact configuration passes the 16th gate
- **WHEN** `python tools/checks/check_native_image_config.py` and `python tools/checks/check_script_conventions.py` run after the atomic metadata and self-test extension
- **THEN** both pass, the `inspected` note reports the enlarged marker count, `GATE_DIMENSIONS` stays 8 dimensions and 16 checks are discovered

#### Scenario: Pool metadata removal fails the gate
- **WHEN** the `GlyphLayout$GlyphRun` marker is removed from the versioned configuration or the gate's embedded true-red sample is evaluated, without deleting the gate marker itself
- **THEN** `_metadata_errors` or `_self_test` reports an English diagnostic naming the pool reflection entry and the suite exits non-zero

### Requirement: Registration stays narrowly scoped

The repair SHALL NOT register unrelated reflection or pool types. Only `com.badlogic.gdx.graphics.g2d.GlyphLayout$GlyphRun`, the single type named by the startup log, MAY be added; `Pools` and `ReflectionPool` are callers and MUST NOT be registered as reflection targets. The remaining versioned metadata files MUST stay unchanged.

#### Scenario: Only the logged pool type is added
- **WHEN** `git diff --numstat` over `desktop/src/main/resources/META-INF/native-image/warsmash/` is inspected
- **THEN** only `reachability-metadata.json` and `reflect-config.json` change, the added reflection entries each name the single logged pool type, and `jni-config.json`, `proxy-config.json`, `resource-config.json`, `native-image.properties` and `README.md` show no diff

#### Scenario: Unrelated pool types stay unregistered
- **WHEN** a static `grep` for `GlyphLayout`, `GlyphRun`, `Pools` and `ReflectionPool` is run over the versioned metadata directory and the changed-file diff
- **THEN** every `GlyphRun` hit is the single registered type in the two intended files, and no `com.badlogic.gdx.utils.Pools` or `com.badlogic.gdx.utils.ReflectionPool` reflection entry exists

### Requirement: Build wiring and frozen inventory unchanged

The `graalvmNative` extension SHALL keep the tracing-agent merge and the frozen `--no-fallback` argument with `fallback = false` intact. The frozen inventory MUST remain unchanged, including the `java-hotswap-shape` main spec Purpose, ADR 0002 revision, the existing 15 check scripts and CI steps, `openspec/config.yaml`, H1/H2/H3/H4 and the three-platform native CI jobs.

#### Scenario: Native extension wiring intact
- **WHEN** `git diff -- desktop/build.gradle` and the `BUILD_MARKERS` literals are inspected
- **THEN** the diff is empty, `agent {`, `metadataCopy {`, `mergeWithExisting = true`, `'--no-fallback'`, `fallback = false`, `configurationFileDirectories`, `nativeImageClasspath` and `metadataRepository` are still present, and `desktop:runtime` and `desktop:dist` remain available

#### Scenario: Frozen inventory unchanged
- **WHEN** the frozen inventory is reviewed with `git diff --stat` and the gate's `FROZEN_MARKERS` / `_frozen_diff_errors` true-red self-test samples are evaluated
- **THEN** no frozen file appears in the diff, the 15 existing check scripts, their CI steps and the three-platform native jobs are untouched, the 2000/200 effective-line limits, 20 Hz lockstep determinism, render-thread state ownership and per-file copyright headers stay intact, and weakening a frozen marker yields an English diagnostic naming that frozen item

### Requirement: Closed-world startup resolves GlyphLayout

A rebuilt helper-free executable SHALL initialize `GlyphLayout` on the render thread without the `Class cannot be created (missing no-arg constructor)` failure, using local 1.27a assets and a temporary ini with forward-slash paths. The HotSpot `desktop:runGame` path MUST NOT regress. The frozen `--no-fallback` argument MUST stay a frozen parameter only.

#### Scenario: Rebuilt native executable initializes GlyphLayout
- **WHEN** the executable is rebuilt with `D:/soft/green/jdk/native_build.bat` and run under `core/assets` with local 1.27a assets and the temporary ini
- **THEN** the log shows the OpenGL 3.3 context, and `grep -c "Class cannot be created (missing no-arg constructor): com.badlogic.gdx.graphics.g2d.GlyphLayout\$GlyphRun"` and `grep -c "ExceptionInInitializerError"` both output `0`, while any remaining gap stays exposed by closed-world AOT with `fallback = false`, versioned metadata, the 16th gate and the startup smoke rather than by the ineffective frozen `--no-fallback` argument

#### Scenario: HotSpot path shows no regression
- **WHEN** `desktop:runGame` is launched with the same assets and temporary ini under the GraalVM-environment wrapper
- **THEN** `GlyphLayout` initializes as before with no new metadata-related exception, and the log contains no `Class cannot be created (missing no-arg constructor)` diagnostic

### Requirement: Acceptance and rollback discipline

The startup smoke SHALL be reported honestly: the two parallel legacy blockers MAY still prevent audio and `.w3x` loading and MUST be recorded as a failed branch rather than a pass. `desktop:runtime` (jlink) SHALL remain the default artifact on any failure. Performance thresholds MUST be inherited from the active AOT delta and the authoritative AOT section only, without invented numeric limits.

#### Scenario: Startup metadata failure keeps jlink as default
- **WHEN** the rebuilt-executable smoke log and the versioned observation-notes section are inspected
- **THEN** any remaining startup blocker is named with its real file and line (the `MdlxModel.java:128` Integer-to-Enum cast or the `GameUIInflatePart8.java:110` null inflated child), the jlink default-artifact rollback is retained, and no success claim is made for audio or `.w3x` loading without log evidence

#### Scenario: Performance thresholds remain inherited
- **WHEN** the acceptance report and the tasks open-questions section are inspected for `--pgo-instrument` / `--pgo`, frame time and 20 Hz step stability
- **THEN** only measured curves and relative conclusions appear, the wording inherits `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` and the authoritative AOT section, and numeric thresholds are listed as awaiting human decision
