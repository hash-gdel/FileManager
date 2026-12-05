# Final Code Quality Assessment

## 1. Purpose

This report evaluates the structural quality of FileManager after
refactoring and compares the final application with the recorded
baseline.

The analysis uses CK metrics collected from production Java source
files, excluding test code and including runtime dependencies.

## 2. Measurement Methodology

The baseline and final measurements use the same CK analysis
configuration.

The following metrics are considered:

- LOC: lines of code reported by CK.
- WMC: weighted methods per class.
- CC: method-level cyclomatic complexity.
- CBO: coupling between objects.
- LCOM: lack of cohesion in methods.
- LCOM*: normalized lack of cohesion.
- RFC: response for a class.
- DIT: depth of inheritance tree.
- NOC: number of children.

Raw measurements are available in class.csv and method.csv.

The screening thresholds remain consistent with the baseline:
CC >= 10, LOC >= 50 and LOC >= 100.

These thresholds identify candidates for investigation rather than
automatically proving the existence of code smells.

## 3. Project-Level Results

| Metric | Baseline | Final | Change |
|---|---:|---:|---:|
| Java source files | 33 | 42 | +27.3% |
| Type records | 69 | 81 | +17.4% |
| Methods excluding constructors | 346 | 401 | +15.9% |
| Constructors | 34 | 39 | +14.7% |
| Method and constructor records | 380 | 440 | +15.8% |
| Mean cyclomatic complexity | 1.7395 | 1.6523 | -5.0% |
| Median cyclomatic complexity | 1 | 1 | Unchanged |
| Maximum cyclomatic complexity | 20 | 11 | -45.0% |
| Total WMC | 661 | 727 | +10.0% |
| Records with CC >= 10 | 3 | 2 | -33.3% |
| Records with LOC >= 50 | 5 | 4 | -20.0% |
| Records with LOC >= 100 | 2 | 1 | -50.0% |

The number of source files and methods increased due to the
introduction of specialized classes, repository abstractions,
additional validation and method extraction.

Despite this increase, average and maximum method complexity
decreased.

Total WMC increased, indicating that complexity was redistributed
rather than universally eliminated.

## 4. Type Distribution

| Type | Baseline | Final |
|---|---:|---:|
| Regular classes | 32 | 39 |
| Interfaces | 1 | 3 |
| Named inner classes | 3 | 3 |
| Anonymous classes | 33 | 33 |
| Records | 0 | 3 |
| Total | 69 | 81 |

The new interfaces provide focused persistence contracts.

The records represent typed persistence data without exposing
JDBC ResultSet objects to application services.

## 5. Class-Level Comparison

### Size and Complexity

| Class | LOC Before | LOC After | WMC Before | WMC After |
|---|---:|---:|---:|---:|
| DatabasesUtil | 338 | 95 | 63 | 28 |
| ExplorerController | 660 | 598 | 76 | 69 |
| ItemController | 178 | 148 | 17 | 15 |
| ExplorerModel | 184 | 182 | 34 | 33 |
| ItemModel | 93 | 96 | 23 | 24 |
| SQLiteManage | 209 | 210 | 35 | 37 |
| FileSystemUtil | 100 | 171 | 21 | 36 |
| ExplorerView | 447 | 447 | 35 | 35 |

### Coupling and Cohesion

| Class | CBO Before | CBO After | LCOM* Before | LCOM* After |
|---|---:|---:|---:|---:|
| DatabasesUtil | 2 | 7 | 0.838 | 0.538 |
| ExplorerController | 13 | 13 | 0.911 | 0.909 |
| ItemController | 9 | 8 | 0.568 | 0.575 |
| ExplorerModel | 5 | 5 | 0.888 | 0.883 |
| ItemModel | 3 | 4 | 0.875 | 0.877 |
| SQLiteManage | 2 | 1 | 0.538 | 0.500 |
| FileSystemUtil | 1 | 1 | 0.000 | 0.600 |
| ExplorerView | 13 | 13 | 0.927 | 0.927 |

## 6. DatabasesUtil Decomposition

DatabasesUtil was one of the main candidates for refactoring
because it combined unrelated application and persistence
responsibilities.

| Metric | Baseline | Final | Reduction |
|---|---:|---:|---:|
| LOC | 338 | 95 | 71.9% |
| WMC | 63 | 28 | 55.6% |
| LCOM | 311 | 29 | 90.7% |
| LCOM* | 0.838 | 0.538 | Approximately 35.8% |
| RFC | 75 | 32 | 57.3% |

Responsibilities were extracted into TagService,
FavouritesService, TagColorGenerator and repository
implementations.

The original circular dependency between DatabasesUtil and
SQLiteManage was removed.

The increased CBO of DatabasesUtil reflects its new coordination
and dependency assembly responsibilities.

These reductions concern DatabasesUtil itself and must not be
interpreted as equivalent reductions in the combined persistence
subsystem.

## 7. Extracted Components

| Class | LOC | WMC | CBO | LCOM* |
|---|---:|---:|---:|---:|
| TagService | 130 | 30 | 5 | 0.700 |
| FavouritesService | 84 | 17 | 2 | 0.400 |
| TagColorGenerator | 21 | 4 | 1 | 0.667 |
| TagController | 80 | 9 | 4 | 0.625 |
| SidebarController | 32 | 8 | 4 | 0.333 |
| SQLiteTagRepository | 52 | 12 | 4 | 0.000 |
| SQLiteFavouritesRepository | 27 | 6 | 3 | 0.000 |

These components provide more focused responsibilities and
smaller units for testing and maintenance.

Their metrics must be interpreted alongside their actual
responsibilities, particularly for stateless utilities and
repository adapters.

## 8. Method-Level Improvements

| Method | LOC Before | LOC After | CC Before | CC After |
|---|---:|---:|---:|---:|
| ExplorerController.initController | 122 | 11 | 1 | 1 |
| MouseHandlerClass.keyTyped | 54 | 16 | 20 | 6 |

The initialization method was reduced through method extraction
and controller decomposition.

Keyboard handling was divided into smaller operations,
reducing the complexity of the original method.

The maximum cyclomatic complexity across all measured method
records decreased from 20 to 11.

Extracting methods redistributes complexity and does not
necessarily reduce the combined complexity of the original
operation.

## 9. Automated Testing and Coverage

JaCoCo was integrated into the Maven verification lifecycle.

Unit and integration tests were added for application models,
file operations, services, repository implementations and
database behavior.

The coverage improvement phase produced the following results:

| Coverage | Before | After |
|---|---:|---:|
| Instruction | 34.94% | 38.07% |
| Line | 39.23% | 42.88% |
| Branch | 19.39% | 24.38% |
| Method | 41.70% | 47.17% |
| Complexity | 31.49% | 37.02% |

The corresponding JaCoCo measurements are stored in
../coverage/before.csv and ../coverage/after.csv.

These values compare the beginning and end of the dedicated
coverage improvement phase, not the untouched upstream project
and the final application.

Coverage remains incomplete, particularly for graphical
interaction code.

## 10. Remaining Hotspots

| Method | LOC | CC |
|---|---:|---:|
| ExplorerView.initView | 235 | 1 |
| Item.initUI | 88 | 6 |
| ExplorerController.initializeNavigation | 71 | 1 |
| WrapLayout.preferredLayoutSize | 50 | 8 |
| ExplorerController.MouseHandlerClass.mouseDragged | 31 | 10 |
| ExplorerModel.CompareItems.compare | 23 | 11 |

ExplorerView remains a candidate for future decomposition.

ExplorerController still coordinates several interaction
responsibilities despite the extraction of TagController and
SidebarController.

The remaining long initialization methods demonstrate that
method length and cyclomatic complexity measure different
properties.

## 11. Trade-offs and Remaining Technical Debt

FileSystemUtil increased in size and complexity due to additional
validation, staging and safer file operation handling.

Some coupling and cohesion measurements increased after
introducing new dependencies and responsibilities.

The persistence facade still accesses SQLiteManage directly
for database initialization and cleanup.

Some persistence operations still require improved failure
propagation and transaction management.

Graphical behavior is not comprehensively covered by automated
tests.

The application retains shared static access through
DatabasesUtil for compatibility with existing components.

These limitations are documented rather than introducing
unnecessary last-minute architectural changes.

## 12. Measurement Limitations

The recorded baseline was collected after initial file-operation
improvements and does not represent the untouched upstream project.

The exact CK revision used for the original baseline was not
explicitly recorded, so tool-version equivalence cannot be
independently confirmed.

Class-level LOC measurements may overlap with nested type
measurements.

LCOM* must not be interpreted as LCOM4.

The reports include interface declarations, constructors,
anonymous classes and inner classes.

CK metrics are indicators of structural quality and cannot
independently establish correctness or compliance with SOLID.

## 13. Conclusion

The refactoring improved separation of responsibilities,
persistence abstraction, testability, information hiding and
the complexity of several important methods.

The application contains more specialized components and has
lower average and maximum method complexity.

The results demonstrate improvements in targeted areas rather
than a universal decrease in every software metric.

Automated testing, coverage reporting, CI/CD, reproducible
packaging and UML documentation provide additional evidence
of improved software engineering practices.

Further improvements remain possible, particularly in graphical
components, persistence error handling and test coverage.
