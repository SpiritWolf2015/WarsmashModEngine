# native-image-libgdx-metadata Specification

## Purpose

Defines how closed-world Native Image builds obtain LibGDX, LWJGL and AWT reflection coverage without a third-party GraalVM Feature, so that a JRE-free executable remains reproducible, auditable and verifiable as the graphics stack evolves.

## Requirements

### Requirement: Helper Feature exclusion

The native image build MUST NOT depend on a third-party Feature that calls Native Image internal APIs removed in GraalVM 25. The `gdx-svmhelper` dependency, its `svmHelperVersion` constant and its `svm` exclusion comment SHALL NOT appear in the build files or in the version markers of the configuration gate.

#### Scenario: Helper-free build
- **WHEN** `./gradlew nativeCompile` runs with GraalVM 25 and a matching C toolchain
- **THEN** the build completes without `FeatureImpl$FeatureAccessImpl.findAnnotatedClasses` resolution errors or `NoSuchMethodError`

#### Scenario: Helper reintroduced
- **WHEN** the helper dependency, its version constant or its exclusion comment is reintroduced
- **THEN** the configuration gate fails with an English diagnostic naming the forbidden helper marker

### Requirement: Tracing agent coverage

Reflection, JNI, resource, ServiceLoader and dynamic proxy targets used at runtime SHALL be collected with the tracing agent over menu, map loading, networking and save paths, and the collected configuration SHALL be merged through `config-merge-dir` into versioned native-image configuration rather than registered by a build-time Feature.

#### Scenario: Traced configuration complete
- **WHEN** the agent has run over all four representative paths and the merged configuration is used
- **THEN** the executable resolves its LibGDX, LWJGL and AWT targets at startup without a JRE

#### Scenario: Coverage path missing
- **WHEN** a representative path or the merge wiring is removed from the build configuration
- **THEN** the configuration gate fails with an English diagnostic naming the missing coverage item

### Requirement: Reachability metadata repository

The native build SHALL enable the reachability metadata repository at a pinned stable version verified against release metadata (`1.0.24` at specification time) for library-internal metadata. Project-owned types, custom SPI providers, JNI entry points and proxy targets SHALL remain declared in versioned local configuration.

#### Scenario: Repository version pinned
- **WHEN** a developer inspects the native build version lines
- **THEN** the metadata repository version is verified against release metadata as a stable release compatible with GraalVM 25 and is recorded as a version marker

#### Scenario: Repository version weakened
- **WHEN** the repository version marker is removed or pinned to an incompatible older line
- **THEN** the configuration gate fails with an English diagnostic naming the missing version line

### Requirement: AWT and graphics metadata entries

Versioned native-image configuration SHALL include the AWT Toolkit JNI and reflection entries, LibGDX internal reflection targets, LWJGL JNI entries, icon and logging resources, `META-INF/services` providers, Gson-registered types and platform native library patterns needed at startup.

#### Scenario: AWT Toolkit resolved
- **WHEN** the helper-free executable reaches `DesktopLauncher.main` on a machine without a JRE
- **THEN** `java.awt.Toolkit.getDefaultToolkit()` resolves without `NoSuchMethodError` and startup continues

#### Scenario: Metadata entry removed
- **WHEN** an AWT, LibGDX or LWJGL metadata entry is removed from the versioned configuration
- **THEN** the configuration gate fails with an English diagnostic naming the missing entry

### Requirement: Version marker consistency

The 16th configuration gate SHALL NOT require a `svmHelperVersion` marker, SHALL retain the remaining version lines, and SHALL keep its embedded self-test proving that intact configuration passes and weakened configuration fails. The number of checks MUST remain 16 and `check_all.py` auto-discovery SHALL remain unchanged.

#### Scenario: Consistent repository
- **WHEN** the build files, version markers, metadata and authoritative text agree on the helper-free strategy
- **THEN** the gate passes and reports its inspected item count with 16 checks discovered

#### Scenario: Weakened version marker set
- **WHEN** a remaining version line is removed while the self-test still expects intact configuration
- **THEN** the gate fails with an English diagnostic naming the missing version line and the suite exits non-zero

### Requirement: Closed-world smoke acceptance

The helper-free executable SHALL retain the frozen `--no-fallback` argument and `fallback = false`, and SHALL be accepted only after it starts without a JRE, creates an OpenGL 3.3 context, plays audio and loads a `.w3x` map using local 1.27a assets and a temporary ini. Existing jlink and fat jar artifacts SHALL remain available as rollback artifacts.

#### Scenario: Smoke test passes
- **WHEN** the executable runs with local 1.27a assets and a temporary ini using forward-slash paths
- **THEN** it launches, renders, plays audio and loads the map with no AWT, LibGDX or LWJGL metadata error

#### Scenario: Startup metadata failure
- **WHEN** the smoke test fails on an unresolved reflection or JNI target
- **THEN** the executable is not accepted and the jlink image remains the default artifact

#### Scenario: Deprecated flag does not mask gaps
- **WHEN** the frozen `--no-fallback` argument is present but a reachability target is missing
- **THEN** closed-world AOT with `fallback = false`, the versioned metadata gate and the startup smoke still surface the missing target

### Requirement: Authority text and frozen constraints

The authoritative AOT section, license table, ADR decision, project context and the artifacts of the in-progress AOT change SHALL describe the helper-free metadata strategy. The `java-hotswap-shape` main spec Purpose, ADR 0002 revision, the existing 15 check scripts and their CI steps, H1/H2/H3/H4, 20 Hz lockstep determinism, render-thread state ownership and per-file copyright headers MUST remain unchanged.

#### Scenario: Consistent authority text
- **WHEN** the configuration gate inspects the authoritative text and its references
- **THEN** it passes with the helper-free dependency line and the tracing-agent metadata line both present

#### Scenario: Frozen constraint changed
- **WHEN** a frozen check script, the hot-swap spec Purpose or the ADR 0002 revision is modified
- **THEN** the configuration gate fails with an English diagnostic naming the frozen item
