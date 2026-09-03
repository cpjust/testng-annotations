package io.github.cpjust.testng_annotations.listeners.annotation_transformers;

import io.github.cpjust.testng_annotations.annotations.DisableBetweenTimes;
import io.github.cpjust.testng_annotations.util.TestNGMethodUtils;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * TestNG annotation listener that disables @Test methods when the current time falls inside any configured
 * {@link DisableBetweenTimes} ranges. The listener throws a SkipException or optionally sets {@code enabled=false}
 * on the TestNG annotation.
 *
 * <p>This listener is thread-safe and stateless, making it suitable for parallel test execution.</p>
 */
@Slf4j
public class DisableBetweenTimesListener extends DisableListenerBase implements IInvokedMethodListener {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_TIME;

    /**
     * Public no-arg constructor used by TestNG; uses system default clock.
     */
    public DisableBetweenTimesListener() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Package-private constructor for unit tests to inject a fixed clock.
     */
    DisableBetweenTimesListener(Clock clock) {
        super(clock);
    }

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        log.debug("Checking @DisableBetweenTimes on method {}.{}",
                method.getTestMethod().getRealClass().getSimpleName(), method.getTestMethod().getMethodName());

        boolean shouldDisable = isDisabledByAnnotation(TestNGMethodUtils.getMethod(method.getTestMethod()), true)
                || isDisabledByAnnotation(method.getTestMethod().getRealClass(), true);

        if (shouldDisable) {
            log.info("Skipped {}.{} via annotation @DisableBetweenTimes because time is between specified range",
                    method.getTestMethod().getRealClass().getSimpleName(), method.getTestMethod().getMethodName());
            throw new SkipException("Skipped via annotation @DisableBetweenTimes because time is between specified range");
        }
    }

    /**
     * This method is needed to support the use case where users want to set enabled=false instead of throwing SkipException.
     * Normally this would override the IAnnotationTransformer.transform() method, but since TestNG doesn't allow multiple transformers,
     * we have to create a separate method and not implement IAnnotationTransformer to do this in the same class as the
     * beforeInvocation logic, and instead IAnnotationTransformer.transform() is handled by AllAnnotationTransformers.
     *
     * @param annotation The TestNG annotation being transformed.
     * @param testClass  The test class.
     * @param testMethod The test method.
     */
    public void transform(ITestAnnotation annotation, Class<?> testClass, Method testMethod) {
        if (testMethod == null) {
            return; // nothing to do
        }

        boolean shouldDisable = isDisabledByAnnotation(testMethod, false)
                || isDisabledByAnnotation(testClass, false);

        if (shouldDisable) {
            log.info("Setting test '{}' enabled=false based on DisableBetweenTimes check", testMethod.getName());
            annotation.setEnabled(false);
        } else {
            log.debug("Test '{}' is not disabled based on DisableBetweenTimes check", testMethod.getName());
        }
    }

    /**
     * Checks if the given class has any @DisableBetweenTimes annotations that match the current time.
     *
     * @param clazz             The class to check for annotations.
     * @param withSkipException Whether to check for annotations that throw SkipException (true) or those that set enabled=false (false).
     * @return True if any matching annotation is found, false otherwise.
     */
    private boolean isDisabledByAnnotation(Class<?> clazz, boolean withSkipException) {
        return findMatchingAnnotation(clazz, DisableBetweenTimes.class,
                annotation -> (annotation.throwSkipException() == withSkipException) && isNowInRange(annotation)) != null;
    }

    /**
     * Checks if the given method has any @DisableBetweenTimes annotations that match the current time.
     *
     * @param method            The method to check for annotations.
     * @param withSkipException Whether to check for annotations that throw SkipException (true) or those that set enabled=false (false).
     * @return True if any matching annotation is found, false otherwise.
     */
    private boolean isDisabledByAnnotation(Method method, boolean withSkipException) {
        return findMatchingAnnotation(method, DisableBetweenTimes.class,
                annotation -> (annotation.throwSkipException() == withSkipException) && isNowInRange(annotation)) != null;
    }

    /**
     * Checks if the current time is within the range specified by the annotation.
     *
     * @param annotation The DisableBetweenTimes annotation to check.
     * @return True if the current time is between the start and end times (inclusive), false otherwise.
     * @throws DateTimeParseException If the start or end time is not in the expected format.
     * @throws IllegalArgumentException If the end time is before the start time or if the timezone is invalid.
     */
    private boolean isNowInRange(@NonNull DisableBetweenTimes annotation) {
        LocalTime now = getCurrentTime(annotation.timezone());

        LocalTime start = LocalTime.parse(annotation.start().trim(), FORMATTER);
        LocalTime end = LocalTime.parse(annotation.end().trim(), FORMATTER);

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(String.format(
                    "Invalid @DisableBetweenTimes annotation: start time '%s' must be before end time '%s'",
                    annotation.start(), annotation.end()));
        }

        // inclusive range
        return (!now.isBefore(start)) && (!now.isAfter(end));
    }
}
