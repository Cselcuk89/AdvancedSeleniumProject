package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;
import java.util.function.Supplier;
import org.openqa.selenium.WebElement;

/**
 * Simple page to verify success after registration/login.
 */
public class AccountSuccessPage extends BasePage {
    private final Supplier<WebElement> heading = element(By.cssSelector("#content h1"));

    public AccountSuccessPage(WebDriver driver) {
        super(driver);
    }

    public String getHeading() {
        return getText().apply(heading);
    }
}