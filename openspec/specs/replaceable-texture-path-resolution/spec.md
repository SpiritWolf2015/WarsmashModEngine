# replaceable-texture-path-resolution Specification

## Purpose

Defines the observable contract for resolving replaceable texture, shadow and model resources across supported War3 asset versions, and for reporting optional missing resources without flooding the log.

## Requirements

### Requirement: Version-aware replaceable resource path resolution

The engine SHALL resolve replaceable texture, shadow and model paths against the configured data sources, using BLP paths for 1.22-1.28 MPQ assets and DDS paths for 1.32+ assets. It SHALL NOT synthesize HD-style names such as `<name>_diffuse.dds`, `<name>_normal.dds`, `<name>_orm.dds` or an empty `_.mdx` model path when those names do not exist in the configured data sources. Path separator handling MUST work for both `\` and `/` forms on every supported host platform.

#### Scenario: 1.27a MPQ assets resolve replaceable textures

- **WHEN** a map is loaded with 1.27a MPQ data sources and an MDX model requests a replaceable texture or a unit shadow
- **THEN** the resolved path exists in the data sources as a BLP resource, no `_diffuse.dds` / `_normal.dds` / `_orm.dds` variant is requested, and `Attempting to load non-existant file:` is not emitted for that path

#### Scenario: 1.32.10 DDS assets keep their HD paths

- **WHEN** the same model is loaded with 1.32.10 DDS/CASC data sources
- **THEN** the DDS variant is still selected when present, the existing HD fragment shader path stays intact, and no BLP-only fallback is forced

#### Scenario: Separator normalization on Linux

- **WHEN** a path built with `\` separators is looked up in a folder or MPQ data source on Linux
- **THEN** the lookup succeeds for a resource that exists with either separator form, and an unrelated missing resource does not throw

### Requirement: Bounded diagnostics for optional missing resources

Missing optional resources SHALL NOT produce one error-level line per occurrence. The engine SHALL report a bounded, deduplicated diagnostic (English text) for such resources and continue loading, while genuinely required resources keep their existing failure behavior.

#### Scenario: Repeated missing optional resource

- **WHEN** the same optional texture path fails to resolve repeatedly during one session
- **THEN** the diagnostic appears at most once per path, loading continues, the map scene still renders, and no exception propagates from the loader

#### Scenario: Log volume under a full map load

- **WHEN** a full `LostTemple.w3x` load completes on 1.27a assets
- **THEN** the run log contains no `Attempting to load non-existant file: ReplaceableTextures\LordaeronTree\LordaeronSnowTree_*.dds` lines and no `Attempting to load non-existant file: _.mdx` lines
