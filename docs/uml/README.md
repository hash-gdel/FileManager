# UML Documentation

This directory documents the architecture of FileManager before and after refactoring.

The diagrams focus on the main structural improvements, design patterns and interactions between application components.

## 1. Persistence Architecture Before Refactoring

The baseline architecture combines tag management, favourites, shortcuts, color generation and persistence coordination in DatabasesUtil.

It also contains a circular dependency between DatabasesUtil and SQLiteManage.

![Before refactoring](persistence-before.svg)

[PlantUML source](persistence-before.puml)

## 2. Persistence Architecture After Refactoring

The refactored architecture separates application responsibilities into dedicated services and introduces repository interfaces.

Constructor injection allows services to operate independently of concrete database implementations.

![After refactoring](persistence-after.svg)

[PlantUML source](persistence-after.puml)

## 3. Controller Decomposition

Tag and sidebar responsibilities are extracted from ExplorerController into dedicated controllers.

Communication is maintained through focused callbacks.

![Controller decomposition](controller-structure.svg)

[PlantUML source](controller-structure.puml)

## 4. Application Architecture

FileManager is a desktop monolith organized around MVC, application services, persistence abstractions and infrastructure components.

![Application architecture](application-architecture.svg)

[PlantUML source](application-architecture.puml)

## 5. Tag Creation Sequence

This diagram illustrates tag creation through the controller, model, facade, service and repository.

The database generates the identifier before the application updates its cached tag state.

![Tag creation sequence](tag-creation-sequence.svg)

[PlantUML source](tag-creation-sequence.puml)

## 6. Observer Sequence

This diagram illustrates event propagation during file selection using SwingPropertyChangeSupport and registered listeners.

![Observer sequence](observer-sequence.svg)

[PlantUML source](observer-sequence.puml)

## Diagram Generation

The diagrams are maintained using PlantUML.

Validate the source files:

    plantuml -checkonly docs/uml/*.puml

Generate SVG diagrams:

    plantuml -tsvg docs/uml/*.puml

## Scope

The before-refactoring diagram uses baseline revision
6127d073be3693feae7d1f0b466b2f75459862a0.

The baseline was collected after the initial file-operation improvements.

The diagrams intentionally show selected architectural relationships and class members rather than every implementation detail.

Both PlantUML sources and rendered SVG files are version-controlled.
