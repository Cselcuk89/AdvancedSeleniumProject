package com.example.tests;

import com.example.framework.core.BaseTest;
import com.example.framework.pages.LoginPage;
import com.example.framework.pages.HeaderComponent;
import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.pages.AccountLogoutPage;
import com.example.framework.utils.TestDataUtil;
import com.example.framework.listeners.TestListener;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;
import org.testng.Assert;
import org.testng.SkipException;

/**
 * LogoutFunctionalTests: TC_LG_001 .. TC_LG_011
 *
 * Notes:
 * - Tests assume a working login process and use configurable credentials via system properties:
 *   -Dlogin.valid.email and -Dlogin.valid.password
 * - Multi-device / session persistence tests are environment-specific and are skipped by default.
 */
@Listeners({TestListener.class})
public class LogoutFunctionalTests extends BaseTest {

    private String getValidEmail() {
        return System.getProperty("login.valid.email", "amotoori3@gmail.com");
    }

    private String getValidPassword() {
        return System.getProperty("login.valid.password", "12345");
    }

    private void loginWithValidUser() {
        LoginPage lp = new LoginPage(driver);
        lp.open()
          .enterEmail(getValidEmail())
          .enterPassword(getValidPassword())
          .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        Assert.assertTrue(success.getHeading().toLowerCase().contains("account"),
                "Expected to be on Account page after login");
    }

    @Test(description = "TC_LG_001 - Logout via My Account dropmenu")
    public void tc_lg_001_logoutViaMyAccount() {
        loginWithValidUser();
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        String heading = logoutPage.getHeading().toLowerCase();
        Assert.assertTrue(heading.contains("account") || heading.contains("logout"),
                "Expected Account Logout page heading after logout, got: " + heading);

        // Continue should take user to home (or account root) - click and assert login visible under My Account
        logoutPage.clickContinue();
        Assert.assertTrue(header.isLoginVisible(), "After logout, Login link should be visible in My Account menu");
    }

    @Test(description = "TC_LG_002 - Logout via Right Column option")
    public void tc_lg_002_logoutViaRightColumn() {
        loginWithValidUser();
        HeaderComponent header = new HeaderComponent(driver);
        header.logoutFromRightColumn();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        String heading = logoutPage.getHeading().toLowerCase();
        Assert.assertTrue(heading.contains("account") || heading.contains("logout"),
                "Expected Account Logout page heading after right-column logout");
        logoutPage.clickContinue();
        Assert.assertTrue(header.isLoginVisible(), "After right-column logout, Login link should be visible");
    }

    @Test(description = "TC_LG_003 - Session persisted after closing browser? (skip: environment-specific)")
    public void tc_lg_003_sessionPersistenceAfterBrowserClose() {
        throw new SkipException("Session-persistence across browser restarts requires environment setup and is skipped. Implement with a persistent browser profile or shared session cookie strategy.");
    }

    @Test(description = "TC_LG_004 - Logout and then browser back should not log user back in")
    public void tc_lg_004_logoutAndBackShouldNotRelogin() {
        loginWithValidUser();
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        logoutPage.clickContinue();

        // After clicking Continue, use browser back
        driver.navigate().back();
        Assert.assertTrue(header.isLoginVisible(), "After logout and navigating back, Login link should remain visible (user should not be logged in)");
    }

    @Test(description = "TC_LG_005 - Logout option not shown before login (My Account menu)")
    public void tc_lg_005_logoutNotShownBeforeLogin() {
        // Ensure not logged in; open My Account menu
        HeaderComponent header = new HeaderComponent(driver);
        header.openMyAccount();
        boolean visible = header.isLogoutVisible();
        Assert.assertFalse(visible, "Logout option should NOT be visible before logging in");
    }

    @Test(description = "TC_LG_006 - Logout option not shown in Right Column before login")
    public void tc_lg_006_logoutNotInRightColumnBeforeLogin() {
        // On non-logged-in account pages right-column Logout should not appear
        HeaderComponent header = new HeaderComponent(driver);
        // Go to register page (ensures Right Column present)
        driver.get(System.getProperty("base.url", "https://tutorialsninja.com/demo") + "/index.php?route=account/register");
        try {
            boolean present = !driver.findElements(org.openqa.selenium.By.xpath("//aside//a[normalize-space()='Logout' or contains(@href,'route=account/logout')]")).isEmpty();
            Assert.assertFalse(present, "Logout should not be displayed in Right Column before login");
        } catch (Exception e) {
            // element not present is acceptable
            Assert.assertTrue(true);
        }
    }

    @Test(description = "TC_LG_007 - Logout in one device logs out other device (skip: requires multi-session setup)")
    public void tc_lg_007_logoutFromOneDeviceShouldLogOutOther() {
        throw new SkipException("Multi-device logout test requires multiple sessions across devices/browsers and is skipped. Implement in distributed test environment if needed.");
    }

    @Test(description = "TC_LG_008 - Logout then login immediately again")
    public void tc_lg_008_logoutThenImmediateLogin() {
        loginWithValidUser();
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        logoutPage.clickContinue();

        // Now login again (same credentials)
        LoginPage lp = new LoginPage(driver);
        lp.open().enterEmail(getValidEmail()).enterPassword(getValidPassword()).submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        Assert.assertTrue(success.getHeading().toLowerCase().contains("account"), "Expected login to succeed immediately after logout");
    }

    @Test(description = "TC_LG_009 - Validate Account Logout page meta")
    public void tc_lg_009_accountLogoutPageMeta() {
        loginWithValidUser();
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        // heading, breadcrumb, title and url checks
        String heading = logoutPage.getHeading().toLowerCase();
        String breadcrumb = logoutPage.getBreadcrumb().toLowerCase();
        String title = driver.getTitle().toLowerCase();
        String url = driver.getCurrentUrl().toLowerCase();

        Assert.assertTrue(heading.contains("logout") || heading.contains("account"), "Logout page heading expected: " + heading);
        Assert.assertTrue(breadcrumb.contains("logout") || breadcrumb.contains("account"), "Breadcrumb should mention 'logout' or 'account'");
        Assert.assertTrue(title.contains("logout") || title.contains("account"), "Page title should reflect logout");
        Assert.assertTrue(url.contains("logout") || url.contains("account"), "URL should reflect logout");
    }

    @Test(description = "TC_LG_010 - UI of Logout option and Logout page (basic smoke)")
    public void tc_lg_010_logoutUI() {
        loginWithValidUser();
        HeaderComponent header = new HeaderComponent(driver);
        Assert.assertTrue(header.isLogoutVisible(), "Logout must be visible in My Account menu once logged in");

        header.logout();
        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        Assert.assertTrue(!logoutPage.getHeading().isEmpty(), "Logout page should display a heading");
    }

    @Test(description = "TC_LG_011 - Logout functionality in supported environments (smoke)")
    public void tc_lg_011_logoutCrossEnvironment() {
        // Smoke: logout must be reachable and function in the current test environment
        loginWithValidUser();
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        Assert.assertTrue(logoutPage.getHeading().toLowerCase().contains("logout") || logoutPage.getHeading().toLowerCase().contains("account"),
                "Logout page visible in this environment");
    }
}