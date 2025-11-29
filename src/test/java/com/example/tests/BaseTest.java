package com.example.tests;

import com.example.framework.core.DriverFactory;
import com.example.framework.utils.ConfigReader;
import com.example.framework.utils.Log;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        Log.info("Setting up test");
        System.setProperty("browser", ConfigReader.getProperty("browser"));
        driver = DriverFactory.getDriver();
        driver.get(ConfigReader.getProperty("url"));
    }

    @AfterMethod
    public void tearDown() {
        Log.info("Tearing down test");
        DriverFactory.quitDriver();
    }
}