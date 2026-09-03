# Change Log
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/)
and this project adheres to [Semantic Versioning](http://semver.org/).

## [Unreleased] - yyyy-mm-dd

## [1.6.0] - 2026-09-15
### Added
- Added a `@FailFast` annotation and `FailFastListener` to skip all later TestNG methods when a `@BeforeSuite` or other annotated method fails, even when `alwaysRun = true` is set.

## [1.5.1] - 2026-11-30
### Added
- Added `@DisableUntil` and `DisableUntilListener` to skip tests until a specified date with an optional time zone and skip reason.

## [1.5.0] - 2026-08-29
### Added
- Added a `@DisableBetweenTimes` annotation to disable tests between specific times every day, with an optional `timezone` parameter
  to specify the timezone for time calculations that defaults to system default timezone if not specified.
- Added a `DisableBetweenTimesListener` to handle the `@DisableBetweenTimes` annotation and disable tests based on time ranges, and log the exclusions at INFO level.

### Changed
- Improved `ExcludeOnEnvListener`, `IncludeOnEnvListener` & `DisableBetweenDatesListener` logging so excluded tests are reported at INFO level to make environment-based filtering easier to diagnose.

## [1.4.1] - 2026-07-16
### Added
- Added optional `timezone` parameter to `@DisableBetweenDates` annotation to specify the timezone for date calculations.
  Defaults to system default timezone if not specified.

## [1.4.0] - 2026-04-21
### Added
- `@DisableBetweenDates` annotation to disable tests between specific dates.
- Added a review-code copilot prompt file.

### Changed
- Refactored EnumSourceListener.
- Moved failTestThatShouldNotRun() to TestUtils.

## [1.3.0] - 2026-02-04
### Added
- `@EnumSource` annotation to provide enum constants as parameters to test methods, similar to JUnit 5's `@EnumSource`.
- `EnumSourceListener` to handle the `@EnumSource` annotation and provide test values for parameterized tests.

## [1.2.0] - 2025-12-30
### Added
- `@CsvSource` annotation to provide a source for test values from CSV strings, similar to JUnit 5's `@CsvSource`.
- `CsvSourceListener` to handle the `@CsvSource` annotation and provide test values for parameterized tests.

### Changed
- Moved ValueSourceListener to a `io.github.cpjust.testng_annotations.listeners.annotation_transformers` package to group it with other annotation transformers.

## [1.1.1] - 2025-10-05

### Added
- `@NullSource` annotation to provide a null value as a source for test values, similar to JUnit 5's `@NullSource`.
- `@EmptySource` annotation to provide an empty value as a source for test values, similar to JUnit 5's `@EmptySource`.
- `@NullAndEmptySource` annotation to provide both null and empty values as sources for test values, similar to JUnit 5's `@NullAndEmptySource`.

## [1.1.0] - 2025-09-28

### Added
- `@ValueSource` annotation to provide a source for test values, just like JUnit 5's `@ValueSource`.
- `ValueSourceListener` to handle the `@ValueSource` annotation and provide test values for parameterized tests.

## [1.0.1] - 2025-09-19
### Added
- Support for CSV strings in `@IncludeOnEnv` and `@ExcludeOnEnv` annotations by a new `delimiter` attribute.
- A test that uses `@Test` priority to ensure that the `@IncludeOnEnv` and `@ExcludeOnEnv` work correctly with test priorities.

## [1.0.0] - 2025-08-05
Initial version.

Contains the following features:
- `@IncludeOnEnv` and `@ExcludeOnEnv` annotations for conditional test execution.
- `IncludeOnEnvListener` and `ExcludeOnEnvListener` to handle these annotations.
