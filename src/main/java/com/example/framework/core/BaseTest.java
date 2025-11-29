package com.example.framework.core;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;
import org.testng.ITestResult;
import com.example.framework.listeners.TestListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * BaseTest sets up and tears down driver. Tests extend this.
 */
public abstract class BaseTest {
    protected WebDriver driver;
    protected final Logger logger = LogManager.getLogger(this.getClass());

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(/*String browser*/) {
        driver = DriverFactory.getDriver();
        // load properties as system properties for pages to use
        System.setProperty("base.url", System.getProperty("base.url", "https://tutorialsninja.com/demo"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        DriverFactory.quitDriver();
    }
}