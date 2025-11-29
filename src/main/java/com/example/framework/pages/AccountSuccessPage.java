package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AccountSuccessPage extends BasePage {

    private final By heading = By.cssSelector("#content h1");

    public AccountSuccessPage(WebDriver driver) {
        super(driver);
    }

    public String getHeading() {
        return driver.findElement(heading).getText();
    }
}