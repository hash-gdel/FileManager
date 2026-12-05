# FileManager

[![Continuous Integration](https://github.com/hash-gdel/FileManager/actions/workflows/ci.yml/badge.svg)](https://github.com/hash-gdel/FileManager/actions/workflows/ci.yml)

A Java desktop file manager refactored as part of a Software
Engineering course project.

The objective is to improve the maintainability, modularity,
testability and reliability of an existing application while
preserving its main functionality.

## Overview

FileManager provides a graphical interface for browsing and
managing local files and directories. It uses Java Swing,
FlatLaf and SQLite.

![FileManager](Screenshot/new-theme.png)

## Features

- File and directory navigation.
- File and directory tagging.
- Favourites and shortcuts.
- Drag-and-drop file operations.
- Multiple file selection.
- Glob pattern searching.
- Multiple tabs.
- Cloud directory shortcuts.

## Refactoring Improvements

- Removal of duplicated and unused code.
- Improved naming and method decomposition.
- Encapsulation of mutable application state.
- Safer filesystem operations and error handling.
- Separation of database and application responsibilities.
- Introduction of repository interfaces and dependency injection.
- Decomposition of large controllers.
- Improvement of model interface contracts.
- Automated unit and integration testing.
- Code coverage reporting.
- Continuous integration and delivery.
- Docker-based build and test verification.
- UML and architectural documentation.

## Architecture

The application follows an MVC-based desktop architecture with
dedicated application services and persistence abstractions.

![Application architecture](docs/uml/application-architecture.svg)

The main patterns used are:

- Model-View-Controller.
- Observer.
- Facade.
- Repository.

## Technologies

| Technology | Purpose |
|---|---|
| Java | Application implementation |
| Swing | Graphical user interface |
| FlatLaf | Look and feel |
| SQLite | Local persistence |
| Maven | Build and dependency management |
| JUnit | Automated testing |
| JaCoCo | Code coverage |
| CK | Structural code metrics |
| PlantUML | UML documentation |
| GitHub Actions | CI/CD |
| Docker | Isolated build and testing |

## Installation

### Prerequisites

- JDK 21 recommended.
- Maven 3.9 or compatible version.
- A graphical desktop environment.

The application is compiled for Java 20 and verified using
JDK 21. Application dependencies are managed through Maven.

### Build from Source

```sh
git clone https://github.com/hash-gdel/FileManager.git
cd FileManager
mvn -B clean verify
```

### Run the Application

```sh
java -jar target/FileManager-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### Download a Release

Executable JAR files are available from the
[GitHub Releases page](https://github.com/hash-gdel/FileManager/releases).

After downloading FileManager.jar:

```sh
java -jar FileManager.jar
```

A SHA-256 checksum is provided with the release artifact.

## Testing

Run the automated test suite:

```sh
mvn test
```

Run the complete verification lifecycle:

```sh
mvn -B clean verify
```

Test reports are generated in:

    target/surefire-reports/

The JaCoCo HTML coverage report is generated at:

    target/site/jacoco/index.html

## Docker

Docker provides an alternative build environment without requiring
a local Java or Maven installation.

```sh
docker build -t filemanager-build:1.0 .
docker run --rm filemanager-build:1.0
```

Docker is used for compilation, automated testing and packaging.
The graphical application runs directly on the host operating system.

See [Docker documentation](docs/DOCKER.md) for artifact extraction
and additional instructions.

## Continuous Integration and Delivery

GitHub Actions verifies the application through two independent
build jobs:

- Standard Maven build and testing.
- Docker-based build and testing.

The release workflow builds and publishes the executable JAR
and its SHA-256 checksum when a GitHub release is published.

## Code Quality Results

The final CK measurements were compared with the recorded
refactoring baseline.

| Metric | Baseline | Final |
|---|---:|---:|
| DatabasesUtil LOC | 338 | 95 |
| DatabasesUtil WMC | 63 | 28 |
| ExplorerController LOC | 660 | 598 |
| Maximum method cyclomatic complexity | 20 | 11 |
| Mean method cyclomatic complexity | 1.7395 | 1.6523 |
| Method and constructor records with LOC >= 100 | 2 | 1 |

The results demonstrate improvements in targeted components.
Not every metric decreased, as additional abstractions and
safety checks introduced new code and dependencies.

The baseline was recorded after the initial file-operation
improvements and does not represent the untouched upstream project.

## Documentation

| Document | Description |
|---|---|
| [Project Report](docs/REPORT.md) | Summary of the assignment and results |
| [Refactoring Report](docs/REFACTORING.md) | Changes and engineering principles |
| [Baseline Metrics](docs/metrics/baseline/BASELINE.md) | Initial structural assessment |
| [Final Quality Assessment](docs/metrics/final/FINAL.md) | Comparative measurements and limitations |
| [UML Documentation](docs/uml/README.md) | Class, component and sequence diagrams |
| [Docker Documentation](docs/DOCKER.md) | Containerized build and testing |

## Project Structure

    FileManager/
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   └── resources/
    │   └── test/
    │       └── java/
    ├── docs/
    │   ├── metrics/
    │   ├── uml/
    │   ├── DOCKER.md
    │   └── REFACTORING.md
    ├── .github/
    │   └── workflows/
    ├── Dockerfile
    ├── .dockerignore
    └── pom.xml

## Known Limitations

- Graphical interaction is not comprehensively covered by
  automated tests.
- Some large graphical components remain candidates for
  further decomposition.
- Persistence error handling and transaction management
  can be improved.
- Docker verification does not replace native desktop testing.

## Acknowledgements

This project is based on the original
[FileManager](https://github.com/alessio-vivaldelli/FileManager)
application by Alessio Vivaldelli.

Libraries used by the application include:

- [FlatLaf](https://www.formdev.com/flatlaf/)
- [MigLayout](https://www.miglayout.com/)
- [SQLite JDBC](https://github.com/xerial/sqlite-jdbc)
