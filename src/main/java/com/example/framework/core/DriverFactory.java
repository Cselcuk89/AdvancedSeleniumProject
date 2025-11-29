package com.example.framework.core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Thread-safe DriverFactory. Expandable to other browsers via factory pattern.
 */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final Logger logger = LogManager.getLogger(DriverFactory.class);


    private DriverFactory() {}

    public static WebDriver getDriver() {
        if (DRIVER.get() == null) {
            initDriver();
        }
        return DRIVER.get();
    }

    private static void initDriver() {
        String browser = System.getProperty("browser", "chrome");
        String gridUrl = System.getProperty("grid.url");

        logger.info("Initializing WebDriver for browser: {}", browser);

        try {
            if (gridUrl != null && !gridUrl.isEmpty()) {
                logger.info("Using Selenium Grid at: {}", gridUrl);
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--start-maximized");
                options.addArguments("--disable-infobars");
                DRIVER.set(new RemoteWebDriver(new URL(gridUrl), options));

            } else {
                logger.info("Using local WebDriver");
                switch (browser.toLowerCase()) {
                    case "chrome":
                    default:
                        WebDriverManager.chromedriver().setup();
                        ChromeOptions options = new ChromeOptions();
                        options.addArguments("--start-maximized");
                        options.addArguments("--disable-infobars");
                        DRIVER.set(new ChromeDriver(options));
                        break;
                }
            }
        } catch (MalformedURLException e) {
            logger.error("Failed to initialize remote WebDriver", e);
            throw new RuntimeException(e);
        }


        WebDriver driver = DRIVER.get();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        logger.info("WebDriver initialized successfully");
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            logger.info("Quitting WebDriver");
            driver.quit();
            DRIVER.remove();
            logger.info("WebDriver quit successfully");
        }
    }
}