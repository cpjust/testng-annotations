package io.github.cpjust.testng_annotations.listeners.annotation_transformers;

import io.github.cpjust.testng_annotations.annotations.DisableUntil;
import lombok.extern.slf4j.Slf4j;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import org.testng.SkipException;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * TestNG listener that skips invocations annotated with {@link DisableUntil} until the configured end date. A
 * class-level annotation applies to test and configuration method invocations in that class, so its setup and teardown
 * methods are skipped as well.
 */
@Slf4j
public class DisableUntilListener extends DisableListenerBase implements IInvokedMethodListener {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * Public no-arg constructor used by TestNG; uses the system default clock.
     */
    public DisableUntilListener() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Package-private constructor for unit tests to inject a fixed clock.
     *
     * @param clock The clock used to determine the current date.
     */
    DisableUntilListener(Clock clock) {
        super(clock);
    }

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        Method testMethod = method.getTestMethod().getConstructorOrMethod().getMethod();
        Class<?> testClass = method.getTestMethod().getRealClass();
        log.debug("Checking @DisableUntil on method {}.{}", testClass.getSimpleName(), testMethod.getName());

        DisableUntil disableUntil = findMatchingAnnotation(testMethod, DisableUntil.class, this::isBeforeEndDate);
        if (disableUntil == null) {
            disableUntil = findMatchingAnnotation(testClass, DisableUntil.class, this::isBeforeEndDate);
        }

        if (disableUntil != null) {
            log.info("Skipped {}.{} via @DisableUntil: {}",
                    testClass.getSimpleName(), testMethod.getName(), disableUntil.reason());
            throw new SkipException(disableUntil.reason());
        }
    }

    /**
     * Checks whether the current date is before the annotation's end date.
     *
     * @param annotation The annotation to check.
     * @return True if the current date precedes the end date.
     */
    private boolean isBeforeEndDate(DisableUntil annotation) {
        if (annotation == null) {
            return false;
        }

        LocalDate now = getCurrentDate(annotation.timezone());
        LocalDate end = LocalDate.parse(annotation.end().trim(), FORMATTER);
        return now.isBefore(end);
    }
}
