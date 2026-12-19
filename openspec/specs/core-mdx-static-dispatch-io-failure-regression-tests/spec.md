# core-mdx-static-dispatch-io-failure-regression-tests Specification

## Purpose

Defines the observable contract for regression-testing the remaining MDX static dispatch, geometry intersection, shader-source assembly and IO-failure wrapping branches in core, with fixed enums, in-memory geometry and in-memory byte buffers, so that coverage growth stays measurable under both denominators without a graphics context, licensed assets, real files or weakening frozen gates.

## Requirements

### Requirement: MDX static dispatch remains assertable

New test sources SHALL drive `FilterMode.layerFilterMode` and `FilterMode.emitterFilterMode` with every declared filter-mode enum value, and SHALL assert the returned OpenGL blend-constant arrays plus the `fromId`, `nameToId`, `nameToFilter` and `toString` outcomes of both enums. Tests MUST NOT require a graphics context or licensed assets, and MUST NOT pass by touching lines without asserting results.

#### Scenario: Filter modes return fixed arrays

- **WHEN** every declared layer and emitter filter mode is supplied to the dispatch methods
- **THEN** the returned blend-constant arrays, enum conversions and token strings are asserted against fixed expected values

### Requirement: Geometry intersection remains assertable

New test sources SHALL drive `IntersectableBox` and `IntersectableSphere` with in-memory rays, vectors and `MdxNode` matrices, and SHALL assert hit and miss results together with intersection coordinates. Tests MUST NOT require a graphics context, a window or licensed assets.

#### Scenario: Rays hit or miss declared shapes

- **WHEN** fixed rays are supplied to box and sphere intersectables with identity node matrices
- **THEN** boolean hit results and intersection coordinates are asserted against fixed expected values

### Requirement: Shader-source assembly remains assertable

New test sources SHALL call the public shader assembly methods and static fields of `MdxShaders`, and SHALL assert declared GLSL fragments in the assembled sources. Tests MUST NOT compile shaders or require an OpenGL context.

#### Scenario: Assembled sources keep declared fragments

- **WHEN** the shader assembly methods are invoked
- **THEN** the returned sources and static fields are asserted to contain fixed GLSL fragments and to exceed a fixed length

### Requirement: IO-failure wrapping remains assertable

New test sources SHALL drive `DataTable` stream and file entry points with a named failing `InputStream` and non-existent files, and SHALL assert the wrapped `IOException` causes and the `inheritFrom` delegation. New test sources SHALL also drive `Compression` combination-mask sectors with fixed buffers and assert English failure reasons. Tests MUST NOT require real files or licensed assets.

#### Scenario: IO and mask failures report fixed reasons

- **WHEN** failing streams, missing files and fixed compression-mask sectors are supplied
- **THEN** wrapped `IOException` causes, delegated clone results and exception messages with assertable English reasons are checked against fixed expected values

### Requirement: Coverage growth is reported under both denominators without claiming adequacy

The change SHALL report measured line and branch counts under both the full denominator and the generated-source-free denominator, and SHALL report only measured values and relative conclusions. Raising any versioned coverage minimum MUST wait for explicit human approval and MUST NOT be presented as evidence that overall coverage is adequate.

#### Scenario: Both denominators are measured after the tests land

- **WHEN** the coverage command runs with and without the generated-source diagnostic view
- **THEN** both results are recorded with their covered/total counts and the core module's counts are reported separately, stating that the denominator stays at six modules

#### Scenario: Minimum stays put until approval

- **WHEN** no explicit approval for a threshold change is given
- **THEN** the versioned constants keep their values, the core minimum stays at 8.8, and the gate passing is not reported as coverage being adequate

### Requirement: Frozen gates and deterministic behavior stay unchanged

The change MUST NOT change CI run steps, the frozen 16-check count, 8 review dimensions, frozen gate scripts, AOT authority text or dependency version lines. New test sources SHALL satisfy the hot-swap-compatible Java 25 syntax subset, H1/H2/H3/H4, the 2000/200 effective-line limits and the incremental format ratchet. The 20 Hz fixed step, seeded randomness and render-thread state ownership MUST stay unchanged.

#### Scenario: Source and repository gates pass

- **WHEN** the repository check suite, the incremental format ratchet and the full build run
- **THEN** all report zero issues, the check summary still reports 16 checks, and the full build succeeds

#### Scenario: Changed-line denominator remains unaffected

- **WHEN** `git diff --stat` and the coverage command are inspected
- **THEN** no file under `tools/checks/`, `.github/workflows/` or the frozen specification set carries a diff, and the changed-line gate reports the same SKIP or pass state as before the tests were added because its denominator covers only production sources
