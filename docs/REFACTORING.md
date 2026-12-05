# FileManager — Refactoring Report

## Objective

Improve code maintainability, readability, testability and architectural quality while preserving existing functionality.

Each refactoring is validated through regression testing and, where applicable, code quality measurements.

Reference: [Code Quality Baseline](metrics/baseline/BASELINE.md).

## 1. DRY — Don't Repeat Yourself

### FileSystemUtil

- **Problem:** Duplicated copying logic in `copyItems()` and `moveItems()`.
- **Technique:** Extract Method.
- **Solution:** Introduced a shared private method, `copyItem()`.
- **Validation:** Four JUnit regression tests.
- **Result:** Reduced duplication and centralized copying logic and exception handling.
- **Reference:** [PR #1](https://github.com/hash-gdel/FileManager/pull/1).

### DatabasesUtil

- **Problem:** Duplicated map update logic in `loadTagsData()` and `newFileTag()`.
- **Technique:** Extract Method and Simplify Conditional.
- **Solution:** Introduced `addTagAssociation()` using `computeIfAbsent()`.
- **Validation:** Regression integration test covering file-tag associations and SQLite persistence.

| Metric | Before | After |
|---|---:|---:|
| LOC | 338 | 303 |
| WMC | 63 | 60 |
| CBO | 2 | 2 |
| LCOM | 311 | 341 |
| LCOM* | 0.8381 | 0.8433 |
| RFC | 75 | 76 |

**Result:** Reduced LOC by 10.36% and WMC by 4.76%. Cohesion remains a concern requiring further structural refactoring.
## 2. KISS 

### Naming Conventions and Magic Numbers

- **Affected classes:** `DatabasesUtil`, `SearchText`.
- **Problem:** Unclear variable names, inconsistent naming conventions and hardcoded numeric values.
- **Techniques:** Rename Variable and Replace Magic Number with Symbolic Constant.
- **Solution:** Introduced descriptive variable names, consistent camelCase naming and named constants for color generation and search timeout.
- **Validation:** Regression tests covering color generation and automatic search text clearing.
- **Result:** Improved code readability and understandability without modifying existing functionality.
## 3. YAGNI — You Aren't Gonna Need It

### Dead Code Removal

- **Problem:** Unused methods, unnecessary imports, empty source files and obsolete commented-out code.
- **Technique:** Remove Dead Code.
- **Solution:** Removed the unused `openFolder()` method from `ItemController`, deleted the empty `FileSystemModel.java` file and cleaned unnecessary imports and commented-out statements.
- **Result:** Net reduction of 48 physical source lines across six files, reducing unnecessary code and maintenance overhead.
## 4. Method Decomposition

### ExplorerController

- **Problem:** Long methods and complex keyboard event handling.
- **Technique:** Extract Method.
- **Principles:** SRP, KISS and Abstraction.
- **Solution:** Decomposed controller initialization and keyboard event handling into ten focused private methods.

| Method metric | Before | After |
|---|---:|---:|
| initController LOC | 122 | 11 |
| initController CC | 1 | 1 |
| keyTyped LOC | 54 | 16 |
| keyTyped CC | 20 | 6 |

| Metric | Controller before | Controller after | MouseHandler before | MouseHandler after |
|---|---:|---:|---:|---:|
| LOC | 660 | 690 | 129 | 138 |
| WMC | 76 | 83 | 45 | 48 |
| CBO | 13 | 13 | 7 | 8 |
| LCOM | 151 | 226 | 74 | 116 |
| LCOM* | 0.9108 | 0.9185 | 0.8718 | 0.8958 |
| RFC | 136 | 143 | 45 | 48 |

**Result:** Reduced initialization method length by 90.98% and keyboard handling complexity by 70%. The extraction improves method-level readability while increasing some class-level metrics. Further class decomposition is needed to address cohesion and responsibility distribution.

## 5. Information Hiding and Encapsulation

### Protection of Mutable State

- **Affected classes:** DatabasesUtil, ExplorerModel, ItemModel and ItemController.
- **Problem:** Public mutable attributes and getters exposing internal collections.
- **Techniques:** Encapsulate Field, Encapsulate Collection and Defensive Copy.
- **Solution:** Protected collections using unmodifiable views, protected nested file-tag lists using defensive copies and replaced direct attribute access with controlled methods.
- **Validation:** Automated tests covering external collection modification and selection event payloads.
- **Result:** Improved information hiding and reduced the risk of inconsistent internal state.

| Encapsulation improvement | Count |
|---|---:|
| Protected collection getters | 7 |
| Encapsulated public attributes | 2 |
| Protected selection event payload locations | 5 |

## 6. Error Handling and Logging

### Consistent Logging

- **Affected classes:** FileSystemUtil, SQLiteManage and DatabasesUtil.
- **Problem:** Excessive stack traces, unnecessary debugging output and inconsistent error messages.
- **Solution:** Replaced direct console output with Java's built-in logging API, introduced appropriate logging levels and provided contextual exception messages.
- **Principles:** KISS, DRY, YAGNI and Principle of Least Astonishment.
- **Validation:** Automated logging test and existing regression tests.

| Direct console-output lines | Before | After |
|---|---:|---:|
| FileSystemUtil | 4 | 0 |
| SQLiteManage | 26 | 0 |
| DatabasesUtil | 3 | 0 |
| Project total | 55 | 22 |

**Result:** Eliminated direct console output in the targeted classes and reduced project-wide matching lines by 60%. Diagnostic information remains available through appropriate logging levels. Existing exception propagation and recovery behavior remain unchanged.

## 7. Defensive Programming and File Operation Safety

### Safe File Operations

- **Affected class:** FileSystemUtil.
- **Problem:** Unsafe destination replacement, recursive copying, overlapping selections and symbolic link traversal could cause data loss.
- **Solution:** Introduced path validation, destination conflict rejection, temporary copy staging, native filesystem moves and safe directory traversal.
- **Principles:** Defensive Programming, SRP, DRY, KISS, YAGNI and Principle of Least Astonishment.
- **Testing approach:** Test-Driven Development and regression testing.

### Improvements

- Reject existing destination paths instead of overwriting them.
- Reject copying directories into their own descendants.
- Validate overlapping move selections before modifying files.
- Stage copies before publishing their contents.
- Attempt to clean up incomplete copies.
- Use native moves when source and destination are on the same filesystem.
- Preserve supported file attributes and directory modification timestamps.
- Handle symbolic links without following their targets.

### Automated Tests

| Test group | Added test executions |
|---|---:|
| File operation safety | 8 |
| Recovery and overlapping selections | 4 |
| Metadata preservation | 2 |
| Symbolic links and path aliases | 6 |
| Total | 20 |

### Limitations

File operations are not fully transactional. Concurrent filesystem changes, system crashes and cleanup failures may affect recovery. Metadata preservation depends on filesystem support. Cross-filesystem transfers require separate environment-specific validation.

## 8. Single Responsibility Principle and Class Decomposition

### Database Responsibilities

- **Affected classes:** DatabasesUtil and SQLiteManage.
- **Problem:** DatabasesUtil combined database initialization, tag management, favourites, shortcuts, colour generation and mutable application state.
- **Solution:** Applied Extract Class to separate responsibilities into TagService, FavouritesService and TagColorGenerator. DatabasesUtil now acts as a facade and coordinates initialization.
- **Principles:** SRP, DRY, KISS, YAGNI, Information Hiding, High Cohesion and Low Coupling.
- **Design pattern:** Facade.

### Architectural Improvements

- Transferred tag-related state and operations to TagService.
- Transferred favourites and shortcut management to FavouritesService.
- Separated colour generation from database management.
- Preserved the existing public static API of DatabasesUtil.
- Removed the reverse dependency from SQLiteManage to DatabasesUtil.
- Extended regression tests for tag removal, tag deletion, favourites, shortcuts and colour conversion.

### CK Metrics

#### DatabasesUtil

| Metric | Before | After |
|---|---:|---:|
| LOC | 307 | 96 |
| WMC | 60 | 28 |
| CBO | 2 | 5 |
| LCOM | 335 | 29 |
| LCOM* | 0.8742 | 0.5385 |
| RFC | 83 | 35 |

#### Extracted Classes

| Metric | TagService | FavouritesService | TagColorGenerator |
|---|---:|---:|---:|
| LOC | 162 | 93 | 21 |
| WMC | 30 | 17 | 4 |
| CBO | 3 | 2 | 1 |
| LCOM | 59 | 10 | 3 |
| LCOM* | 0.7500 | 0.6667 | 0.6667 |
| RFC | 55 | 22 | 7 |

#### SQLiteManage

| Metric | Before | After |
|---|---:|---:|
| LOC | 201 | 201 |
| WMC | 35 | 35 |
| CBO | 2 | 1 |
| LCOM | 0 | 0 |
| LCOM* | 0.4462 | 0.4462 |
| RFC | 28 | 27 |

#### Combined Decomposition Metrics

| Metric | Before | After |
|---|---:|---:|
| LOC | 307 | 372 |
| WMC | 60 | 79 |

### Results and Trade-offs

DatabasesUtil LOC decreased by 68.7%, WMC by 53.3% and LCOM* by 38.4%. SQLiteManage coupling decreased from 2 to 1 following the removal of its reverse dependency.

The combined LOC increased by 21.2% and WMC by 31.7%. The additional class structures and delegation methods introduce overhead but distribute responsibilities across more focused classes. Facade coupling increased because it now coordinates multiple services.

### Remaining Limitations

At this stage, the facade maintained globally shared service instances and the services still depended directly on SQLiteManage. The subsequent repository refactoring addressed these direct dependencies and improved tag identifier management. Shortcut state management was also improved during the testing phase.

## 9. Controller Decomposition and Responsibility Separation

### ExplorerController

- **Problem:** ExplorerController combined navigation, tag management, sidebar management, selection, drag-and-drop and keyboard interactions.
- **Technique:** Extract Class.
- **Solution:** Extracted TagController and SidebarController while preserving the existing MVC architecture.
- **Principles:** SRP, DRY, Information Hiding, High Cohesion, Low Coupling, KISS and YAGNI.

### Architectural Improvements

- TagController manages tag creation, deletion, filtering and input validation.
- SidebarController manages shortcut, disk and cloud location buttons.
- ExplorerController retains navigation, file display and coordination.
- Constructor-injected Consumer and ActionListener callbacks avoid direct reverse dependencies between controllers.
- Shortcut button creation is centralized to eliminate duplicated logic.
- Existing event listeners and public controller methods are preserved.

### Regression Testing

Two controller integration tests were introduced to verify tag creation, duplicate rejection, tag deletion, shortcut display and disk button initialization.

The tests interact with Swing components on the Event Dispatch Thread and use temporary database locations.

### Defect Discovered During Testing

The extended test suite exposed inconsistent tag identifiers when initializing a new database. TagService retained its previous maximum tag ID even when the database was empty.

The initialization logic was corrected by resetting the counter before loading tag information and computing the maximum ID instead of relying on row order.

This demonstrates how regression testing can reveal existing defects during structural refactoring.

### CK Metrics

#### ExplorerController

| Metric | Before | After |
|---|---:|---:|
| LOC | 690 | 598 |
| WMC | 83 | 69 |
| CBO | 13 | 14 |
| LCOM | 226 | 166 |
| LCOM* | 0.9185 | 0.9094 |
| RFC | 143 | 116 |

#### Extracted Controllers

| Metric | TagController | SidebarController |
|---|---:|---:|
| LOC | 80 | 32 |
| WMC | 9 | 8 |
| CBO | 4 | 4 |
| LCOM | 1 | 3 |
| LCOM* | 0.6250 | 0.3333 |
| RFC | 24 | 11 |

#### Combined Metrics

| Metric | Before | After |
|---|---:|---:|
| Top-level LOC | 690 | 710 |
| Top-level WMC | 83 | 86 |
| WMC including nested classes | 184 | 187 |
| Anonymous classes | 10 | 10 |
| MouseHandlerClass WMC | 48 | 48 |

### Results and Trade-offs

ExplorerController LOC decreased by 13.33%, WMC by 16.87%, LCOM by 26.55% and RFC by 18.88%.

Combined top-level LOC increased by 2.90%. Combined WMC, including nested classes, increased by 1.63%.

The additional class structures and coordination introduce limited overhead while separating independent responsibilities. ExplorerController coupling increased from 13 to 14 because of the new dependencies.

### Remaining Limitations

ExplorerController still has high normalized lack of cohesion. Navigation, keyboard interactions and drag-and-drop remain potential extraction candidates.

Further decomposition was deliberately limited to avoid unnecessary architectural changes and GUI regressions.

The extracted controllers still access the database facade directly. Tag identifier generation also continues to rely on an independent counter rather than database-generated identifiers.

## 10. Dependency Inversion and Interface Segregation

### Persistence Abstraction

- **Affected classes:** TagService, FavouritesService, DatabasesUtil and SQLiteManage.
- **Problem:** Application services directly instantiated SQLiteManage, processed JDBC ResultSet objects and managed database connections.
- **Solution:** Introduced focused repository interfaces and constructor injection.
- **Principles:** DIP, ISP, SRP, OCP, DRY, Information Hiding and KISS.
- **Design patterns:** Repository and Facade.

### Architectural Improvements

- Introduced TagRepository and FavouritesRepository as separate persistence contracts.
- Implemented SQLiteTagRepository and SQLiteFavouritesRepository.
- Removed direct SQLite and JDBC dependencies from application services.
- Introduced immutable records for persistence data.
- Used constructor injection to provide repository implementations.
- Implemented AutoCloseable in SQLiteManage to support try-with-resources.
- Preserved the existing public API of DatabasesUtil and database schema.

### Tag Identifier Management

Previously, TagService maintained an independent counter to predict database identifiers. This caused inconsistencies when switching between databases.

The counter was removed. TagService now uses the actual identifier returned by SQLite through the repository.

### Testing and Substitutability

Four isolated service tests were introduced using in-memory repository implementations.

These tests cover repository-generated identifiers, tag associations, tag deletion, favourite management and shortcut persistence.

The application services support alternative repository implementations without modification, demonstrating the practical benefits of dependency inversion, interface segregation and extensibility.

Existing SQLite integration tests are retained to verify real persistence behaviour.

### CK Metrics

#### TagService

| Metric | Before | After |
|---|---:|---:|
| LOC | 163 | 130 |
| WMC | 30 | 30 |
| CBO | 3 | 5 |
| LCOM | 59 | 60 |
| LCOM* | 0.7500 | 0.7000 |
| RFC | 56 | 55 |

#### FavouritesService

| Metric | Before | After |
|---|---:|---:|
| LOC | 93 | 83 |
| WMC | 17 | 17 |
| CBO | 2 | 2 |
| LCOM | 10 | 0 |
| LCOM* | 0.6667 | 0.4333 |
| RFC | 22 | 18 |

#### DatabasesUtil and SQLiteManage

| Metric | DatabasesUtil Before | DatabasesUtil After | SQLiteManage Before | SQLiteManage After |
|---|---:|---:|---:|---:|
| LOC | 96 | 95 | 201 | 210 |
| WMC | 28 | 28 | 35 | 37 |
| CBO | 5 | 7 | 1 | 1 |
| LCOM | 29 | 29 | 0 | 0 |
| LCOM* | 0.5385 | 0.5385 | 0.4462 | 0.5000 |
| RFC | 35 | 32 | 27 | 31 |

#### New Persistence Components

| Metric | TagRepository | FavouritesRepository | SQLiteTagRepository | SQLiteFavouritesRepository |
|---|---:|---:|---:|---:|
| LOC | 10 | 6 | 52 | 27 |
| WMC | 6 | 3 | 12 | 6 |
| CBO | 2 | 1 | 4 | 3 |
| LCOM | 15 | 3 | 15 | 3 |
| LCOM* | 0 | 0 | 0 | 0 |
| RFC | 0 | 0 | 10 | 7 |

#### Combined Metrics

| Metric | Before | After |
|---|---:|---:|
| Application service LOC | 256 | 213 |
| Application service WMC | 47 | 47 |
| Selected persistence class LOC | 553 | 613 |
| Selected persistence class WMC | 110 | 139 |

### Results and Trade-offs

Combined application service LOC decreased by 16.80% while WMC remained unchanged.

TagService normalized lack of cohesion decreased by 6.67%, and FavouritesService normalized lack of cohesion decreased by 35%.

The selected top-level persistence classes increased in LOC by 10.85% and WMC by 26.36%. This reflects the introduction of interfaces, repository implementations, resource management and data mapping.

Although coupling increased in TagService and DatabasesUtil, application services now depend on abstractions instead of concrete database implementations. Dependency direction is therefore more meaningful than the absolute coupling measurement.

The zero LCOM* values of interfaces and stateless repositories are not interpreted as evidence of perfect cohesion.

### Remaining Limitations

DatabasesUtil still directly manages database initialization and stale-path cleanup. Some SQL operations log failures without propagating them, and transactional consistency could be improved.

Existing shortcut initialization and in-memory removal defects remain outside the scope of this refactoring.

Repository substitution demonstrates LSP for the tested behaviours but does not establish complete substitutability across every possible operation.

## 11. Model Contracts and Observer Pattern

### Interface Segregation

- **Affected classes:** Model, ExplorerModel, ItemModel, MyTabbedPaneModel, MItem and ExplorerController.
- **Problem:** The Model interface required all implementations to provide a subscription method, although only ItemModel needed it.
- **Solution:** Removed subscribeToModel from the common interface and eliminated two empty implementations.
- **Principles:** ISP, LSP, YAGNI and KISS.

The Model interface now defines only the common operations for registering and removing property-change listeners.

ItemModel retains its subscription method with ExplorerModel as its parameter type, reflecting the actual source of the events it handles.

### Type Safety

MItem.getModel now returns ItemModel rather than the generic Model interface.

This eliminates redundant casts in ExplorerController and provides compile-time type checking.

Casts required for property-change event sources and payloads are retained.

### Observer Pattern

The existing Observer pattern is implemented using SwingPropertyChangeSupport.

Models publish property-change events, while controllers and other models register listeners to react to these events.

The existing implementation was preserved rather than introducing another event notification mechanism.

### Behavioral Contract Testing

ModelContractTest applies common behavioral assertions to ExplorerModel, ItemModel and MyTabbedPaneModel.

The tests verify:

- General listener registration.
- Property-specific listener registration.
- Event source and property identification.
- Filtering of unrelated events.
- Listener removal.
- Forwarding of explorer selection events through ItemModel.

These tests provide evidence of substitutability for the observable behavior shared by the three models.

### Results

- Removed one unnecessary interface operation.
- Removed two empty method implementations.
- Improved compile-time type safety.
- Preserved the existing Observer mechanism.
- Introduced three behavioral contract tests.

No separate CK measurements were collected because this refactoring primarily concerns behavioral contracts and dependency design.

## 12. SOLID Principles and Design Patterns

### SOLID Assessment

| Principle | Application |
|---|---|
| SRP | Separation of tag management, favourites management, color generation and controller responsibilities. |
| OCP | Repository implementations can be replaced or extended without modifying application services. |
| LSP | Shared Observer contract tests and substitution of persistence implementations in service tests. |
| ISP | Focused persistence interfaces and removal of unnecessary model subscription operations. |
| DIP | Application services depend on constructor-injected repository abstractions rather than SQLite implementations. |

### Design Patterns

| Pattern | Implementation | Purpose |
|---|---|---|
| Facade | DatabasesUtil | Provides a unified interface to tag and favourite management operations. |
| Repository | TagRepository and FavouritesRepository | Separates application logic from persistence details. |
| Observer | Model and SwingPropertyChangeSupport | Supports event-driven communication between models and controllers. |
| MVC (architectural pattern) | Model, view and controller packages | Separates application state, presentation and interaction logic. |

The Facade, Observer and MVC structures already existed in the original application and were improved during refactoring.

The Repository pattern was introduced to remove direct persistence dependencies from application services.

Additional patterns were not introduced without a concrete requirement, in accordance with KISS and YAGNI.

### Limitations

The SOLID principles have been addressed in selected components. This does not establish complete compliance across the entire application.

Behavioral tests demonstrate substitutability for the tested operations only. Some concrete dependencies and responsibilities remain in the facade and controllers.

The internal Model contract was changed based on existing repository usages. Compatibility with external consumers was not evaluated.

## 13. Software Testing and Code Coverage

### Coverage Measurement

JaCoCo was integrated into the Maven build lifecycle to measure instruction, line, branch, method and complexity coverage.

The coverage report is generated during the Maven verify phase.

All production classes remain included in the coverage measurements, including graphical components.

### Testing Strategy

Tests were prioritized according to component responsibilities and the consequences of potential failures.

Additional tests focus on:

- Favourite and shortcut management.
- File selection, deselection and dragging.
- Item state and property-change notifications.
- Search input and reset behaviour.
- Tab creation, removal and notifications.
- SQLite persistence and database-generated identifiers.
- Invalid database operations and missing tables.

Temporary files and databases are used to avoid modifying actual user data.

### Test-Driven Development

A defect was identified in FavouritesService: removing a shortcut from persistent storage did not immediately update the in-memory shortcut list.

The regression test removingShortcutImmediatelyUpdatesService was introduced before correcting the implementation.

The minimal correction synchronizes the in-memory list with the repository operation.

This follows a test-first approach based on the RED-GREEN-REFACTOR cycle.

### Overall Coverage Results

| Metric | Before | After | Improvement (percentage points) |
|---|---:|---:|---:|
| Instruction | 34.94% | 38.07% | +3.13 |
| Line | 39.23% | 42.88% | +3.64 |
| Branch | 19.39% | 24.38% | +4.99 |
| Method | 41.70% | 47.17% | +5.47 |
| Complexity | 31.49% | 37.02% | +5.53 |

Percentage-point differences are calculated before rounding.

### Component Coverage

| Class | Line Before | Line After | Branch Before | Branch After |
|---|---:|---:|---:|---:|
| FavouritesService | 66.67% | 71.43% | 35.71% | 42.86% |
| ExplorerModel | 43.24% | 87.84% | 4.55% | 86.36% |
| ItemModel | 57.63% | 94.92% | 0.00% | 100.00% |
| SearchText | 62.96% | 100.00% | 50.00% | 100.00% |
| MyTabbedPaneModel | 61.29% | 80.65% | 33.33% | 33.33% |
| SQLiteManage | 68.75% | 72.22% | 66.67% | 66.67% |
| SQLiteTagRepository | 84.62% | 89.74% | 75.00% | 100.00% |
| SQLiteFavouritesRepository | 85.00% | 90.00% | 75.00% | 100.00% |
| FileSystemUtil | 88.89% | 88.89% | 77.27% | 77.27% |
| TagService | 95.35% | 95.35% | 85.00% | 85.00% |
| DatabasesUtil | 81.13% | 81.13% | 75.00% | 75.00% |

### Reproducing the Measurements

Run:

    mvn clean verify

The generated coverage reports are available in:

    target/site/jacoco/

The baseline and final CSV measurements are preserved in:

    docs/metrics/coverage/

Overall measurements are calculated using aggregated class-level CSV counters.

### Results and Limitations

All five overall coverage measurements improved.

The most significant improvements concern ExplorerModel, ItemModel, SearchText and the SQLite repositories.

Core file operations and tag management maintain their previous coverage levels.

Overall coverage remains limited by graphical components, event handlers and other insufficiently tested execution paths.

Manual smoke testing is still required to validate graphical interactions.

Complete branch coverage does not establish the absence of defects or guarantee correctness for all possible inputs.

Transactional consistency and complete SQL failure propagation remain areas for future improvement.

## 14. Continuous Integration and Continuous Delivery

### Continuous Integration

The GitHub Actions CI workflow automatically verifies changes pushed to master and pull requests targeting master.

The build environment uses Eclipse Temurin JDK 21 and Maven dependency caching.

The following command executes compilation, automated tests, packaging and verification:

    mvn -B clean verify

The workflow publishes three downloadable artifacts:

- junit-test-reports: JUnit execution results.
- jacoco-coverage: HTML, CSV and XML coverage reports.
- FileManager-executable: executable JAR containing dependencies.

Test reports are uploaded even when tests fail, provided the reports were generated.

Coverage reports and executable artifacts are uploaded only after successful preceding steps.

Workflow concurrency management cancels outdated runs. The Maven job has a 15-minute timeout and the Docker job has a 20-minute timeout.

Artifacts are retained for 30 days.

### Continuous Delivery

The release workflow is triggered when a GitHub release is published.

It checks out the corresponding release commit, configures JDK 21 and executes the complete Maven verification lifecycle.

After successful verification, it prepares and uploads:

- FileManager.jar
- FileManager.jar.sha256

The executable contains the required application dependencies.

GitHub CLI and the built-in GitHub token replace the previous third-party release upload action and custom access token.

The SHA-256 checksum allows users to verify the integrity of the downloaded application.

### Build Reproducibility

Maven packaging plugin versions are explicitly configured.

A stable project.build.outputTimestamp property is used to reduce archive timestamp differences.

Two independent clean builds were performed in the same local environment.

Both executable JAR files produced the following SHA-256 hash:

    e1e4041bd3a4ecf007f871562bba44dbc6dd54a2f261a791124065fd11bc8e00

A binary comparison also confirmed that the two files were identical.

This demonstrates local byte-for-byte reproducibility under the tested environment.

### Pipeline Verification

The updated CI workflow was successfully executed in GitHub Actions.

Workflow run:
https://github.com/hash-gdel/FileManager/actions/runs/47510717685

All three expected artifacts were uploaded successfully.

### Software Engineering Practices

- Continuous integration and automated verification.
- Automated build artifact generation.
- Traceability through test and coverage reports.
- Consistent build environments.
- Least-privilege workflow permissions.
- Reproducible packaging.
- Integrity verification.
- KISS and YAGNI.

### Architectural Decisions and Limitations

FileManager is a graphical desktop application rather than a web service.

Distribution through an executable JAR and GitHub Releases was
selected for graphical application execution.

Docker is used for isolated building and automated testing
rather than graphical application deployment.

A REST API was not introduced because the application does not
require network-based communication between components.

Release publication remains a manual decision, while artifact generation and upload are automated.

The delivery workflow was successfully verified through the
v1.0.0-rc.1 prerelease.

The executable JAR and its SHA-256 checksum were published
successfully.

Release workflow:
https://github.com/hash-gdel/FileManager/actions/runs/47511295866

Release:
https://github.com/hash-gdel/FileManager/releases/tag/v1.0.0-rc.1

Local build reproducibility does not guarantee identical binaries across different operating systems, Maven versions or JDK versions.

## 15. UML and Architectural Documentation

The application architecture is documented using UML class,
component and sequence diagrams.

### Structural Diagrams

- [Persistence architecture before refactoring](uml/persistence-before.svg)
- [Persistence architecture after refactoring](uml/persistence-after.svg)
- [Controller decomposition](uml/controller-structure.svg)
- [Application component architecture](uml/application-architecture.svg)

### Behavioral Diagrams

- [Tag creation sequence](uml/tag-creation-sequence.svg)
- [Observer-based file selection](uml/observer-sequence.svg)

The diagrams illustrate the separation of responsibilities,
dependency inversion, repository abstractions, controller
composition and event-driven communication.

They also document the remaining concrete dependencies.

The before-refactoring persistence diagram is based on the
recorded CK baseline revision rather than the untouched
upstream project.

PlantUML sources and rendered SVG diagrams are maintained
together to support documentation consistency and version control.

The complete documentation is available in the
[UML documentation directory](uml/README.md).

## 16. Final Code Quality Assessment

The final application was analyzed using CK and compared with
the recorded baseline.

### Main Results

| Metric | Baseline | Final |
|---|---:|---:|
| Mean method complexity | 1.7395 | 1.6523 |
| Maximum method complexity | 20 | 11 |
| Methods and constructors with CC >= 10 | 3 | 2 |
| Methods and constructors with LOC >= 50 | 5 | 4 |
| Methods and constructors with LOC >= 100 | 2 | 1 |
| DatabasesUtil LOC | 338 | 95 |
| DatabasesUtil WMC | 63 | 28 |
| DatabasesUtil LCOM | 311 | 29 |
| ExplorerController LOC | 660 | 598 |

The results demonstrate lower average and maximum method
complexity, reduced concentration of responsibilities and
improved structural organization.

The total number of methods and total WMC increased due to
method extraction, additional validation and architectural
abstractions.

Not every coupling or cohesion metric improved.

The complete comparison, interpretation and remaining
limitations are documented in the
[Final Code Quality Assessment](metrics/final/FINAL.md).

Raw CK measurements are available in the baseline and final
metrics directories.

## 17. Docker Build and Testing

Docker support was introduced to provide an isolated and
consistent build environment.

The Dockerfile uses Maven 3.9.11 and Eclipse Temurin JDK 21.

The image construction executes the complete Maven verification
lifecycle, including compilation, automated tests, executable
JAR generation and coverage reporting.

Dependency caching is supported by separating the Maven
configuration from the application source files.

A .dockerignore file excludes unnecessary documentation,
repository metadata and generated local artifacts.

The CI workflow includes an independent Docker verification job
alongside the existing Maven build.

Both jobs completed successfully after Docker integration.

Workflow run:
https://github.com/hash-gdel/FileManager/actions/runs/47517319658

### Architectural Justification

Docker is used for building and testing rather than running
the graphical desktop application.

This maintains the application's existing architecture and
avoids unnecessary graphical forwarding and filesystem mounts.

### Software Engineering Practices

- Environment isolation.
- Build environment consistency.
- Continuous integration.
- Fail-fast verification.
- Separation of concerns.
- KISS and YAGNI.

### Limitations

Containerized verification does not replace native graphical
testing or guarantee cross-platform binary reproducibility.

See the [Docker documentation](DOCKER.md) for instructions.

## Conclusion

The refactoring addressed several structural and behavioral
problems in FileManager while preserving its main purpose as
a desktop file management application.

The main improvements concern separation of responsibilities,
method decomposition, encapsulation, persistence abstraction,
file operation safety and testability.

The final CK measurements show that:

- DatabasesUtil decreased from 338 to 95 lines of code.
- DatabasesUtil WMC decreased from 63 to 28.
- ExplorerController decreased from 660 to 598 lines of code.
- Maximum method cyclomatic complexity decreased from 20 to 11.
- Mean method cyclomatic complexity decreased from 1.7395 to 1.6523.
- The number of method and constructor records with at least
  100 lines decreased from two to one.

Additional classes, interfaces and methods were introduced to
separate responsibilities and improve reliability. Consequently,
not every coupling, cohesion or complexity metric decreased.

Unit and integration tests were added, together with JaCoCo
coverage reporting, automated Maven and Docker verification,
continuous delivery and reproducible packaging.

UML diagrams document the structural and behavioral architecture
of the refactored application.

Remaining limitations include large graphical components,
incomplete graphical test coverage, shared static access and
persistence transaction management.

The project demonstrates the practical application of software
engineering principles to an existing application, supported by
source code changes, automated verification, architectural
documentation and quantitative measurements.
