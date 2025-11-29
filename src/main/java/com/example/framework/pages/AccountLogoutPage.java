package com.example.framework.pages;

import com.example.framework.core.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AccountLogoutPage extends BasePage {

    private final By heading = By.cssSelector("#content h1");
    private final By continueBtn = By.cssSelector("a.btn.btn-primary, a.btn");
    private final By breadcrumb = By.cssSelector(".breadcrumb");

    public AccountLogoutPage(WebDriver driver) {
        super(driver);
    }

    @Step("Get Account Logout page heading")
    public String getHeading() {
        return driver.findElement(heading).getText();
    }

    @Step("Click Continue button on Account Logout page")
    public void clickContinue() {
        driver.findElement(continueBtn).click();
    }

    @Step("Get breadcrumb text")
    public String getBreadcrumb() {
        return driver.findElement(breadcrumb).getText();
    }
}