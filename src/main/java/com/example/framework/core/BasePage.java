package com.example.framework.core;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.function.Consumer;
import com.example.framework.utils.WaitUtils;

/**
 * BasePage with functional helpers:
 * - element(locator) returns Supplier<WebElement> (lazy)
 * - click(), type(), getText() return functional primitives.
 *
 * This illustrates functional programming patterns in Java for UI actions.
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final int explicitWait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.explicitWait = Integer.parseInt(
                System.getProperty("explicit.wait", "10")
        );
    }

    protected Supplier<WebElement> element(By locator) {
        return () -> WaitUtils.waitForVisible(driver, locator, explicitWait);
    }

    protected Consumer<Supplier<WebElement>> click() {
        return supplier -> supplier.get().click();
    }

    protected Function<Supplier<WebElement>, Consumer<String>> type() {
        return supplier -> text -> {
            WebElement e = supplier.get();
            e.clear();
            e.sendKeys(text);
        };
    }

    protected Function<Supplier<WebElement>, String> getText() {
        return supplier -> supplier.get().getText();
    }

    protected void openUrl(String url) {
        driver.get(url);
    }
}