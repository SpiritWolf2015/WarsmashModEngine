# split-part-field-contract Specification

## Purpose
Defines the observable contract for mechanically split part classes: every construction context field MUST be supplied by a constructor parameter or explicitly compensated by the caller, and a repository-wide source-level regression test MUST block uncompensated constructor self-assignments and field shadowing.

## Requirements

### Requirement: Split part fields receive their construction context

Every public field of a mechanically split part class MUST either be assigned from a same-named constructor parameter or be explicitly assigned by the caller or by the part's `run()` before its first read. A constructor statement of the form `this.X = X;` where `X` is not a constructor parameter SHALL NOT be the only assignment to that field.

#### Scenario: Full-repository scan finds no uncompensated self-assignment

- **WHEN** `core/src` is recursively scanned for part classes and each field declared in a constructor body as `this.X = X;` with a non-parameter `X` is cross-checked against assignments in the caller and in `run()`
- **THEN** the count of uncompensated fields is `0`, and the 18 residual cases reported after the previous quality change are all either removed or covered by an explicit assignment

#### Scenario: Frame inflation still receives viewport and decorate-file context

- **WHEN** the FDF frame inflation call sites are inspected and a popup-menu or text-area inflation branch is exercised on HotSpot
- **THEN** the viewport and decorate-file-name fields used by those branches hold the caller's values instead of null or default, `GameUI.inflate` still returns a non-null `UIFrame`, and no `NullPointerException` from frame inflation appears in the menu startup log

#### Scenario: Melee UI state fields are computed before use

- **WHEN** the melee UI update part runs with a mouse position near the viewport edge
- **THEN** its edge-scroll directions, base mouse coordinates, message fade duration and building pathing preview key hold non-default values derived from the already-supplied mouse, viewport and outer UI state, and no division by zero or null-key lookup occurs in the update path

### Requirement: A repository-wide contract test blocks the defect pattern

The regression test MUST scan every `*Part*.java` under `core/src` rather than a whitelist of critical parts. It SHALL fail on any uncompensated constructor self-assignment and on any local variable in `run()` that shadows a public field of the same part class. It MUST also assert, by reflection, the frame-parameter fields and constructor parameter counts of the parts repaired by this change.

#### Scenario: Contract test covers the whole part inventory

- **WHEN** `SplitPartContractTest` runs under `./gradlew core:test`
- **THEN** it reports the scanned part-class count is greater than 100, asserts `0` uncompensated self-assignments and `0` shadowed fields across the whole inventory, and its critical-part name list is empty or used only as diagnostic metadata rather than as a coverage limit

#### Scenario: Injected defect is detected

- **WHEN** a temporary part class with a constructor self-assignment and no compensating assignment is added under `core/src` and `./gradlew core:test` is run
- **THEN** `SplitPartContractTest` fails with an English diagnostic naming that file and field, and removing the temporary class restores a green test run

### Requirement: Frozen repository constraints stay unchanged

The repair MUST NOT add a `tools/checks/check_*.py` script, MUST NOT change `tools/check_all.py` auto-discovery, MUST NOT change CI steps or the frozen 16-check count and 8 review dimensions, and MUST NOT change the existing `fdf-frame-inflation` main-spec requirement that inflate-part classes stay untouched. Native-image metadata, jlink and fat jar fallback artifacts and dependency versions stay unchanged.

#### Scenario: Gate inventory and frozen markers unchanged

- **WHEN** `python tools/check_all.py`, `python tools/checks/check_native_image_config.py` and `git diff --stat` are inspected
- **THEN** the summary still reports `16 checks`, the native image configuration gate still reports its frozen markers and 8 dimensions, and no file under `tools/checks/`, `.github/workflows/` or `openspec/specs/fdf-frame-inflation/` carries a diff

### Requirement: Hot-swap source shape and 20 Hz determinism preserved

The repair MUST remain within the hot-swap-compatible Java 25 syntax subset and frozen H1/H2/H3/H4 shape, with no switch, lambda, method reference, nested or anonymous type, record, sealed type or module import. It MUST stay within the 2000/200 effective-line limits and MUST NOT change 20 Hz lockstep determinism, render-thread ownership, seeded randomness, supported asset versions or per-file copyright headers.

#### Scenario: Source gates and format ratchet pass

- **WHEN** `python tools/checks/check_java_hotswap_shape.py`, `check_java_size.py`, `check_java_format.py --base origin/main`, `check_comment_language.py` and `./gradlew build` are run
- **THEN** all gates report `0` issues, every changed handwritten Java file passes the incremental ratchet, and the full build succeeds with all module tests green

#### Scenario: Dual-path playthrough stays stable

- **WHEN** the 1.27a `LostTemple.w3x` is loaded on both the HotSpot path and the native binary and the default worker-harvest plus town-hall training sequence is driven
- **THEN** neither log contains `Exception in thread`, `JassException` or `NullPointerException`, `WarsmashGdxMapScreen - Loaded` appears, and the HUD gold increases from its starting value while workers move with non-uniform facing
