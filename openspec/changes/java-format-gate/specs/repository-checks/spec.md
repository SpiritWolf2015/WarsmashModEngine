# Spec Delta

## MODIFIED Requirements

### Requirement: Local repository check suite

The repository SHALL provide a locally runnable check entry point covering ini configuration, protocol definitions, documentation links, source copyright headers, encoding baseline, check script conventions, comment language over all hand-written sources, Java source format, commit messages, OpenSpec artifact validation, Java hot-swap shape, and Java source size. Each check MUST report PASS, FAIL, or SKIP with English diagnostics, and the suite MUST exit non-zero on any failure.

#### Scenario: Clean repository
- **WHEN** a maintainer runs the check entry point on a clean checkout
- **THEN** every check passes and a summary is printed

#### Scenario: Injected defect
- **WHEN** a broken documentation link, malformed ini entry, or missing copyright header is introduced
- **THEN** the corresponding check fails and the suite exits non-zero

#### Scenario: New convention defect
- **WHEN** a tracked text file gains a BOM or a check script prints a Chinese diagnostic
- **THEN** the corresponding convention check fails and names the file

#### Scenario: Conditional check skipped
- **WHEN** a check has no applicable input, such as no `.proto` files or no commit base
- **THEN** it reports SKIP and the suite does not fail

#### Scenario: Custom root
- **WHEN** the entry point runs with an explicit repository root argument
- **THEN** it evaluates that root and produces the same result as running from the default root

#### Scenario: Java source defect
- **WHEN** a Java file gains a lambda, nested type, switch, or exceeds the effective-line limits
- **THEN** the corresponding Java check fails and names the file

#### Scenario: Full-scan coverage
- **WHEN** the entry point runs on a checkout whose Java sources are unchanged relative to the base branch
- **THEN** the Java shape and size checks still evaluate every Java file

#### Scenario: Comment language full scan
- **WHEN** the comment language check runs on a checkout with any hand-written Java file containing an English comment
- **THEN** it reports every offending file and line without using an allowlist

#### Scenario: Comment language self-test
- **WHEN** the check entry point runs the comment language check
- **THEN** its self-test covers English comments, Chinese comments, license header exemption, generated source exclusion, Javadoc tag lines, symbol lines, and string literals

#### Scenario: Comment language on both platforms
- **WHEN** the check suite runs on a Linux runner and a Windows runner
- **THEN** the comment language check produces the same result on both

#### Scenario: Java format defect in changed file
- **WHEN** a Java file changed relative to the base gains space indentation, trailing whitespace, or a wildcard import
- **THEN** the format check fails with an English diagnostic naming the file and line

#### Scenario: Java format baseline unchanged
- **WHEN** no handwritten Java file changed relative to the base branch
- **THEN** the format check reports SKIP and the suite does not fail
