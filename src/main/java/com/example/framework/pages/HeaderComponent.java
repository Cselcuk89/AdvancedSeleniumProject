package com.example.framework.pages;

import com.example.framework.core.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HeaderComponent extends BasePage {

    private final By myAccountDropdown = By.cssSelector("a[title='My Account']");
    private final By logoutLink = By.linkText("Logout");
    private final By loginLink = By.linkText("Login");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    @Step("Open My Account dropdown")
    public void openMyAccount() {
        driver.findElement(myAccountDropdown).click();
    }

    @Step("Logout via My Account menu")
    public void logout() {
        openMyAccount();
        driver.findElement(logoutLink).click();
    }

    @Step("Is Login link visible in header")
    public boolean isLoginVisible() {
        openMyAccount();
        return driver.findElement(loginLink).isDisplayed();
    }

    @Step("Is Logout link visible in header")
    public boolean isLogoutVisible() {
        openMyAccount();
        return driver.findElement(logoutLink).isDisplayed();
    }
}