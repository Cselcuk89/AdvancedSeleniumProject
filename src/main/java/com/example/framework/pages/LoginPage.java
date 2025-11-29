package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;
import java.util.function.Supplier;
import org.openqa.selenium.WebElement;
import io.qameta.allure.Step;
import com.example.framework.utils.WaitUtils;

/**
 * Enhanced LoginPage with helpers used by LoginFunctionalTests.
 * - Functional supplier-based elements from BasePage
 * - Methods: open, enterEmail, enterPassword, submit, getAlert, placeholders, visibility checks
 */
public class LoginPage extends BasePage {
    // Element suppliers
    private final Supplier<WebElement> email = element(By.id("input-email"));
    private final Supplier<WebElement> password = element(By.id("input-password"));
    private final Supplier<WebElement> loginBtn = element(By.cssSelector("input[type='submit'][value='Login']"));
    private final Supplier<WebElement> forgottenLink = element(By.linkText("Forgotten Password"));
    private final Supplier<WebElement> alert = element(By.cssSelector(".alert.alert-danger"));
    private final Supplier<WebElement> continueNewCustomerBtn = element(By.xpath("//div[@class='well']//a[contains(@href,'register')]"));

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Login Page")
    public LoginPage open() {
        openUrl(System.getProperty("base.url", "https://tutorialsninja.com/demo") + "/index.php?route=account/login");
        return this;
    }

    @Step("Enter email: {0}")
    public LoginPage enterEmail(String value) {
        type().apply(email).accept(value);
        return this;
    }

    @Step("Enter password: {0}")
    public LoginPage enterPassword(String value) {
        type().apply(password).accept(value);
        return this;
    }

    @Step("Submit Login")
    public void submit() {
        click().accept(loginBtn);
    }

    @Step("Get login alert text")
    public String getAlert() {
        try {
            return getText().apply(alert);
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Is Forgotten Password link visible")
    public boolean isForgottenPasswordVisible() {
        try {
            return forgottenLink.get().isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Get placeholder for field: {0}")
    public String getPlaceholder(String fieldName) {
        try {
            By locator;
            switch (fieldName.toLowerCase()) {
                case "email":
                case "e-mail":
                case "e mail":
                    locator = By.id("input-email");
                    break;
                case "password":
                    locator = By.id("input-password");
                    break;
                default:
                    return "";
            }
            WebElement el = WaitUtils.waitForVisible(driver, locator, explicitWait);
            String placeholder = el.getAttribute("placeholder");
            return placeholder == null ? "" : placeholder;
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Is password input type='password'?")
    public boolean isPasswordHidden() {
        try {
            String t = password.get().getAttribute("type");
            return t != null && "password".equalsIgnoreCase(t);
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Click Continue in New Customer box (if present)")
    public void clickContinueNewCustomer() {
        try {
            click().accept(continueNewCustomerBtn);
        } catch (Exception e) {
            // ignore if not present
        }
    }
}