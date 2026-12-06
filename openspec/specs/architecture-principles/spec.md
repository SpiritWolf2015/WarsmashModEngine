# architecture-principles Specification

## Purpose

Requires agent-authored code and change reviews to follow the SOLID design principles, with those principles injected into OpenSpec artifacts, repository guidance, and contributor documentation as a checkable checklist.

## Requirements

### Requirement: Design principles for authored code

New and modified Java code SHALL follow the Single Responsibility, Open/Closed, Liskov Substitution, Dependency Inversion, Interface Segregation, Law of Demeter, and Composite/Aggregate Reuse principles. When principles conflict, correctness SHALL take precedence over readability, which SHALL take precedence over abstraction for its own sake; project-level constraints SHALL NOT be relaxed by invoking a principle.

#### Scenario: Agent authors a change

- **WHEN** an agent generates planning artifacts or implementation code for this repository
- **THEN** the project context and artifact rules it receives state the principles and require the design artifact to include a per-principle compliance statement

#### Scenario: Intentional deviation

- **WHEN** a change intentionally deviates from a principle
- **THEN** the deviation and its reason are stated explicitly in the change artifacts rather than silently absorbed

### Requirement: Principles checklist for review

The repository guidance and contributor documentation SHALL define a per-principle review checklist, and the OpenSpec artifact rules SHALL require proposals and designs to state which principles the change touches.

#### Scenario: Contributor consults the docs

- **WHEN** a contributor consults the development documentation before submitting a change
- **THEN** the documented checklist names each principle and its violation signals

#### Scenario: Missing compliance statement

- **WHEN** a design artifact omits the principles compliance statement
- **THEN** review flags the omission against the documented checklist

### Requirement: Principles do not override hard gates

The principles SHALL complement, not replace, the executable Java source gates. A design justified by a principle SHALL still pass the hot-swap shape and source-size checks, and SHALL preserve deterministic lockstep simulation behavior and per-file copyright headers.

#### Scenario: Principle-compliant but non-compliant shape

- **WHEN** a change satisfies a design principle but introduces a lambda, nested type, switch, or oversized class
- **THEN** the check suite still fails on the shape or size gate

#### Scenario: Simulation code edited

- **WHEN** a change rewrites simulation, ability, pathfinding, or JASS code to satisfy a principle
- **THEN** the 20 Hz fixed step, seeded randomness, render-thread state ownership, and copyright headers remain unchanged
