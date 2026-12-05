# Docker Build and Testing

## Purpose

Docker provides an isolated environment for building and testing
FileManager without requiring a local Java or Maven installation.

The container uses Maven 3.9.11 and Eclipse Temurin JDK 21,
consistent with the Java version used in GitHub Actions.

## Prerequisites

- Docker installed and running.

## Build the Image

    docker build -t filemanager-build:1.0 .

The image construction executes the Maven verification lifecycle:

    mvn -B clean verify

The build fails if compilation or automated verification fails.

## Run the Tests Again

    docker run --rm filemanager-build:1.0

## Extract Build Artifacts

    CONTAINER_ID=$(docker create filemanager-build:1.0)

    mkdir -p target/docker-artifacts

    docker cp "$CONTAINER_ID:/app/target/." target/docker-artifacts/

    docker rm "$CONTAINER_ID"

The extracted artifacts include:

- Executable JAR with dependencies.
- JUnit test reports.
- JaCoCo coverage reports.

Generated artifacts remain excluded from version control.

## Run the Application

The graphical application runs directly on the host operating
system using Java 21.

    java -jar target/docker-artifacts/FileManager-1.0-SNAPSHOT-jar-with-dependencies.jar

## Continuous Integration

The GitHub Actions CI workflow contains two independent jobs:

- Standard Maven build and automated testing.
- Docker-based build, testing and artifact verification.

Both jobs must succeed for the workflow to succeed.

## Architectural Decision

FileManager is a desktop application that interacts directly
with the local filesystem and graphical environment.

Docker is used for build and test isolation rather than
graphical application deployment.

This avoids unnecessary GUI forwarding, host filesystem mounts
and additional runtime configuration.

Docker Compose is not required because the application does not
depend on multiple independently running services.

## Engineering Principles

- Environment isolation.
- Consistent build tooling.
- Fail-fast automated verification.
- Separation of build and runtime responsibilities.
- KISS and YAGNI.
- Efficient dependency caching.

## Limitations

The container verifies compilation, automated tests and packaging,
not interactive graphical execution.

A versioned base image improves environment consistency but
does not guarantee immutable or identical container builds.

Containerized verification complements rather than replaces
native desktop testing.
