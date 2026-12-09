# native-image-measured-acceptance Specification

## Purpose

Defines how the JRE-free native artifact's frame time and 20 Hz step stability are accepted using only open-source toolchain capabilities, so that an unreachable profile-guided build parameter cannot block an observable acceptance verdict.

## Requirements

### Requirement: Measured performance comparison

Acceptance SHALL compare the native executable against HotSpot by directly measuring frame times and 20 Hz step stability on the local 1.27a assets with a temporary ini. The comparison SHALL NOT require `--pgo-instrument` / `--pgo` or any profile-guided build step.

#### Scenario: Direct measurement replaces PGO builds
- **WHEN** the acceptance task is executed with the open-source GraalVM Community Edition toolchain
- **THEN** frame time and 20 Hz step stability curves are collected from both the native executable and HotSpot runs, and no `--pgo-instrument` / `--pgo` argument is required for the comparison

#### Scenario: PGO absence is documented rather than worked around
- **WHEN** the acceptance report records which optimization capabilities the toolchain provides
- **THEN** it states that open-source Native Image distributions have no PGO and no ML static profile inference, and that `-O3` is equivalent to `-O2` in GraalVM Community Edition

### Requirement: Honest reporting without numeric thresholds

The acceptance report SHALL contain only measured curves and relative conclusions. It SHALL NOT invent numeric thresholds, SHALL NOT claim a pass without observable output, and SHALL list numeric thresholds as awaiting human decision.

#### Scenario: No fabricated threshold
- **WHEN** the acceptance report and the tasks open-questions section are inspected for frame time and 20 Hz step stability
- **THEN** only measured curves and relative conclusions appear, no numeric pass threshold is asserted, and numeric thresholds are listed as awaiting human decision

#### Scenario: Missing measurements are a failed branch
- **WHEN** a startup blocker prevents entering a representative match so frame time or 20 Hz step stability has no observable output
- **THEN** the report names the blocker with its real file and line, records the branch as failed, and makes no success claim for audio or `.w3x` loading without log evidence

### Requirement: Open-source-only tuning knobs

Performance tuning for the acceptance comparison SHALL use only knobs available in an open-source toolchain: Serial GC heap sizing (`-Xms`, `-Xmn`, `-XX:MaximumHeapSizePercent`, `-H:MaxSurvivorSpaces`) and `-march=native` for homogeneous deployments. No closed-source distribution and no Leyden AOT Cache path SHALL be introduced to pursue peak throughput, which is not a hard acceptance metric.

#### Scenario: Tuning stays within open-source options
- **WHEN** tuning parameters are chosen for the acceptance runs
- **THEN** they are limited to the open-source Serial GC heap and `-march=native` options, and no Oracle GraalVM, G1 GC, GraalNN or Leyden AOT Cache step appears

#### Scenario: Preservation of the optimization argument
- **WHEN** the native build configuration and the 16th gate are inspected
- **THEN** the `'-O3'` argument is retained so the static configuration check still passes, and documentation records it as equivalent to `-O2` on GraalVM Community Edition rather than as a PGO substitute

### Requirement: Frozen gates and build wiring

The change SHALL NOT alter `--no-fallback`, the versioned reachability metadata, the per-platform native CI jobs, the existing 15 check scripts and their CI steps, the 16-check count, the 8 gate dimensions or `check_all.py` auto-discovery. The `java-hotswap-shape` main spec, ADR 0002 revision and H1/H2/H3/H4 remain frozen.

#### Scenario: Configuration gate stays green
- **WHEN** `python tools/check_all.py` and `openspec validate --strict` are run after the wording updates
- **THEN** all 16 checks pass with English diagnostics, the native image configuration gate still finds its authority markers and the `'-O3'` argument, and the check count remains 16

#### Scenario: Frozen files absent from diff
- **WHEN** `git diff` is inspected for the change
- **THEN** no existing 15 check script, CI step, Java source gate, `java-hotswap-shape` main spec or ADR 0002 revision section appears, and the AOT authority section is edited only inside its own subsection

### Requirement: Rollback verdict

`desktop:runtime` (jlink) SHALL remain the default artifact and `desktop:dist` SHALL be preserved unless the measured comparison produces observable output and a relative conclusion no worse than HotSpot. ADR 0003 SHALL remain `proposed` while the license review is incomplete.

#### Scenario: Default artifact unchanged on failure
- **WHEN** the measured comparison has no observable output or shows frame times or 20 Hz step stability worse than HotSpot
- **THEN** `desktop:runtime` remains the default artifact, `desktop:dist` is preserved and the rollback verdict is recorded in the build documentation

#### Scenario: Promotion remains a separate decision
- **WHEN** the measured comparison is reported as acceptable
- **THEN** the report states that switching the default artifact is a separate orchestration or human decision, ADR 0003 stays `proposed`, and no automatic promotion is claimed

### Requirement: Determinism and asset scope preserved

The change SHALL NOT modify simulation semantics, the 20 Hz fixed step, seeded randomness, render-thread state ownership or `Gdx.app.postRunnable()` hand-back. Supported War3 asset versions remain 1.22-1.32.10 with no 1.33+ models and no Lua.

#### Scenario: No simulation or threading change
- **WHEN** the implementation diff is reviewed
- **THEN** it contains only specification, task and documentation text, with no Java source change and no alteration to the 20 Hz fixed step, seeded randomness or render-thread ownership statements

#### Scenario: Asset version scope unchanged
- **WHEN** acceptance runs are prepared with the local 1.27a assets and a temporary ini using forward slashes
- **THEN** the `[DataSources]` external asset reading path and the 1.22-1.32.10 supported version range are unchanged
