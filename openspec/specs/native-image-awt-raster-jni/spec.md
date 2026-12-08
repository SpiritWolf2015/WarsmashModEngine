# native-image-awt-raster-jni Specification

## Purpose

Defines the versioned reachability contract for AWT `java.awt.image.Raster.initIDs` JNI field access in closed-world Native Image builds: the minimal field set observed by `GetFieldID` MUST be registered as one `jniAccessible` reflection entry, guarded by the 16th configuration gate, and proven by a rebuilt helper-free executable, without broadening the registration set or changing frozen build parameters.

## Requirements

### Requirement: AWT Raster JNI fields in versioned metadata

Versioned native-image configuration SHALL register `java.awt.image.Raster` as one `jniAccessible` reflection entry with exactly the ten JNI field names `width`, `height`, `minX`, `minY`, `sampleModelTranslateX`, `sampleModelTranslateY`, `numBands`, `numDataElements`, `sampleModel` and `dataBuffer`. The `parent` field and all other reflection entries MUST stay unchanged.

#### Scenario: Unified metadata registers the Raster field set
- **WHEN** `reachability-metadata.json` is parsed with a Python standard-library JSON read and its `reflection` array is inspected
- **THEN** exactly one entry names `java.awt.image.Raster` with `jniAccessible: true` and `fields` containing exactly the ten `{"name": ...}` objects above, the array grows from 314 to 315 entries, and `resources` stays 4 globs

#### Scenario: Existing reflection entries stay unchanged
- **WHEN** the text `git diff -- desktop/src/main/resources/META-INF/native-image/warsmash/reachability-metadata.json` and a JSON comparison against the pre-change array are inspected
- **THEN** the diff adds only that one entry, all 314 pre-existing entries are byte-for-byte and order-for-order identical, and no `jniAccessible` or `fields` object of an existing AWT entry is rewritten

### Requirement: Configuration gate guards the Raster fields

The 16th configuration gate SHALL extend its `METADATA_MARKERS` and embedded true-red / true-green self-test to cover both the `java.awt.image.Raster` type marker and a field-set marker, atomically with the metadata entry. Its `AUTHORITY_MARKERS`, `BUILD_MARKERS`, `VERSION_MARKERS`, `FROZEN_MARKERS`, `FROZEN_CHECKS`, `GATE_DIMENSIONS` 8 dimensions, `check_all.py` auto-discovery and 16-check count MUST remain unchanged.

#### Scenario: Intact configuration passes the 16th gate
- **WHEN** `python tools/checks/check_native_image_config.py` and `python tools/checks/check_script_conventions.py` run after the atomic metadata and self-test extension
- **THEN** both pass with no English diagnostic, the `inspected` note grows from 157 to 161 items with 27 metadata markers and 29 self-test cases, `GATE_DIMENSIONS` stays 8 dimensions and 16 checks are discovered

#### Scenario: Raster marker removal fails the gate
- **WHEN** the `java.awt.image.Raster` string or the `sampleModelTranslateX` field marker is removed from `reachability-metadata.json`, or the gate's new embedded true-red samples are evaluated, without deleting the gate markers themselves, with the type marker guarding removal of `java.awt.image.Raster`, the field-set sentinel guarding both a `width`-only registration and shrinking of the sentinel itself, and the other nine field names guarded once by the JSON-read scenario (no third marker)
- **THEN** `_metadata_errors` or `_self_test` reports an English diagnostic naming `AWT Raster JNI fields` or `AWT Raster JNI field set` and the suite exits non-zero

### Requirement: Registration stays narrowly scoped

The repair SHALL NOT register unrelated AWT, image or BLP types, and MUST NOT change the other six versioned metadata files. Only `java.awt.image.Raster`, the single type named by `GetFieldID` in the startup log, MAY be added; `DataBuffer`, `ComponentColorModel`, `SampleModel` and `WritableRaster` are callers or neighbours and MUST NOT be registered as JNI field targets.

#### Scenario: Only the unified metadata file changes
- **WHEN** `git diff --numstat` over `desktop/src/main/resources/META-INF/native-image/warsmash/` and `git diff` over the 16th gate are inspected
- **THEN** only `reachability-metadata.json` changes in the metadata directory, `jni-config.json` stays 4 entries, `reflect-config.json` stays 7 entries, and `resource-config.json`, `proxy-config.json`, `native-image.properties` and `README.md` show no diff; the gate diff contains only two markers and two self-test samples

#### Scenario: Unrelated AWT types stay unregistered
- **WHEN** a static `grep` for `java.awt.image.Raster`, `DataBuffer`, `ComponentColorModel`, `WritableRaster` and `sampleModelTranslateX` is run over the versioned metadata directory
- **THEN** every `java.awt.image.Raster` and `sampleModelTranslateX` hit is the single registered entry or the gate marker text, and no new `jniAccessible` entry names `java.awt.image.DataBuffer`, `java.awt.image.ComponentColorModel`, `java.awt.image.SampleModel` or `java.awt.image.WritableRaster`

### Requirement: Build wiring and frozen inventory unchanged

The `graalvmNative` extension SHALL keep the tracing-agent merge and the frozen `--no-fallback` argument with `fallback = false` intact. The frozen inventory MUST remain unchanged, including the `java-hotswap-shape` main spec Purpose, ADR 0002 revision, the existing 15 check scripts and CI steps, `openspec/config.yaml`, H1/H2/H3/H4 and the three-platform native CI jobs.

#### Scenario: Native extension wiring intact
- **WHEN** `git diff -- desktop/build.gradle` and the `BUILD_MARKERS` literals are inspected
- **THEN** the diff is empty, `agent {`, `metadataCopy {`, `mergeWithExisting = true`, `'--no-fallback'`, `fallback = false`, `configurationFileDirectories`, `nativeImageClasspath` and `metadataRepository` are still present, and `desktop:runtime` and `desktop:dist` remain available

#### Scenario: Frozen inventory unchanged
- **WHEN** the frozen inventory is reviewed with `git diff --stat` and the gate's `FROZEN_MARKERS` / `_frozen_diff_errors` true-red self-test samples are evaluated
- **THEN** no frozen file appears in the diff, the 15 existing check scripts, their CI steps and the three-platform native jobs are untouched, the 2000/200 effective-line limits, 20 Hz lockstep determinism, render-thread state ownership and per-file copyright headers stay intact, and weakening a frozen marker yields an English diagnostic naming that frozen item

### Requirement: Closed-world startup resolves Raster.initIDs

A rebuilt helper-free executable SHALL resolve `java.awt.image.Raster.initIDs` on the render thread without `NoSuchFieldError`, observed as `grep -c "NoSuchFieldError: java.awt.image.Raster"` (and optionally `grep -c "NoSuchFieldError"`) outputting `0`, using local 1.27a assets and a temporary ini with forward-slash paths. The HotSpot `desktop:runGame` path MUST NOT regress. The frozen `--no-fallback` argument MUST stay a frozen parameter only.

#### Scenario: Rebuilt native executable loads BLP textures
- **WHEN** the executable is rebuilt with `D:/soft/green/jdk/native_build.bat` and run under `core/assets` with local 1.27a assets and the temporary ini
- **THEN** `grep -c "NoSuchFieldError: java.awt.image.Raster"` (and optionally the generalized `grep -c "NoSuchFieldError"`) outputs `0`, the log shows the OpenGL 3.3 context and a positive BLP/JPEG texture-chain progression after `WarsmashGdxMenuScreen - Loaded` (a new `MdxModel - Wasting memory with conversion from InputStream to buffer in MdxModel` line beyond the single baseline one, or a `Loading TOC file:` / `TOC file loaded` line, rather than the already-present OpenGL 3.3 context line), while any remaining gap stays exposed by closed-world AOT with `fallback = false`, versioned metadata, the 16th gate and the startup smoke rather than by the ineffective frozen `--no-fallback` argument

#### Scenario: HotSpot path shows no regression
- **WHEN** `desktop:runGame` is launched with the same assets and temporary ini under the GraalVM-environment wrapper
- **THEN** BLP/JPEG texture loading behaves as before with no new metadata-related exception, and `grep -c "NoSuchFieldError: java.awt.image.Raster"` (optionally `grep -c "NoSuchFieldError"`) outputs `0`

### Requirement: Acceptance and rollback discipline

The startup smoke SHALL be reported honestly: the parallel legacy viewport blocker MAY still prevent audio and `.w3x` loading and MUST be recorded as a failed branch rather than a pass. `desktop:runtime` (jlink) SHALL remain the default artifact on any failure. Performance thresholds MUST be inherited from the active AOT delta and the authoritative AOT section only, without invented numeric limits.

#### Scenario: Startup metadata failure keeps jlink as default
- **WHEN** the rebuilt-executable smoke log and the versioned observation-notes section are inspected
- **THEN** any remaining startup blocker is named with its real file and line (the `GameUIInflatePart3` viewport2 null), the jlink default-artifact rollback is retained, and no success claim is made for audio or `.w3x` loading without log evidence

#### Scenario: Performance thresholds remain inherited
- **WHEN** the acceptance report and the tasks open-questions section are inspected for `--pgo-instrument` / `--pgo`, frame time and 20 Hz step stability
- **THEN** only measured curves and relative conclusions appear, the wording inherits `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` and the authoritative AOT section, and numeric thresholds are listed as awaiting human decision
