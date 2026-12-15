# Spec Delta

## ADDED Requirements

### Requirement: Coverage command reports a handwritten-source view

The unified dev/ops script SHALL offer a diagnostic view of coverage that excludes generated sources, printing English per-module and aggregate covered/total line and branch counts for handwritten sources alongside the existing full-denominator numbers. ANTLR, JFlex/Bison and protoc outputs MUST be excluded by their sourcefile entries in the XML reports, and the versioned ratchet gate MUST keep using the full denominator.

#### Scenario: Generated sources are excluded from the diagnostic view

- **WHEN** the coverage command runs with the handwritten-source view enabled
- **THEN** it prints English per-module and aggregate line/branch counts that exclude ANTLR, JFlex/Bison and protoc generated sourcefiles, and the numbers are reproducible from the same XML reports

#### Scenario: Versioned gate is unaffected

- **WHEN** the handwritten-source view is produced
- **THEN** the existing full-denominator summary, the aggregate minimum check and the verification chain result are unchanged and no threshold constant is rewritten
