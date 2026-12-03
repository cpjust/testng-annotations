package io.github.cpjust.testng_annotations.listeners.annotation_transformers;

import io.github.cpjust.testng_annotations.annotations.DisableUntil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.testng.IInvokedMethod;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.internal.ConstructorOrMethod;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DisableUntilListenerTest {
    private static final String SKIP_REASON = "Bug is not fixed";
    private static final Instant FIXED_INSTANT = Instant.parse("2026-02-16T00:30:00Z");

    @SuppressWarnings("java:S1186")
    static class MethodAnnotatedCases {
        @DisableUntil(end = "2026-02-17", reason = SKIP_REASON)
        public void beforeEndDate() {
        }

        @DisableUntil(end = "2026-02-17")
        public void beforeEndDateWithoutOptionalParameters() {
        }

        @DisableUntil(end = "2026-02-16", reason = SKIP_REASON)
        public void onEndDate() {
        }

        @DisableUntil(end = "2026-02-15", reason = SKIP_REASON)
        public void afterEndDate() {
        }

        @DisableUntil(end = "2026-02-16", timezone = "-11:00", reason = SKIP_REASON)
        public void beforeEndDateInTimezone() {
        }

        @DisableUntil(end = "invalid-date", reason = SKIP_REASON)
        public void invalidEndDate() {
        }

        @DisableUntil(end = "2026-02-17", timezone = "invalid", reason = SKIP_REASON)
        public void invalidTimezone() {
        }

        public void noAnnotation() {
        }
    }

    @DisableUntil(end = "2026-02-17", reason = "Class-level bug is not fixed")
    @SuppressWarnings("java:S1186")
    static class ClassAnnotatedCase {
        public void classDisabled() {
        }
    }

    @ParameterizedTest(name = "{1} throws SkipException with its configured reason")
    @MethodSource("annotationsThatShouldSkip")
    void beforeInvocation_whenBeforeEndDate_throwsSkipExceptionWithReason(
            Class<?> testClass, String methodName, String expectedReason, String assertThrowsMessage) throws Exception {
        DisableUntilListener listener = new DisableUntilListener(fixedClock(ZoneId.of("UTC")));
        IInvokedMethod invokedMethod = mockInvokedMethod(testClass, methodName);

        SkipException exception = assertThrows(SkipException.class,
                () -> listener.beforeInvocation(invokedMethod, mock(ITestResult.class)),
                assertThrowsMessage);

        assertEquals(expectedReason, exception.getMessage(), "The annotation reason should be the skip message");
    }

    /**
     * Provides test cases for methods that should be skipped due to @DisableUntil annotations before their end date.
     *
     * @return A stream of arguments containing the test class, method name, expected skip reason, and assertion message.
     */
    static Stream<Arguments> annotationsThatShouldSkip() {
        return Stream.of(
                Arguments.of(MethodAnnotatedCases.class, "beforeEndDate", SKIP_REASON, "A test before its end date should be skipped"),
                Arguments.of(MethodAnnotatedCases.class, "beforeEndDateWithoutOptionalParameters", "", "A test with only the required end date should be skipped"),
                Arguments.of(MethodAnnotatedCases.class, "beforeEndDateInTimezone", SKIP_REASON, "The annotation time zone should be used to calculate the current date"),
                Arguments.of(ClassAnnotatedCase.class, "classDisabled", "Class-level bug is not fixed", "A class-level annotation should disable its tests")
        );
    }

    @ParameterizedTest(name = "{0} does not cause a skip")
    @MethodSource("annotationsThatShouldNotSkip")
    void beforeInvocation_whenAnnotationIsInactiveOrMissing_doesNotSkip(String methodName) throws Exception {
        DisableUntilListener listener = new DisableUntilListener(fixedClock(ZoneId.of("UTC")));
        IInvokedMethod invokedMethod = mockInvokedMethod(MethodAnnotatedCases.class, methodName);

        assertDoesNotThrow(() -> listener.beforeInvocation(invokedMethod, mock(ITestResult.class)),
                String.format("A test with method '%s' should not be skipped", methodName));
    }

    /**
     * Provides test cases for methods that should not be skipped, including those on the end date, after the end date, or without the annotation.
     *
     * @return A stream of arguments containing the method names.
     */
    static Stream<Arguments> annotationsThatShouldNotSkip() {
        return Stream.of(
                Arguments.of("onEndDate"),
                Arguments.of("afterEndDate"),
                Arguments.of("noAnnotation")
        );
    }

    @ParameterizedTest(name = "{0} reports {1}")
    @MethodSource("invalidAnnotations")
    void beforeInvocation_whenAnnotationHasInvalidValue_throwsExpectedException(
            String methodName, Class<? extends Throwable> expectedException, String assertThrowsMessage) throws Exception {
        DisableUntilListener listener = new DisableUntilListener(fixedClock(ZoneId.of("UTC")));
        IInvokedMethod invokedMethod = mockInvokedMethod(MethodAnnotatedCases.class, methodName);

        assertThrows(expectedException,
                () -> listener.beforeInvocation(invokedMethod, mock(ITestResult.class)),
                assertThrowsMessage);
    }

    /**
     * Provides test cases for annotations with invalid values, such as an invalid end date or time zone.
     *
     * @return A stream of arguments containing the method name, expected exception class, and assertion message.
     */
    static Stream<Arguments> invalidAnnotations() {
        return Stream.of(
                Arguments.of("invalidEndDate", DateTimeParseException.class, "An invalid end date should throw a DateTimeParseException"),
                Arguments.of("invalidTimezone", IllegalArgumentException.class, "An invalid time zone should throw an IllegalArgumentException")
        );
    }

    /**
     * Creates a fixed clock for testing purposes.
     *
     * @param zone The time zone to use for the clock.
     * @return A fixed clock set to a specific instant in the given time zone.
     */
    private static Clock fixedClock(ZoneId zone) {
        return Clock.fixed(FIXED_INSTANT, zone);
    }

    /**
     * Mocks an IInvokedMethod for testing purposes.
     *
     * @param testClass  The class containing the test method.
     * @param methodName The name of the test method.
     * @return A mocked IInvokedMethod representing the specified test method.
     * @throws Exception If the specified method cannot be found.
     */
    private static IInvokedMethod mockInvokedMethod(Class<?> testClass, String methodName) throws Exception {
        Method javaMethod = testClass.getMethod(methodName);
        IInvokedMethod invokedMethod = mock(IInvokedMethod.class);
        ITestNGMethod testMethod = mock(ITestNGMethod.class);

        when(invokedMethod.getTestMethod()).thenReturn(testMethod);
        when(testMethod.getConstructorOrMethod()).thenReturn(new ConstructorOrMethod(javaMethod));
        when(testMethod.getRealClass()).thenReturn(testClass);
        when(testMethod.getMethodName()).thenReturn(methodName);

        return invokedMethod;
    }
}
