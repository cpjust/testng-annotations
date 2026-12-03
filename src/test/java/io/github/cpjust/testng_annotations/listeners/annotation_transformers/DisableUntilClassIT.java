package io.github.cpjust.testng_annotations.listeners.annotation_transformers;

import io.github.cpjust.testng_annotations.annotations.DisableUntil;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeGroups;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

// Do not add @BeforeSuite/@AfterSuite or @BeforeTest/@AfterTest methods here: class-level @DisableUntil skips those
// configuration invocations too, and suite-/test-scoped hooks could cause unrelated integration tests to be skipped.
@DisableUntil(end = "2999-12-31", reason = "Example bug is not fixed")
public class DisableUntilClassIT {
    @BeforeClass
    public void beforeClass() {
        Assert.fail("This before class should be skipped by DisableUntilListener");
    }

    @BeforeGroups
    public void beforeGroups() {
        Assert.fail("This before group should be skipped by DisableUntilListener");
    }

    @BeforeMethod
    public void beforeMethod() {
        Assert.fail("This before method should be skipped by DisableUntilListener");
    }

    @Test
    public void testMethod() {
        Assert.fail("This test method should be skipped by DisableUntilListener");
    }

    @AfterMethod
    public void afterMethod() {
        Assert.fail("This after method should be skipped by DisableUntilListener");
    }

    @AfterGroups
    public void afterGroups() {
        Assert.fail("This after group method should be skipped by DisableUntilListener");
    }

    @AfterClass
    public void afterClass() {
        Assert.fail("This after class method should be skipped by DisableUntilListener");
    }
}
