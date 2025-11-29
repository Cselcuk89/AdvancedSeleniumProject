package com.example.framework.pages;

import com.example.framework.core.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private final By firstNameInput = By.id("input-firstname");
    private final By lastNameInput = By.id("input-lastname");
    private final By emailInput = By.id("input-email");
    private final By telephoneInput = By.id("input-telephone");
    private final By passwordInput = By.id("input-password");
    private final By passwordConfirmInput = By.id("input-confirm");
    private final By privacyPolicyCheckbox = By.name("agree");
    private final By continueBtn = By.cssSelector("input[type='submit'][value='Continue']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    @Step("Fill First Name: {0}")
    public RegisterPage enterFirstName(String firstName) {
        driver.findElement(firstNameInput).sendKeys(firstName);
        return this;
    }

    @Step("Fill Last Name: {0}")
    public RegisterPage enterLastName(String lastName) {
        driver.findElement(lastNameInput).sendKeys(lastName);
        return this;
    }

    @Step("Fill Email: {0}")
    public RegisterPage enterEmail(String email) {
        driver.findElement(emailInput).sendKeys(email);
        return this;
    }

    @Step("Fill Telephone: {0}")
    public RegisterPage enterTelephone(String telephone) {
        driver.findElement(telephoneInput).sendKeys(telephone);
        return this;
    }

    @Step("Fill Password: {0}")
    public RegisterPage enterPassword(String password) {
        driver.findElement(passwordInput).sendKeys(password);
        return this;
    }

    @Step("Fill Password Confirmation: {0}")
    public RegisterPage enterPasswordConfirm(String password) {
        driver.findElement(passwordConfirmInput).sendKeys(password);
        return this;
    }

    @Step("Accept Privacy Policy")
    public RegisterPage acceptPrivacyPolicy() {
        driver.findElement(privacyPolicyCheckbox).click();
        return this;
    }

    @Step("Click Continue")
    public void submit() {
        driver.findElement(continueBtn).click();
    }

    @Step("Get warning message")
    public String getWarning() {
        return driver.findElement(By.cssSelector(".alert.alert-danger")).getText();
    }
}