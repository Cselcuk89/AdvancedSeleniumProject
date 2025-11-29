package com.example.framework.pages;

import com.example.framework.core.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By emailInput = By.id("input-email");
    private final By passwordInput = By.id("input-password");
    private final By loginBtn = By.cssSelector("input[type='submit'][value='Login']");
    private final By alert = By.cssSelector(".alert.alert-danger");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Enter email: {0}")
    public LoginPage enterEmail(String email) {
        driver.findElement(emailInput).sendKeys(email);
        return this;
    }

    @Step("Enter password: {0}")
    public LoginPage enterPassword(String password) {
        driver.findElement(passwordInput).sendKeys(password);
        return this;
    }

    @Step("Submit Login")
    public void submit() {
        driver.findElement(loginBtn).click();
    }

    @Step("Get login alert text")
    public String getAlert() {
        return driver.findElement(alert).getText();
    }
}