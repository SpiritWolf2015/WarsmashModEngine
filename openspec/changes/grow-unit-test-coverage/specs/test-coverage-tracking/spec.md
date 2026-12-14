# Spec Delta

## MODIFIED Requirements

### Requirement: A ratchet-style gate blocks coverage regressions

A coverage gate SHALL fail with an English diagnostic when a module's line coverage or the aggregate line coverage falls below a versioned minimum. The minimum MUST stay at or below the most recently measured baseline and MUST NOT be presented as evidence of improved coverage. Raising the minimum MUST wait for explicit human approval and MUST be applied consistently across the build configuration, the ops script and the documentation, with a fresh measurement recorded.

#### Scenario: Current baseline passes the gate

- **WHEN** the gate runs against the current test suite whose aggregate line coverage was measured at 5.01% after the regression tests were added
- **THEN** the gate passes, reports the measured value, and does not claim coverage improvement

#### Scenario: Injected regression fails the gate

- **WHEN** the versioned minimum is temporarily raised above the measured value and the gate is rerun
- **THEN** the gate exits non-zero with an English diagnostic naming the failing module or aggregate counter, and restoring the minimum returns the gate to green

#### Scenario: Approved raise stays below the measured baseline

- **WHEN** a conservative minimum below the freshly measured baseline is raised after explicit human approval
- **THEN** the build configuration, ops script constant and documentation carry the same value, the coverage command is rerun with a recorded measurement, and the threshold change is not presented as quality evidence without that measurement
