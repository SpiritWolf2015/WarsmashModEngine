# ability-code-dispatch-audit Specification

## Purpose

Defines the auditable foundation for the existing base-`code` ability dispatch, so later changes can replace the
approximate wirings family by family against an objective, reproducible code-status manifest, with native smoke as part
of verification.

## Requirements

### Requirement: A read-only audit subcommand reports code status

`tools/warsmash.py` SHALL expose a read-only `audit-abilities` subcommand producing a manifest keyed by the ability's
base `code`, classifying each entry as `done`, `alias`, `partial` or `todo`. It MUST NOT write repository files or add a
`tools/checks/check_*.py` script.

#### Scenario: Audit produces a manifest without changing the tree

- **WHEN** `python tools/warsmash.py audit-abilities` runs
- **THEN** it reports the counts per status and the unregistered codes, and `git status --short` stays clean
- **AND** the subcommand uses only the Python standard library, invokes external commands in list form, prints English
  diagnostics with Simplified Chinese comments, and leaves the 16-check count and 8 review dimensions unchanged

#### Scenario: Asset rows inherit an implemented base code

- **WHEN** an asset row has no implementation of its own but its `code` is registered
- **THEN** the manifest marks it `alias` rather than `todo`

### Requirement: Existing code dispatch and alias inheritance stay unchanged

`CAbilityData` SHALL expose a read-only view of its registered code definitions for auditing and tests. Adding that view
MUST NOT change `getAbilityType()` or `createAbility()`: lookup still reads `readSLKTag("code")`, resolves the
`CAbilityTypeDefinition` and creates the ability type with the alias and its editor data.

#### Scenario: In-memory editor data still resolves by code

- **WHEN** an in-memory `FixedObjectData` supplies a rawcode whose `code` field names a registered base code
- **THEN** `getAbilityType()` returns the same `CAbilityType` with the same alias, code and level count as before

#### Scenario: An unregistered rawcode still falls back to an empty ability

- **WHEN** a rawcode has no entry in any of the three registration paths
- **THEN** `createAbility()` still returns `CAbilityGenericDoNothing` and no exception is thrown

### Requirement: Native smoke is part of every batch's verification

Each batch of the later ability-precision changes SHALL be verified on the Debian 13 VM with the established full sync,
red/green check and full chain, and SHALL additionally run a native smoke test through
`python3 tools/warsmash.py play --mode native` with a temporary ini pointing at the 1.27a assets. The native binary MUST
be rebuilt when it does not contain the code under test. Results MUST be reported as measurements only, with no numeric
pass threshold and no fabricated conclusion.

#### Scenario: Batch verification records a native smoke result

- **WHEN** a batch is verified
- **THEN** its acceptance record states the native build state, the map-load marker assertion, the screenshot state and the actual playtest log outcome

#### Scenario: Native smoke cannot run

- **WHEN** the graphical environment, assets or native toolchain are unavailable
- **THEN** the batch records the blocker and the exact failed command rather than claiming a pass

### Requirement: Approximate wirings are replaced family by family

The replacement of the existing approximate wirings with full behaviour SHALL proceed in separate changes grouped by
mechanism family (passive/aura/orb, summon/morph/item, channel/wave/area, structure/unit, hero completion and final
alignment). Each such change SHALL be independently validatable with `openspec validate --strict` and independently
archivable, and MUST keep the 20 Hz fixed step, seeded randomness and render-thread state ownership unchanged.

#### Scenario: A family change is validated on its own

- **WHEN** a family change lands
- **THEN** its own spec delta, unit tests and VM verification chain pass before the next family starts
