# Spec Delta

## ADDED Requirements

### Requirement: Hot-swap motivation retired under AOT

For the JRE-free native artifact, the repository SHALL explicitly treat JVM hot-update, JVMTI, `java.lang.instrument`, attach-based diagnostics, javaagent APM and class redefinition as unavailable. H1/H2/H3/H4 and the 2000/200 effective-line limits SHALL remain hard gates, with their rationale restated as deterministic and closed-world static-analysis friendly structure rather than method-body retransform compatibility.

#### Scenario: Hot-update expected on a native artifact
- **WHEN** an operator attempts runtime class redefinition or an attach-based diagnostic on the native executable
- **THEN** the capability is documented as unavailable and the operator is directed to a full rebuild and redeploy

#### Scenario: Shape gates on AOT sources
- **WHEN** Java sources are compiled into the native image
- **THEN** H1/H2/H3/H4 and the effective-line limits still fail the build on any violation

#### Scenario: Rationale restated
- **WHEN** the authoritative hot-swap shape text is revised for the native artifact
- **THEN** it states the loss of retransform capability while preserving the shape rules and their new static-analysis rationale
