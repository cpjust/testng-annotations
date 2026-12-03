# testng-annotations
The testng-annotations project contains some extra annotations that are useful when running tests in TestNG.

## Requirements:
- Minimum Java version: 11
- TestNG 7.x
  - NOTE: TestNG upgraded to Java 11 starting from 7.6.0.
  - If you need to port this project to Java 8, you won't be able to go beyond TestNG 7.5.

## Quick Start

1. Add dependency:
```xml
<dependency>
    <groupId>io.github.cpjust</groupId>
    <artifactId>testng-annotations</artifactId>
    <version>1.5.0</version>
    <scope>test</scope>
</dependency>
```

2. Register listeners (pick one):
- Add to test class:
```java
@Listeners({IncludeOnEnvListener.class, ExcludeOnEnvListener.class, FailFastListener.class})
```
- OR add to `src/test/resources/META-INF/services/org.testng.ITestNGListener`:
```
io.github.cpjust.testng_annotations.listeners.IncludeOnEnvListener
io.github.cpjust.testng_annotations.listeners.ExcludeOnEnvListener
io.github.cpjust.testng_annotations.listeners.FailFastListener
io.github.cpjust.testng_annotations.listeners.annotation_transformers.AllAnnotationTransformers
```

3. Use annotations in tests:
```java
// Stop the suite immediately if setup fails
@BeforeSuite
@FailFast
public void verifyEnvironment() {
    if (!"ready".equals(System.getProperty("test.status"))) {
        throw new IllegalStateException("Environment not ready");
    }
}

// Skip in production
@ExcludeOnEnv("prod")
@Test
public void productionSafeTest() {
    // Won't run when -Denv=prod
}

// Only run in dev/qa
@IncludeOnEnv(value = {"dev", "qa"}, propertyName = "environment")
@Test
public void nonProductionTest() {
    // Only runs with -Denvironment=dev or -Denvironment=qa
}

// Using CSV string with delimiter
@ExcludeOnEnv(value = {"dev,qa,prod"}, delimiter = ",")
@Test
public void csvDelimitedTest() {
    // Won't run when -Denv=dev, -Denv=qa, or -Denv=prod
}

// Complex example with inheritance
@ExcludeOnEnv("ci")
public class BaseTest {
    // Class-wide exclusion
}

public class MyTests extends BaseTest {
    @IncludeOnEnv("staging")
    @Test // Combines class and method rules
    public void stagingOnlyTest() {
        // Runs if:
        // - Not in CI (-Denv=ci)
        // - In staging (-Denv=staging)
    }
}

// Using @ValueSource for parameterized tests
@Test
@ValueSource(strings = {"test1", "test2"})
public void testWithStrings(String value) {
    // Test runs twice, once with "test1" and once with "test2"
}

@Test
@ValueSource(ints = {1, 2, 3})
public void testWithInts(int value) {
    // Test runs three times with values 1, 2, and 3
}
```

## Annotations

### @FailFast
Marks a TestNG configuration or test method as the trigger for fail-fast behavior. When the annotated method fails,
subsequent TestNG tests and configuration methods in the same class (and in subclasses of that class) will be skipped,
even if they declare `alwaysRun = true`.

This scoped behavior prevents a failure in one test class from aborting unrelated test classes in the same suite. If you
want suite-wide fail-fast behavior, annotate a shared base class (for example a base suite class) so the trigger class
is the shared ancestor and skipping will apply to its subclasses (i.e. the whole suite hierarchy under that base).

Fail-fast failures are shared across threads within the same TestNG suite. Under parallel execution, methods that have
already started (or passed the listener check) cannot be interrupted; subsequent methods checked after the failure is
recorded will be skipped.

Example (class-scoped):
```java
@BeforeClass
@FailFast
public void ensureResource() {
    // If this fails, only methods in this class and subclasses will be skipped
}
```

Example (suite-scoped via shared base):
```java
@BeforeSuite
@FailFast
public void verifyEnvironment() {
    // Failing here will skip methods in the shared base class and its subclasses (broad scope)
}
```

### @ExcludeOnEnv
This annotation will exclude tests if the current environment (as defined by a Java property) matches one of the
environments to be excluded.  This annotation will not just mark a test as skipped, it will not even attempt to run the
test and the test will not appear in the list of tests that were run if the test was excluded.
NOTE: The environment names are compared case-insensitively.

**CSV string support:**  
You can use the `delimiter` attribute to split values in the `value` array as CSV strings. For example:
```java
@ExcludeOnEnv(value = {"dev,qa,prod"}, delimiter = ",")
```
This is equivalent to `@ExcludeOnEnv(value = {"dev", "qa", "prod"})`.

Ex. If a test is annotated with `@ExcludeOnEnv(value = {"Stage", "Prod"}, propertyName = "environment")` and you run
with the `-Denvironment=Prod` option, the test will be excluded.  If you omit the `propertyName` attribute, it will use
`"env"` as the default property to check.

Tests should be excluded using the following rules:

|                     | No class annotation: | Include by class: | Exclude by class: |
| ------------------- | -------------------- | ----------------- | ----------------- |
| No test annotation: |    INCLUDE           |   INCLUDE         |   EXCLUDE         |
| Include by test:    |    INCLUDE           |   INCLUDE         |   EXCLUDE         |
| Exclude by test:    |    EXCLUDE           |   EXCLUDE         |   EXCLUDE         |

### @IncludeOnEnv
This annotation will include tests if the current environment (as defined by a Java property) matches one of the
environments to be included.  This annotation will not just mark a test as skipped, it will not even attempt to run the
test and the test will not appear in the list of tests that were run if the test was not included.
NOTE: The environment names are compared case-insensitively.

**CSV string support:**  
You can use the `delimiter` attribute to split values in the `value` array as CSV strings. For example:
```java
@IncludeOnEnv(value = {"dev,qa,prod"}, delimiter = ",")
```
This is equivalent to `@IncludeOnEnv(value = {"dev", "qa", "prod"})`.

Ex. If a test is annotated with `@IncludeOnEnv(value = {"Stage", "Prod"}, propertyName = "environment")` and you run
with the `-Denvironment=Prod` option, the test will be included.  If you omit the `propertyName` attribute, it will use
`"env"` as the default property to check.

Tests should be included using the following rules:

|                     | No class annotation: | Include by class: | Exclude by class: |
| ------------------- | -------------------- | ----------------- | ----------------- |
| No test annotation: |    INCLUDE           |   INCLUDE         |   EXCLUDE         |
| Include by test:    |    INCLUDE           |   INCLUDE         |   INCLUDE         |
| Exclude by test:    |    EXCLUDE           |   EXCLUDE         |   EXCLUDE         |

### @ValueSource
Provides a simple way to parameterize tests with literal values. Similar to JUnit's ValueSource, this annotation runs the test method once for each provided value.
This annotation is less powerful than TestNG's native DataProvider, but is easier to use for simple cases, and keeps the test data with the test method.

Supported value types:
- `strings()`: String values
- `chars()`: Char values
- `booleans()`: Boolean values
- `bytes()`: Byte values
- `shorts()`: Short values
- `ints()`: Integer values
- `longs()`: Long values
- `floats()`: Float values
- `doubles()`: Double values
- `classes()`: Class values

**Requirements:**
- Test method must have exactly one parameter.
- Parameter type must match the value type being provided.
- At least one value must be provided.

**Example:**
```java
@Test
@ValueSource(strings = {"hello", "world"})
public void testStrings(String value) {
    assertNotNull(value);
}

@Test
@ValueSource(ints = {1, 2, 3})
public void testInts(int value) {
    assertTrue(value > 0);
}

@Test
@ValueSource(bytes = {1, 2})
public void testBytes(byte value) {
    // ...
}

@Test
@ValueSource(chars = {'a', 'b'})
public void testChars(char value) {
    // ...
}

@Test
@ValueSource(shorts = {10, 20})
public void testShorts(short value) {
    // ...
}

@Test
@ValueSource(floats = {1.5f, 2.5f})
public void testFloats(float value) {
    // ...
}

@Test
@ValueSource(classes = {String.class, Integer.class})
public void testClasses(Class<?> value) {
    // ...
}
```

---

### @NullSource

Indicates that the annotated test method should be invoked with a single `null` argument.  
This is useful for testing how your code handles `null` inputs.  
Similar to JUnit's `@NullSource`.

**Supported parameter types:** Any single-parameter test method (except primitive types like: int, long, double).

**Example:**
```java
@Test
@NullSource
public void testNullInput(String value) {
    assertNull(value);
}
```

---

### @EmptySource

Indicates that the annotated test method should be invoked with a single empty argument.  
This can be an empty String (`""`), empty array, or empty collection (e.g., `List`, `Set`, `Queue`, `Map`).  
Similar to JUnit's `@EmptySource`.

**Supported parameter types:**
- `String` (injects `""`)
- Array types (injects empty array)
- Collection types (`List`, `Set`, `Queue`, `Map` - injects empty instance)

**Example:**
```java
@Test
@EmptySource
public void testEmptyString(String value) {
    assertEquals("", value);
}

@Test
@EmptySource
public void testEmptyList(List<String> list) {
    assertTrue(list.isEmpty());
}
```

---

### @NullAndEmptySource

Indicates that the annotated test method should be invoked twice: once with `null` and once with an empty value (as described in `@EmptySource`).  
Equivalent to using both `@NullSource` and `@EmptySource` on the same method.  
Similar to JUnit's `@NullAndEmptySource`.

**Supported parameter types:** Same as `@EmptySource`.

**Example:**
```java
@Test
@NullAndEmptySource
public void testNullAndEmptyList(List<String> list) {
    // Runs twice: once with null, once with empty list
    if (list == null) {
        // handle null
    } else {
        assertTrue(list.isEmpty());
    }
}
```

---

#### Combining @NullSource, @EmptySource, @NullAndEmptySource, and @ValueSource

You can combine these annotations on a single test method to cover a wide range of input scenarios.  
The test will be invoked once for each unique value provided by the annotations (duplicates are removed).

**Example:**
```java
@Test
@NullSource
@EmptySource
@ValueSource(strings = {"foo", "bar"})
public void testAllCases(String value) {
    // Runs with: null, "", "foo", "bar"
}
```

Or, using `@NullAndEmptySource`:
```java
@Test
@NullAndEmptySource
@ValueSource(strings = {"foo"})
public void testNullEmptyAndFoo(String value) {
    // Runs with: null, "", "foo"
}
```

---

### @CsvSource
Provides a way to parameterize tests with comma-separated (CSV) values, similar to JUnit's CsvSource.
Each string in the value array represents a row of arguments for the test method. The default delimiter is a comma,
but you can specify a different delimiter if needed.

**Requirements:**
- Test method must have as many parameters as there are columns in each CSV row.
- At least one CSV row must be provided.
- Values can be quoted using single quotes (by default) to include delimiters or special characters as part of the value.
- Whitespace around unquoted values is trimmed.
- You cannot use a newline '\n', carriage return '\r' or the quote character as a delimiter.

**Parameters:**
- `value`: Array of CSV strings, each representing a row of arguments.
- `delimiter`: (Optional) The delimiter character to use (default is ',').
- `quoteCharacter`: (Optional) The character used to quote values (default is single quote `'`).
- `trimWhitespace`: (Optional) Whether to trim whitespace around unquoted values (default is true).

**Examples:**

```java
@Test
@CsvSource({"foo,bar", "baz,qux"})
public void testWithTwoStrings(String a, String b) {
    // Runs twice: ("foo", "bar") and ("baz", "qux")
}

@Test
@CsvSource(value = {"1;2", "3;4"}, delimiter = ';')
public void testWithIntsAsStrings(String a, String b) {
    // Runs twice: ("1", "2") and ("3", "4")
}

@Test
@CsvSource({"'hello, world',42"})
public void testWithQuotedComma(String a, String b) {
    // Runs once: ("hello, world", "42")
}
```

---

### EnumSource Annotation

The `@EnumSource` annotation allows you to provide enum constants as parameters to your test methods. This is useful for parameterized tests where you want to test all or specific constants of an enum.

#### Example Usage

```java
@Listeners(EnumSourceListener.class)
public class MyEnumTests {

    private enum MyEnum {
        CONSTANT_ONE,
        CONSTANT_TWO,
        CONSTANT_THREE
    }

    @Test
    @EnumSource(MyEnum.class)
    public void testAllEnumConstants(MyEnum value) {
        // Test logic here
    }

    @Test
    @EnumSource(value = MyEnum.class, names = {"CONSTANT_ONE", "CONSTANT_TWO"})
    public void testSpecificEnumConstants(MyEnum value) {
        // Test logic here
    }
}
```

NOTE: The test method parameter must be declared with the exact enum type specified in `@EnumSource` (for example, `MyEnum`). Supertypes such as `java.lang.Enum` or `java.lang.Object` are not supported.

#### Modes: `mode()` (INCLUDE | EXCLUDE | MATCH_ANY | MATCH_ALL)

`@EnumSource` supports an optional `mode()` property that changes how the `names()` values are interpreted. The default is `Mode.INCLUDE` which preserves the previous behavior.

- `INCLUDE` (default): Treat `names()` as exact constant names to include. If `names()` is empty then all enum constants are included.

  Example (include two specific constants):
  ```java
  @EnumSource(value = MyEnum.class, names = {"CONSTANT_ONE", "CONSTANT_TWO"}, mode = EnumSource.Mode.INCLUDE)
  public void includeConstants(MyEnum value) { }
  ```

- `EXCLUDE`: Treat `names()` as exact constant names to exclude. If `names()` is empty no constants are excluded (i.e., all constants are provided).

  Example (exclude one constant):
  ```java
  @EnumSource(value = MyEnum.class, names = {"CONSTANT_ONE"}, mode = EnumSource.Mode.EXCLUDE)
  public void excludeConstants(MyEnum value) { }
  ```

- `MATCH_ANY`: Treat each entry in `names()` as a Java regular expression. A constant is included if at least one pattern matches its name. If `names()` is empty all constants are included.

  Example (match any constant whose name starts with "CONSTANT_O" or "CONSTANT_T" followed by any two characters):
  ```java
  @EnumSource(value = MyEnum.class, names = {"^CONSTANT_O??$", "^CONSTANT_T??$"}, mode = EnumSource.Mode.MATCH_ANY)
  public void matchAnyRegex(MyEnum value) { }
  ```

- `MATCH_ALL`: Treat each entry in `names()` as a Java regular expression. A constant is included only if every pattern matches its name. If `names()` is empty all constants are included.

  Example (a name must match both patterns):
  ```java
  @EnumSource(value = MyEnum.class, names = {"CONSTANT_.*", ".*_THREE"}, mode = EnumSource.Mode.MATCH_ALL)
  public void matchAllRegex(MyEnum value) { }
  ```

Notes about regex and behavior:
- `MATCH_ANY` and `MATCH_ALL` use Java regular expressions (`java.util.regex.Pattern`). The matching implementation uses `Pattern.matcher(name).find()` which allows substring matches; if you need a full-match use `^` and `$` anchors in your pattern.
- Regular expression evaluation is case-sensitive by default (use `(?i)` if you need case-insensitive matching).
- If a provided pattern is syntactically invalid a `IllegalArgumentException` is thrown when the data provider is created.
- Empty `names()` is treated as "no filtering" for all modes (INCLUDE => include all; EXCLUDE => exclude none; MATCH_* => include all).

---

### @DisableBetweenTimes

Disables a test every day when the current time falls between two specified times (inclusive). This is useful for temporarily
disabling tests during specific hours, such as maintenance windows or performance testing hours.

Times must be in ISO-8601 format: `HH:mm:ss`

This annotation can be applied at the class or method level. Method-level annotations take precedence over class-level annotations.
NOTE: Using different `throwSkipException` values at class and method levels can lead to confusing results of either skipped or disabled tests,
so it's recommended to use the same value for all annotations in a class hierarchy to avoid confusion.

**Parameters:**
- `start`: The start time (inclusive) in ISO-8601 format (HH:mm:ss).
- `end`: The end time (inclusive) in ISO-8601 format (HH:mm:ss).
- `throwSkipException`: (Optional) Whether to skip the test by throwing a SkipException (true, default) or to disable it by setting
  enabled=false in the @Test annotation (false).
  - `true` (default): Test is skipped and marked as "skipped" in TestNG reports.
  - `false`: Test is disabled and does not appear in test results (useful if you don't want tests counted as skipped).
- `timezone`: (Optional) The time zone to use for time calculations. If empty, uses the system default time zone. Must be a valid time zone ID,
  such as "UTC", "America/New_York", or "+01:00" (offset format).

**Example: Single time range**
```java
@Test
@DisableBetweenTimes(start = "09:00:00", end = "17:00:00")
public void businessHoursMaintenanceTest() {
    // This test will not run between 9 AM and 5 PM every day.
}
```

**Example: Multiple time ranges (repeatable annotation)**
```java
@Test
@DisableBetweenTimes(start = "00:00:00", end = "06:00:00")
@DisableBetweenTimes(start = "18:00:00", end = "23:59:59")
public void businessHoursOnlyTest() {
    // This test will be disabled from midnight to 6 AM and from 6 PM to midnight.
}
```

**Example: Class-level annotation**
```java
@DisableBetweenTimes(start = "09:00:00", end = "17:00:00")
public class BusinessHoursTests {
    
    @Test
    public void testOne() {
        // Disabled during business hours (9 AM to 5 PM).
    }
    
    @Test
    public void testTwo() {
        // Also disabled during business hours.
    }
}
```

**Example: Method-level overrides class-level**
```java
@DisableBetweenTimes(start = "09:00:00", end = "17:00:00")
public class BusinessHoursMaintenance {
    
    @Test
    public void regularTest() {
        // Disabled during business hours (9 AM to 5 PM)
    }
    
    @Test
    @DisableBetweenTimes(start = "12:00:00", end = "13:00:00")
    public void neverDuringLunchTest() {
        // Method-level annotation overrides class-level
        // This test is only disabled during lunch time (noon to 1 PM).
    }
}
```

**Example: Disabling with custom time zone and enabled=false instead of SkipException**
```java
@Test
@DisableBetweenTimes(start = "09:00:00", end = "17:00:00", timezone="America/New_York", throwSkipException = false)
public void silentDisableTestWithTimezone() {
    // This test will be disabled from 9 AM to 5 PM every day, based on America/New_York time zone.
    // This test will not appear in test results and won't be marked as "skipped"
    // Instead, it will be disabled in the TestNG annotation itself.
}
```

---

### @DisableBetweenDates

Disables a test when the current date falls between two specified dates (inclusive). This is useful for temporarily disabling tests during specific periods, such as maintenance windows, holidays, or scheduled downtime.

Dates must be in ISO-8601 format: `yyyy-MM-dd`

This annotation can be applied at the class or method level. Method-level annotations take precedence over class-level annotations.
NOTE: Using different `throwSkipException` values at class and method levels can lead to confusing results of either skipped or disabled tests,
so it's recommended to use the same value for all annotations in a class hierarchy to avoid confusion.

**Parameters:**
- `start`: The start date (inclusive) in ISO-8601 format (yyyy-MM-dd).
- `end`: The end date (inclusive) in ISO-8601 format (yyyy-MM-dd).
- `throwSkipException`: (Optional) Whether to skip the test by throwing a SkipException (true, default) or to disable it by setting enabled=false in the @Test annotation (false).
  - `true` (default): Test is skipped and marked as "skipped" in TestNG reports.
  - `false`: Test is disabled and does not appear in test results (useful if you don't want tests counted as skipped).

**Example: Single date range**
```java
@Test
@DisableBetweenDates(start = "2025-12-15", end = "2025-12-31")
public void holidayMaintenanceTest() {
    // This test will not run between December 15 and December 31, 2025.
}
```

**Example: Multiple date ranges (repeatable annotation)**
```java
@Test
@DisableBetweenDates(start = "2025-07-01", end = "2025-07-31")
@DisableBetweenDates(start = "2025-12-15", end = "2025-12-31")
public void maintenanceWindowTest() {
    // This test will be disabled during July 1-31 and December 15-31, 2025.
}
```

**Example: Class-level annotation**
```java
@DisableBetweenDates(start = "2025-06-15", end = "2025-06-30")
public class SummerMaintenanceTests {
    
    @Test
    public void testOne() {
        // Disabled during the specified period.
    }
    
    @Test
    public void testTwo() {
        // Also disabled during the specified period.
    }
}
```

**Example: Method-level overrides class-level**
```java
@DisableBetweenDates(start = "2025-01-01", end = "2025-12-31")
public class MaintenanceYear {
    
    @Test
    public void regularTest() {
        // Disabled for the entire year 2025
    }
    
    @Test
    @DisableBetweenDates(start = "2025-06-01", end = "2025-06-30")
    public void summerOnlyTest() {
        // Method-level annotation overrides class-level
        // This test is only disabled during June 2025.
    }
}
```

**Example: Disabling with custom time zone and enabled=false instead of SkipException**
```java
@Test
@DisableBetweenDates(start = "2025-01-01", end = "2025-01-07", timezone="UTC", throwSkipException = false)
public void silentDisableTestWithTimezone() {
    // This test will be disabled from January 1 to January 7, 2025, based on UTC time zone.
    // Ex. If your local time zone is UTC-5, the test will be disabled starting at 7:00 PM local time on December 31, 2024,
    // and will be enabled again at 7:00 PM local time on January 7, 2025.
    // This test will not appear in test results and won't be marked as "skipped"
    // Instead, it will be disabled in the TestNG annotation itself.
}
```

### @DisableUntil

Temporarily skips a test until a specified date, then automatically enables it on that date. This is useful for tests
blocked by an unresolved bug: if the bug is still present when the test is re-enabled, move the end date forward.

Dates must be in ISO-8601 format: `yyyy-MM-dd`. The annotation can be applied at the class or method level. It skips
the test only when the current date in the selected time zone is before `end`; the test is enabled on the end date.
When applied at the class level, it skips all method invocations in the class, including TestNG configuration methods
such as `@BeforeMethod` and `@AfterMethod`. Those setup and teardown methods do not run while the class is disabled.

**Parameters:**
- `end`: The date on which the test becomes enabled again (required).
- `timezone`: (Optional) Time zone for date calculations; defaults to the system time zone.
- `reason`: (Optional) Message used for the `SkipException`; defaults to an empty string.

```java
@Test
@DisableUntil(end = "2026-09-01", timezone = "UTC", reason = "Re-enable when issue #123 is fixed")
public void testBlockedByBug() {
    // Skipped before September 1, 2026; runs on or after that date.
}
```

---

## ⚠️ Annotation Combination Restrictions

**You cannot combine `@CsvSource` with any ValueSource annotation (`@ValueSource`, `@NullSource`, `@EmptySource`, or `@NullAndEmptySource`) on the same test method.**

**You also cannot specify a `dataProvider` in the `@Test` annotation if you use any of `@CsvSource`, `@ValueSource`, `@NullSource`, `@EmptySource`, or `@NullAndEmptySource` on the same method.**

If a test method is annotated with both `@CsvSource` and any ValueSource annotation, or with a `dataProvider` and any of these source annotations, an error will occur and the test will not run.
This is to prevent confusion, as only one data source can be used per test method.

**Example (not allowed):**
```java
@Test(dataProvider = "intProvider")
@ValueSource(ints = {1, 2, 3})
public void testValueSourceAndDataProvider_throwsException(int value) { ... } // This will cause an error

@Test
@CsvSource({"foo,bar"})
@ValueSource(strings = {"baz"})
public void testWithBoth(String value) { ... } // This will cause an error
```

**To fix:** Use only one of the annotations or dataProvider per test method.

---

## Listeners:

### AllAnnotationTransformers
This is a single listener that combines the functionality of all the annotation transformers in this project, including
`ExcludeOnEnvListener`, `IncludeOnEnvListener`, `CsvSourceListener`, `DisableBetweenDatesListener`, and `DisableBetweenTimesListener`.
If you want to use all the features of this project, you can simply register this one listener instead of registering each individual listener.
`DisableUntilListener` is an invoked-method listener, so register it separately when using `@DisableUntil`.

### ExcludeOnEnvListener
This is the listener for TestNG tests that are annotated with `@ExcludeOnEnv`.
To register this listener, either define it in the `src/test/resources/META-INF/services/org.testng.ITestNGListener`
file (by adding `io.github.cpjust.testng_annotations.listeners.ExcludeOnEnvListener` to the file)
or add the `@Listeners({ExcludeOnEnvListener.class})` annotation to the test class.

### IncludeOnEnvListener
This is the listener for TestNG tests that are annotated with `@IncludeOnEnv`.
To register this listener, either define it in the `src/test/resources/META-INF/services/org.testng.ITestNGListener`
file (by adding `io.github.cpjust.testng_annotations.listeners.IncludeOnEnvListener` to the file)
or add the `@Listeners({IncludeOnEnvListener.class})` annotation to the test class.

### CsvSourceListener
This is the listener for TestNG tests that are annotated with `@CsvSource`.
To register this listener, either define it in the `src/test/resources/META-INF/services/org.testng.ITestNGListener`
file (by adding `io.github.cpjust.testng_annotations.listeners.annotation_transformers.CsvSourceListener` to the file)
or add the listener to the testng.xml file.

### DisableBetweenTimesListener
This is the listener for TestNG tests that are annotated with `@DisableBetweenTimes`.
To register this listener, either define it in the `src/test/resources/META-INF/services/org.testng.ITestNGListener`
file (by adding `io.github.cpjust.testng_annotations.listeners.annotation_transformers.DisableBetweenTimesListener` to the file)
or add the `@Listeners({DisableBetweenTimesListener.class})` annotation to the test class.

**Registration options: (pick one)**
- Add to `src/test/resources/META-INF/services/org.testng.ITestNGListener`:
```
io.github.cpjust.testng_annotations.listeners.annotation_transformers.DisableBetweenTimesListener
```
- OR add to the test class:
```java
@Listeners({DisableBetweenTimesListener.class})
```

**Behavior:**
- By default, tests matching the time range are skipped by throwing a `SkipException`, which marks them as "skipped" in TestNG reports.
- If `throwSkipException=false` is set on the `@DisableBetweenTimes` annotation, you must use the `AllAnnotationTransformers` listener
  to disable the test by setting `enabled=false` instead, which prevents the test from appearing in results at all.
- Times are evaluated every day using the specified time zone, or the system default time zone if not specified.
- Both class-level and method-level annotations are checked; method-level annotations take precedence.
- Multiple `@DisableBetweenTimes` annotations on the same test are supported (repeatable annotation). If the current time falls within any of the ranges,
  the test will be disabled.

### DisableBetweenDatesListener
This is the listener for TestNG tests that are annotated with `@DisableBetweenDates`.
To register this listener, either define it in the `src/test/resources/META-INF/services/org.testng.ITestNGListener`
file (by adding `io.github.cpjust.testng_annotations.listeners.annotation_transformers.DisableBetweenDatesListener` to the file)
or add the `@Listeners({DisableBetweenDatesListener.class})` annotation to the test class.

**Registration options: (pick one)**
- Add to `src/test/resources/META-INF/services/org.testng.ITestNGListener`:
```
io.github.cpjust.testng_annotations.listeners.annotation_transformers.DisableBetweenDatesListener
```
- OR add to the test class:
```java
@Listeners({DisableBetweenDatesListener.class})
```

**Behavior:**
- By default, tests matching the date range are skipped by throwing a `SkipException`, which marks them as "skipped" in TestNG reports.
- If `throwSkipException=false` is set on the `@DisableBetweenDates` annotation, you must use the `AllAnnotationTransformers` listener
  to disable the test by setting `enabled=false` instead, which prevents the test from appearing in results at all.
- Dates are evaluated using the specified time zone, or the system default time zone if not specified.
- Both class-level and method-level annotations are checked; method-level annotations take precedence.
- Multiple `@DisableBetweenDates` annotations on the same test are supported (repeatable annotation). If the current date falls within any of the ranges,
  the test will be disabled.

### DisableUntilListener
This is the listener for TestNG tests annotated with `@DisableUntil`. Register it in the
`src/test/resources/META-INF/services/org.testng.ITestNGListener` file or add
`@Listeners({DisableUntilListener.class})` to the test class.

**Behavior:**
- Tests are skipped with a `SkipException` whose message is the annotation's `reason`.
- Method-level annotations skip that method's invocation. A class-level annotation skips every method invocation in
  the class, including `@Before*` and `@After*` configuration methods; setup and teardown do not run.
- The test is skipped while the current local date is before `end`, and is enabled starting on `end`.
- The specified time zone is used for date calculations; if omitted, the system default time zone is used.

### ValueSourceListener
This is the listener for TestNG tests that are annotated with `@ValueSource`, `@NullSource`, `@EmptySource` and `@NullAndEmptySource`.
To register this listener, do one of the following:

**Registration options: (pick one)**
- Add to `src/test/resources/META-INF/services/org.testng.ITestNGListener` (RECOMMENDED):
```
io.github.cpjust.testng_annotations.listeners.annotation_transformers.ValueSourceListener
```
- or register it in the testng.xml file.  Ex.

```xml

<listeners>
    <listener class-name="io.github.cpjust.testng_annotations.listeners.annotation_transformers.ValueSourceListener"/>
</listeners>
```

**Usage notes:**
- The listener automatically provides the correct data provider for methods annotated with `@ValueSource`.
- If you do not register the listener globally, you must specify the data provider in your @Test annotation:
  ```java
  @Test(dataProvider = "valueSourceProvider", dataProviderClass = ValueSourceListener.class)
  @ValueSource(strings = {"foo", "bar"})
  public void testWithStrings(String value) { ... }
  ```
- If registered globally, you can simply use `@Test` and `@ValueSource` together.
- You cannot register this listener in the `@Listeners` annotation.

---

### Combining CsvSourceListener and ValueSourceListener
You cannot register both listeners in the `src/test/resources/META-INF/services/org.testng.ITestNGListener` file.
To use both, you must register `io.github.cpjust.testng_annotations.listeners.annotation_transformers.AllAnnotationTransformers` in the file instead,
which will delegate to both listeners.

## Notes on annotation implementations:
After implementing the IAnnotationTransformer & IMethodInterceptor interfaces, getting TestNG to actually run them was tricky.
- IAnnotationTransformer only executes if it's defined in the `src/test/resources/META-INF/services/org.testng.ITestNGListener` file.
- IMethodInterceptor executes if it's defined in the `src/test/resources/META-INF/services/org.testng.ITestNGListener` file or
  if you add the `@Listeners({ExcludeOnEnvListener.class})` annotation to the test class.
- The `env` system property is only picked up if defined with `-Denv` on the command line or in the `@BeforeSuite`, but not with `@BeforeClass`.

---

## Building and deploying:
To just build, run `mvn clean install`

To build with signed artifacts, run `mvn clean install -Psign-artifacts`

You should follow the instructions on https://central.sonatype.org/publish/publish-maven/#gpg-signed-components if you run into problems.
You may need to add configuration similar to the following to your `settings.xml` file:

```xml
<profiles>
  <profile>
    <id>testng_annotations_profile_id</id>
    <activation>
      <activeByDefault>true</activeByDefault>
    </activation>
    <properties>
      <gpg.executable>gpg</gpg.executable>
      <gpg.passphrase>xxx your passphrase here xxx</gpg.passphrase>
      <gpg.keyname>0x12345678</gpg.keyname>
    </properties>
  </profile>
</profiles>
```

Where the value of the `gpg.keyname` is found in the 'sig 3' line of the output of this command: `gpg --list-signatures --keyid-format 0xshort`

NOTE: If the signing fails with a "Bad passphrase" error, and you have the right passphrase and keyname, you may need to also set a
`MAVEN_GPG_PASSPHRASE` environment variable to your passphrase value.  Ex. `export MAVEN_GPG_PASSPHRASE="your passphrase"`

Deploy with `mvn clean deploy -Psign-artifacts`

## Troubleshooting

| Issue | Solution |
|-------|-----------------------------------------------------------------------------------------------------------------------------------------|
| Listeners not working | Verify registration via either:<br>- `@Listeners` annotation on test class, OR<br>- `META-INF/services/org.testng.ITestNGListener` file |
| Environment not detected | Set properties:<br>- Via command line: `-Denv=value`<br>- In `@BeforeSuite` method<br>Note: `@BeforeClass` is too late! |
| Unexpected test execution | Check annotation precedence rules above<br>Verify property name matches in annotations |
| IllegalArgumentException | Verify you aren't passing a blank or empty string as tha `value` or `propertyName` annotation properties |
| Signing failures | 1. Verify GPG is installed<br>2. Set `MAVEN_GPG_PASSPHRASE` env var<br>3. Check `settings.xml` config |
| The @Test priority attribute is ignored | This is a bug in TestNG versions below 7.5 |
| Other issues | Try upgrading/downgrading TestNG version<br>Check Java version compatibility |

## Best Practices

1. **Consistent Environments**:
  - Standardize on a property name (e.g. always use "env")
  - Document expected values (dev, qa, prod)

2. **Annotation Strategy**:
  - Use class-level for broad rules
  - Method-level for exceptions
  - Avoid mixing @Include and @Exclude
  - Do not use @ValueSource and TestNG DataProvider on the same method

3. **Debugging**:
```java
@BeforeSuite
public void logEnvironment() {
    System.getProperties().forEach((k,v) ->
        log.info("Prop: {}={}", k, v));
}
```

4. **CI Integration**:
```yaml
# Sample GitHub Actions
jobs:
  test:
    env:
      ENV: ci
    steps:
      - run: mvn test -Denv=$ENV
```
