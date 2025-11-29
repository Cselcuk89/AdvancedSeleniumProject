package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;
import java.util.function.Supplier;
import org.openqa.selenium.WebElement;
import io.qameta.allure.Step;
import com.example.framework.utils.WaitUtils;

/**
 * Enhanced RegisterPage:
 * - Fill fields, select newsletter, privacy, submit
 * - Retrieve field-level validation messages, placeholders, visibility checks
 *
 * Notes:
 * - Selectors chosen to be robust; if your UI differs, update locators accordingly.
 */
public class RegisterPage extends BasePage {
    private final Supplier<WebElement> firstName = element(By.id("input-firstname"));
    private final Supplier<WebElement> lastName = element(By.id("input-lastname"));
    private final Supplier<WebElement> email = element(By.id("input-email"));
    private final Supplier<WebElement> telephone = element(By.id("input-telephone"));
    private final Supplier<WebElement> password = element(By.id("input-password"));
    private final Supplier<WebElement> confirm = element(By.id("input-confirm"));
    private final Supplier<WebElement> privacy = element(By.name("agree"));
    private final Supplier<WebElement> continueBtn = element(By.cssSelector("input[type='submit'][value='Continue']"));

    // newsletter radio buttons: yes/no
    private final By newsletterYesBy = By.cssSelector("input[name='newsletter'][value='1']");
    private final By newsletterNoBy  = By.cssSelector("input[name='newsletter'][value='0']");

    // field-level warning locators - typical OpenCart/TutorialsNinja patterns
    private final By firstNameWarningBy = By.xpath("//input[@id='input-firstname']/following-sibling::div[contains(@class,'text-danger') or contains(@class,'warning')]");
    private final By lastNameWarningBy = By.xpath("//input[@id='input-lastname']/following-sibling::div[contains(@class,'text-danger') or contains(@class,'warning')]");
    private final By emailWarningBy = By.xpath("//input[@id='input-email']/following-sibling::div[contains(@class,'text-danger') or contains(@class,'warning')]");
    private final By telephoneWarningBy = By.xpath("//input[@id='input-telephone']/following-sibling::div[contains(@class,'text-danger') or contains(@class,'warning')]");
    private final By passwordWarningBy = By.xpath("//input[@id='input-password']/following-sibling::div[contains(@class,'text-danger') or contains(@class,'warning')]");
    private final By confirmWarningBy = By.xpath("//input[@id='input-confirm']/following-sibling::div[contains(@class,'text-danger') or contains(@class,'warning')]");
    private final By privacyWarningBy = By.cssSelector(".alert.alert-danger"); // page-level privacy warning appears as alert

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Register Page")
    public RegisterPage open() {
        openUrl(System.getProperty("base.url", "https://tutorialsninja.com/demo") + "/index.php?route=account/register");
        return this;
    }

    @Step("Fill First Name: {0}")
    public RegisterPage enterFirstName(String value) {
        type().apply(firstName).accept(value);
        return this;
    }

    @Step("Fill Last Name: {0}")
    public RegisterPage enterLastName(String value) {
        type().apply(lastName).accept(value);
        return this;
    }

    @Step("Fill Email: {0}")
    public RegisterPage enterEmail(String value) {
        type().apply(email).accept(value);
        return this;
    }

    @Step("Fill Telephone: {0}")
    public RegisterPage enterTelephone(String value) {
        type().apply(telephone).accept(value);
        return this;
    }

    @Step("Fill Password: {0}")
    public RegisterPage enterPassword(String value) {
        type().apply(password).accept(value);
        type().apply(confirm).accept(value);
        return this;
    }

    @Step("Fill Password and Confirm separately")
    public RegisterPage enterPasswordAndConfirm(String pwd, String confirmPwd) {
        type().apply(password).accept(pwd);
        type().apply(confirm).accept(confirmPwd);
        return this;
    }

    @Step("Select Newsletter: {0}")
    public RegisterPage setNewsletter(boolean yes) {
        if (yes) {
            WaitUtils.waitForVisible(driver, newsletterYesBy, explicitWait).click();
        } else {
            WaitUtils.waitForVisible(driver, newsletterNoBy, explicitWait).click();
        }
        return this;
    }

    @Step("Accept Privacy Policy")
    public RegisterPage acceptPrivacyPolicy() {
        if (!isPrivacyPolicySelected()) {
            click().accept(privacy);
        }
        return this;
    }

    @Step("Click Continue")
    public void submit() {
        click().accept(continueBtn);
    }

    // ---------- field validations and introspection ----------

    @Step("Get First Name warning")
    public String getFirstNameWarning() {
        try {
            return WaitUtils.waitForVisible(driver, firstNameWarningBy, 3).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get Last Name warning")
    public String getLastNameWarning() {
        try {
            return WaitUtils.waitForVisible(driver, lastNameWarningBy, 3).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get Email warning")
    public String getEmailWarning() {
        try {
            return WaitUtils.waitForVisible(driver, emailWarningBy, 3).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get Telephone warning")
    public String getTelephoneWarning() {
        try {
            return WaitUtils.waitForVisible(driver, telephoneWarningBy, 3).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get Password warning")
    public String getPasswordWarning() {
        try {
            return WaitUtils.waitForVisible(driver, passwordWarningBy, 3).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get Confirm Password warning")
    public String getConfirmWarning() {
        try {
            return WaitUtils.waitForVisible(driver, confirmWarningBy, 3).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get Privacy page-level warning")
    public String getPrivacyWarning() {
        try {
            return WaitUtils.waitForVisible(driver, privacyWarningBy, 3).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Is Privacy Policy selected")
    public boolean isPrivacyPolicySelected() {
        try {
            return privacy.get().isSelected();
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Get placeholder for field: {0}")
    public String getPlaceholder(String fieldName) {
        try {
            By locator;
            switch (fieldName.toLowerCase()) {
                case "firstname":
                case "first name": locator = By.id("input-firstname"); break;
                case "lastname":
                case "last name": locator = By.id("input-lastname"); break;
                case "email": locator = By.id("input-email"); break;
                case "telephone": locator = By.id("input-telephone"); break;
                case "password": locator = By.id("input-password"); break;
                case "confirm": locator = By.id("input-confirm"); break;
                default: return "";
            }
            WebElement el = WaitUtils.waitForVisible(driver, locator, 3);
            String placeholder = el.getAttribute("placeholder");
            return placeholder == null ? "" : placeholder;
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Is password hidden (input type='password')?")
    public boolean isPasswordHidden() {
        try {
            WebElement el = password.get();
            String type = el.getAttribute("type");
            return type != null && type.equalsIgnoreCase("password");
        } catch (Exception e) {
            return false;
        }
    }
}