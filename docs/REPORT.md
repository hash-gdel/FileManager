# FileManager - Software Engineering Project Report

## 1. Introduction

FileManager is an existing Java desktop application for managing
local files and directories.

The objective of this project was to improve its software quality
without changing its main purpose. The work focused on maintainability,
modularity, reliability, testability and automated software delivery.

## 2. Initial Assessment

The initial code analysis identified several problems:

- Duplicated code.
- Large classes with multiple responsibilities.
- Long and complex methods.
- Direct dependencies on database implementations.
- Insufficient encapsulation of mutable state.
- Inconsistent error handling.
- Insufficient automated testing.

CK metrics and manual source code inspection were used to identify
and prioritize refactoring opportunities.

## 3. Refactoring Approach

Changes were introduced progressively through focused Git branches
and pull requests.

Automated tests and build verification were used to reduce the
risk of regressions.

The main refactorings included:

- Extracting duplicated logic into reusable methods.
- Removing unnecessary code.
- Improving naming and readability.
- Decomposing large methods and controllers.
- Protecting internal collections from external modification.
- Improving filesystem operation safety.
- Separating tag and favourite management from persistence.
- Introducing repository interfaces and dependency injection.
- Improving model interfaces and event communication.

## 4. Software Engineering Principles

### SOLID

| Principle | Application |
|---|---|
| SRP | Separation of tag, favourite, color generation and controller responsibilities. |
| OCP | Persistence implementations can be replaced without modifying application services. |
| LSP | Behavioral tests verify selected model and repository contracts. |
| ISP | Focused repository interfaces and simplified model contracts. |
| DIP | Services depend on injected repository abstractions. |

DRY, KISS, YAGNI, information hiding and defensive programming
were also applied throughout the refactoring.

### Design Patterns

| Pattern | Application |
|---|---|
| Repository | Separation of persistence and application logic. |
| Facade | Unified access to database-related services through DatabasesUtil. |
| Observer | Communication through property-change notifications. |
| MVC | Separation of models, views and controllers. |

The Repository pattern was introduced during refactoring.
The existing Facade, Observer and MVC structures were improved.

## 5. Architecture and UML

The refactored architecture separates graphical interaction,
application logic and persistence responsibilities more clearly.

![Application architecture](uml/application-architecture.svg)

The architectural documentation includes class, component
and sequence diagrams.

The persistence diagrams illustrate the structural changes
introduced during refactoring.

![Persistence before](uml/persistence-before.svg)

![Persistence after](uml/persistence-after.svg)

Additional diagrams and their PlantUML sources are available
in the UML documentation directory.

## 6. Software Testing

Unit and integration tests were introduced for file operations,
application services, models, controllers and SQLite persistence.

Temporary directories and databases are used to isolate tests
from actual user data.

Test-driven development was applied to selected changes.
For example, a regression test was introduced for shortcut removal
before correcting the synchronization of the in-memory state.

JaCoCo was integrated into the Maven verification lifecycle.

### Coverage Results

| Metric | Before | After |
|---|---:|---:|
| Instruction coverage | 34.94% | 38.07% |
| Line coverage | 39.23% | 42.88% |
| Branch coverage | 19.39% | 24.38% |
| Method coverage | 41.70% | 47.17% |
| Complexity coverage | 31.49% | 37.02% |

These measurements compare the application before and after
the dedicated coverage improvement phase.

Graphical components remain included in the measurements.

## 7. Continuous Integration and Delivery

GitHub Actions automatically builds and tests the application
when changes are pushed to master or submitted through pull requests.

The CI workflow contains two independent jobs:

- Standard Maven build and testing.
- Docker-based build and testing.

JUnit reports, JaCoCo coverage reports and executable JAR files
are generated automatically.

The release workflow publishes an executable JAR and its SHA-256
checksum after successful verification.

Both CI jobs and the release workflow were successfully executed.

Two clean builds in the same local environment also produced
identical executable JAR files.

## 8. Containerization

Docker provides an isolated build environment using Maven 3.9.11
and Eclipse Temurin JDK 21.

It supports compilation, automated testing, packaging and coverage
reporting without requiring local Java or Maven installations.

The graphical application runs directly on the host operating system.

A REST API was not introduced because FileManager is a local desktop
application and does not require network-based communication between
its components. Adding an API without such a requirement would
introduce unnecessary complexity.

## 9. Quantitative Results

CK was used to compare the final implementation with the
recorded refactoring baseline.

| Metric | Baseline | Final |
|---|---:|---:|
| DatabasesUtil LOC | 338 | 95 |
| DatabasesUtil WMC | 63 | 28 |
| DatabasesUtil LCOM | 311 | 29 |
| ExplorerController LOC | 660 | 598 |
| Mean cyclomatic complexity | 1.7395 | 1.6523 |
| Maximum cyclomatic complexity | 20 | 11 |
| Records with LOC >= 100 | 2 | 1 |
| Total WMC | 661 | 727 |
| Java source files | 33 | 42 |

DatabasesUtil was significantly reduced in size and complexity
through the extraction of specialized services and repositories.

Maximum method complexity decreased by 45%.

The increase in source files and total WMC reflects the introduction
of additional abstractions, methods and safety checks.

Not every metric improved. The results must therefore be interpreted
together with the architectural changes.

The baseline was recorded after the initial file-operation
improvements and does not represent the untouched upstream project.

## 10. Limitations and Future Improvements

- Further decomposition of large graphical components.
- More automated tests for graphical interactions.
- Improved persistence transaction management.
- Improved propagation of database operation failures.
- Further reduction of shared static dependencies.

The current implementation addresses selected SOLID violations
but does not establish complete compliance throughout the application.

## 11. Conclusion

The project improved the structure, testability and reliability
of an existing Java application through progressive refactoring.

The changes were supported by automated tests, quantitative code
analysis, UML documentation, continuous integration, continuous
delivery and Docker-based verification.

The results demonstrate improvements in targeted components
while identifying areas that still require further work.

## References

- [Original FileManager project](https://github.com/alessio-vivaldelli/FileManager)
- [Refactored repository](https://github.com/hash-gdel/FileManager)
- [Detailed refactoring documentation](REFACTORING.md)
- [Baseline assessment](metrics/baseline/BASELINE.md)
- [Final code quality assessment](metrics/final/FINAL.md)
- [UML documentation](uml/README.md)
- [Docker documentation](DOCKER.md)
- [Successful CI execution](https://github.com/hash-gdel/FileManager/actions/runs/47517319658)
- [Successful release execution](https://github.com/hash-gdel/FileManager/actions/runs/47511295866)
