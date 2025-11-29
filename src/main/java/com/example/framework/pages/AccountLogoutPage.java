package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;
import java.util.function.Supplier;
import org.openqa.selenium.WebElement;
import io.qameta.allure.Step;

/**
 * AccountLogoutPage: helpers to verify the Account Logout page heading & meta.
 */
public class AccountLogoutPage extends BasePage {
    private final Supplier<WebElement> heading = element(By.cssSelector("#content h1"));
    private final Supplier<WebElement> continueBtn = element(By.cssSelector("a.btn.btn-primary, a.btn"));
    private final Supplier<WebElement> breadcrumb = element(By.cssSelector(".breadcrumb"));

    public AccountLogoutPage(WebDriver driver) {
        super(driver);
    }

    @Step("Get Account Logout page heading")
    public String getHeading() {
        try {
            return getText().apply(heading);
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Click Continue button on Account Logout page")
    public void clickContinue() {
        try {
            click().accept(continueBtn);
        } catch (Exception e) {
            // ignore if not present
        }
    }

    @Step("Get breadcrumb text")
    public String getBreadcrumb() {
        try {
            return getText().apply(breadcrumb);
        } catch (Exception e) {
            return "";
        }
    }
}