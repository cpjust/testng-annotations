package io.github.cpjust.testng_annotations.listeners.annotation_transformers;

import io.github.cpjust.testng_annotations.annotations.DisableUntil;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class DisableUntilIT {
    private static final AtomicInteger ENABLED_TEST_INVOCATIONS = new AtomicInteger();

    @BeforeClass
    public void beforeClass() {
        ENABLED_TEST_INVOCATIONS.set(0);
    }

    @Test
    @DisableUntil(end = "2999-12-31", reason = "Example bug is not fixed")
    public void testBeforeEndDate_isSkipped() {
        throw new AssertionError("This test should be skipped by DisableUntilListener");
    }

    @Test
    @DisableUntil(end = "2000-01-01", reason = "This date has passed")
    public void testAfterEndDate_isEnabled() {
        ENABLED_TEST_INVOCATIONS.incrementAndGet();
    }

    @AfterClass(alwaysRun = true)
    public void verifyEnabledTestWasInvoked() {
        assertThat("A test after its end date should run", ENABLED_TEST_INVOCATIONS.get(), is(1));
    }
}
