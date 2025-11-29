package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.By;
import java.util.function.Supplier;
import org.openqa.selenium.WebElement;
import io.qameta.allure.Step;
import com.example.framework.utils.WaitUtils;

/**
 * HeaderComponent contains account links and logout functionality.
 * Enhanced for logout tests: check visibility of Logout/Login links and logout from right column.
 */
public class HeaderComponent extends BasePage {
    private final Supplier<WebElement> myAccountDropdown = element(By.cssSelector("a[title='My Account']"));
    private final Supplier<WebElement> logoutLink = element(By.linkText("Logout"));
    private final Supplier<WebElement> loginLink = element(By.linkText("Login"));
    // Right column logout (often present on the Account page right column)
    private final By rightColumnLogoutBy = By.xpath("//aside//a[normalize-space()='Logout' or contains(@href,'route=account/logout')]");
    private final Supplier<WebElement> accountDropdownCaret = element(By.cssSelector("a[title='My Account']"));

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    @Step("Open My Account dropdown")
    public void openMyAccount() {
        // Click the My Account anchor to reveal dropdown
        click().accept(myAccountDropdown);
    }

    @Step("Logout via My Account menu")
    public void logout() {
        openMyAccount();
        click().accept(logoutLink);
    }

    @Step("Logout via Right Column")
    public void logoutFromRightColumn() {
        try {
            WaitUtils.waitForVisible(driver, rightColumnLogoutBy, explicitWait).click();
        } catch (Exception e) {
            // fallback to menu
            logout();
        }
    }

    @Step("Is Login link visible in header")
    public boolean isLoginVisible() {
        try {
            return loginLink.get().isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Is Logout link visible in header")
    public boolean isLogoutVisible() {
        try {
            // If logout link exists under My Account menu, check its presence without clicking (open then check)
            openMyAccount();
            return logoutLink.get().isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}