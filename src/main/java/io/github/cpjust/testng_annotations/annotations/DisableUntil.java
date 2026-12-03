package io.github.cpjust.testng_annotations.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Skips an annotated test method until the specified end date. The test is skipped while the current date is before
 * the end date, and is enabled again on the end date. Dates must be in ISO-8601 format (yyyy-MM-dd).
 *
 * <p>This annotation can be applied at the class or method level. When applied to a class, it skips all method
 * invocations in that class, including TestNG configuration methods such as {@code @BeforeMethod} and
 * {@code @AfterMethod}. Setup and teardown methods are therefore not run while the class is disabled. When applied
 * to a method, it skips that method's invocation.</p>
 *
 * <p>Dates are based on the specified time zone, or the system default time zone if not specified.</p>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisableUntil {
    /**
     * The date on which the test becomes enabled again, in ISO-8601 format (yyyy-MM-dd).
     *
     * @return End date string.
     */
    String end();

    /**
     * The time zone to use for date calculations. If empty, uses the system default time zone.
     *
     * @return Time zone string.
     */
    String timezone() default "";

    /**
     * The message to use when the test is skipped.
     *
     * @return Skip reason.
     */
    String reason() default "";
}
