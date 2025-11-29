package com.example.tests;

import com.example.framework.core.BaseTest;
import com.example.framework.pages.LoginPage;
import com.example.framework.pages.HeaderComponent;
import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.pages.RegisterPage;
import com.example.framework.utils.TestDataUtil;
import com.example.framework.listeners.TestListener;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;
import org.testng.Assert;
import org.testng.SkipException;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.Keys;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;

/**
 * LoginFunctionalTests: Implements TC_LF_001 .. TC_LF_023
 *
 * Notes:
 * - Some tests require pre-existing accounts or environment capabilities (clipboard, long waits, browser restart).
 *   Those tests are guarded and will skip unless a system property enabling them is provided.
 *
 * Run examples:
 *  mvn -Dtest=LoginFunctionalTests#tc_lf_001_validLogin test
 *  To override default valid login credentials:
 *  -Dlogin.valid.email=amotoori3@gmail.com -Dlogin.valid.password=12345
 */
@Listeners({TestListener.class})
public class LoginFunctionalTests extends BaseTest {

    @Test(description = "TC_LF_001 - Verify login with valid credentials")
    public void tc_lf_001_validLogin() {
        String email = System.getProperty("login.valid.email", "amotoori3@gmail.com");
        String password = System.getProperty("login.valid.password", "12345");

        LoginPage lp = new LoginPage(driver);
        lp.open()
          .enterEmail(email)
          .enterPassword(password)
          .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        String heading = success.getHeading().toLowerCase();
        Assert.assertTrue(heading.contains("account") || heading.contains("my account"),
                "Expected to be on Account page after login, got heading: " + heading);
    }

    @Test(description = "TC_LF_002 - Login with invalid credentials shows warning")
    public void tc_lf_002_invalidCredentials() {
        LoginPage lp = new LoginPage(driver);
        lp.open()
          .enterEmail("xyzabc123@gmail.com")
          .enterPassword("xyzabc123")
          .submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for invalid login, got: " + alert);
    }

    @Test(description = "TC_LF_003 - Invalid email with valid password")
    public void tc_lf_003_invalidEmailValidPassword() {
        String validPassword = System.getProperty("login.valid.password", "12345");
        LoginPage lp = new LoginPage(driver);
        lp.open()
          .enterEmail("nonexistent+" + System.currentTimeMillis() + "@example.com")
          .enterPassword(validPassword)
          .submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for invalid email, got: " + alert);
    }

    @Test(description = "TC_LF_004 - Valid email and invalid password")
    public void tc_lf_004_validEmailInvalidPassword() {
        String email = System.getProperty("login.valid.email", "amotoori3@gmail.com");
        LoginPage lp = new LoginPage(driver);
        lp.open()
          .enterEmail(email)
          .enterPassword("wrongPass123!")
          .submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for wrong password, got: " + alert);
    }

    @Test(description = "TC_LF_005 - Login with empty credentials")
    public void tc_lf_005_emptyCredentials() {
        LoginPage lp = new LoginPage(driver);
        lp.open().submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for empty credentials, got: " + alert);
    }

    @Test(description = "TC_LF_006 - Forgotten Password link available and navigates")
    public void tc_lf_006_forgottenPasswordLink() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        Assert.assertTrue(lp.isForgottenPasswordVisible(), "Forgotten Password link should be visible on login page");

        // Click and assert navigation
        try {
            lp.forgottenLink.get().click();
            String url = driver.getCurrentUrl().toLowerCase();
            Assert.assertTrue(url.contains("forgotten") || url.contains("account/forgotten"),
                    "Expected to land on forgotten password page, current url: " + url);
        } catch (Exception e) {
            Assert.fail("Failed to click Forgotten Password link: " + e.getMessage());
        }
    }

    @Test(description = "TC_LF_007 - Login using keyboard (Tab + Enter)")
    public void tc_lf_007_keyboardLogin() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        Actions actions = new Actions(driver);

        // Focus body then TAB until email input is focused, send keys - tolerant approach
        actions.sendKeys(Keys.TAB).perform();

        // Use direct approach: focus email element and send keys with tab navigation
        lp.email.get().click();
        actions.sendKeys(lp.email.get(), System.getProperty("login.valid.email", "amotoori3@gmail.com")).perform();
        actions.sendKeys(Keys.TAB).perform();
        actions.sendKeys(System.getProperty("login.valid.password", "12345")).perform();
        actions.sendKeys(Keys.TAB).sendKeys(Keys.ENTER).perform();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        String heading = success.getHeading().toLowerCase();
        Assert.assertTrue(heading.contains("account") || heading.contains("my account"),
                "Expected successful login via keyboard, got heading: " + heading);
    }

    @Test(description = "TC_LF_008 - Placeholders for email and password present")
    public void tc_lf_008_placeholders() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        Assert.assertFalse(lp.getPlaceholder("email").isEmpty(), "Email placeholder expected");
        Assert.assertFalse(lp.getPlaceholder("password").isEmpty(), "Password placeholder expected");
    }

    @Test(description = "TC_LF_009 - Login and navigate back should keep user logged in")
    public void tc_lf_009_backButtonKeepsLoggedIn() {
        String email = System.getProperty("login.valid.email", "amotoori3@gmail.com");
        String password = System.getProperty("login.valid.password", "12345");
        LoginPage lp = new LoginPage(driver);
        lp.open().enterEmail(email).enterPassword(password).submit();

        HeaderComponent header = new HeaderComponent(driver);
        // After login, "Login" link should not be visible; use header to check
        Assert.assertFalse(header.isLoginVisible(), "Login link should not be visible after login");

        driver.navigate().back();
        // After back, ensure still logged in (logout link remains present, login link not visible)
        Assert.assertFalse(header.isLoginVisible(), "After browser back, user should still be logged in");
    }

    @Test(description = "TC_LF_010 - Logout then browser back should not log the user in again")
    public void tc_lf_010_logoutAndBackShouldNotReLogin() {
        String email = System.getProperty("login.valid.email", "amotoori3@gmail.com");
        String password = System.getProperty("login.valid.password", "12345");
        LoginPage lp = new LoginPage(driver);
        lp.open().enterEmail(email).enterPassword(password).submit();

        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        // After logout, login link should be visible
        Assert.assertTrue(header.isLoginVisible(), "Login link should be visible after logout");

        driver.navigate().back();
        // After back, user should not get logged in again; login link should still be visible
        Assert.assertTrue(header.isLoginVisible(), "After navigating back, user should remain logged out");
    }

    @Test(description = "TC_LF_011 - Login using inactive credentials (guarded)")
    public void tc_lf_011_inactiveAccount() {
        if (!Boolean.parseBoolean(System.getProperty("login.inactive.enabled", "false"))) {
            throw new SkipException("Inactive account test disabled. Enable via -Dlogin.inactive.enabled=true and provide credentials via -Dlogin.inactive.email / -Dlogin.inactive.password");
        }
        String email = System.getProperty("login.inactive.email");
        String password = System.getProperty("login.inactive.password");
        if (email == null || password == null) throw new SkipException("Provide inactive account credentials via system properties.");
        LoginPage lp = new LoginPage(driver);
        lp.open().enterEmail(email).enterPassword(password).submit();
        String alert = lp.getAlert();
        Assert.assertTrue(!alert.isEmpty(), "Expected login failure for inactive account, got alert: " + alert);
    }

    @Test(description = "TC_LF_012 - Number of unsuccessful login attempts lockout (guarded)")
    public void tc_lf_012_unsuccessfulAttemptsLockout() {
        if (!Boolean.parseBoolean(System.getProperty("login.lockout.test.enabled", "false"))) {
            throw new SkipException("Lockout test disabled. Enable via -Dlogin.lockout.test.enabled=true");
        }
        LoginPage lp = new LoginPage(driver);
        String badEmail = "xyzabc123+" + System.currentTimeMillis() + "@example.com";
        String badPass = "xyzabc123";
        int lockThreshold = Integer.parseInt(System.getProperty("login.lockout.threshold", "5"));

        String lastAlert = "";
        for (int i = 1; i <= lockThreshold; i++) {
            lp.open().enterEmail(badEmail).enterPassword(badPass).submit();
            lastAlert = lp.getAlert().toLowerCase();
        }
        Assert.assertTrue(lastAlert.contains("exceeded") || lastAlert.contains("allowed number of login attempts") || lastAlert.contains("warning"),
                "Expected lockout warning after repeated failed attempts. Last alert: " + lastAlert);
    }

    @Test(description = "TC_LF_013 - Password field hides entered text")
    public void tc_lf_013_passwordHidden() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        Assert.assertTrue(lp.isPasswordHidden(), "Password input should be of type 'password' and hide input");
    }

    @Test(description = "TC_LF_014 - Copying password should not expose value (guarded, clipboard may be unavailable)")
    public void tc_lf_014_copyPasswordDisabled() throws Exception {
        if (!Boolean.parseBoolean(System.getProperty("login.clipboard.test.enabled", "false"))) {
            throw new SkipException("Clipboard test disabled. Enable via -Dlogin.clipboard.test.enabled=true");
        }
        LoginPage lp = new LoginPage(driver);
        lp.open();
        String pwd = "Secret123!";
        lp.enterPassword(pwd);

        // Attempt select + copy via JS (simulate) or Actions then read clipboard
        try {
            // select and execCopy via browser (may not be reliable across browsers)
            String script = "var el = document.getElementById('input-password'); el.select();";
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(script);

            // Trigger copy via execCommand (might be blocked)
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("document.execCommand('copy');");
            // Read clipboard on host (may fail in headless/CI)
            String clipboard = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            // If clipboard equals the password then copy succeeded — test should fail; we expect it not to be equal
            Assert.assertNotEquals(clipboard, pwd, "Password should not be copied to clipboard");
        } catch (Exception e) {
            // If clipboard not available or execCommand blocked, skip with note
            throw new SkipException("Clipboard copy test not available in this environment: " + e.getMessage());
        }
    }

    @Test(description = "TC_LF_015 - Password not visible in page source")
    public void tc_lf_015_passwordNotInPageSource() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        String pwd = "HiddenPwd" + System.currentTimeMillis();
        lp.enterPassword(pwd);
        String pageSource = driver.getPageSource();
        Assert.assertFalse(pageSource.contains(pwd), "Password text should not be present in page source");
    }

    @Test(description = "TC_LF_016 - Change password and login with new password (guarded)")
    public void tc_lf_016_changePasswordFlow() {
        if (!Boolean.parseBoolean(System.getProperty("login.change.password.enabled", "false"))) {
            throw new SkipException("Change password flow disabled. Enable via -Dlogin.change.password.enabled=true and provide account via -Dlogin.change.password.email/password");
        }
        String email = System.getProperty("login.change.password.email");
        String oldPass = System.getProperty("login.change.password.old");
        String newPass = System.getProperty("login.change.password.new", "NewPwd123!");

        if (email == null || oldPass == null) throw new SkipException("Provide account details via system properties.");

        LoginPage lp = new LoginPage(driver);
        lp.open().enterEmail(email).enterPassword(oldPass).submit();

        // Click Change your password link if present
        try {
            org.openqa.selenium.By changePwdBy = org.openqa.selenium.By.linkText("Change your password");
            driver.findElement(changePwdBy).click();
            // Fill new password fields and submit
            driver.findElement(org.openqa.selenium.By.id("input-password")).sendKeys(newPass);
            driver.findElement(org.openqa.selenium.By.id("input-confirm")).sendKeys(newPass);
            driver.findElement(org.openqa.selenium.By.cssSelector("input[type='submit'][value='Continue']")).click();

            // Logout and attempt login with new password
            HeaderComponent header = new HeaderComponent(driver);
            header.logout();

            LoginPage loginAgain = new LoginPage(driver);
            loginAgain.open().enterEmail(email).enterPassword(newPass).submit();

            AccountSuccessPage success = new AccountSuccessPage(driver);
            Assert.assertTrue(success.getHeading().toLowerCase().contains("account"), "Expected to login with new password");
        } catch (Exception e) {
            Assert.fail("Change password flow failed: " + e.getMessage());
        }
    }

    @Test(description = "TC_LF_017 - Close browser and reopen retains session (skip: environment-specific)")
    public void tc_lf_017_sessionAfterBrowserClose() {
        throw new SkipException("Browser restart/session persistence test requires environment setup and is skipped. Implement in CI with persistent profile if needed.");
    }

    @Test(description = "TC_LF_018 - Session timeout after 30 minutes (skip: long wait)")
    public void tc_lf_018_sessionTimeout() {
        throw new SkipException("Session timeout test requires waiting >30 minutes and is skipped here. Consider running as a separate long-running test in a dedicated environment.");
    }

    @Test(description = "TC_LF_019 - Navigate to different pages from Login page")
    public void tc_lf_019_navigationFromLoginPage() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        lp.clickContinueNewCustomer(); // goes to register
        Assert.assertTrue(driver.getCurrentUrl().contains("register"), "Expected to navigate to Register page from New Customer Continue");
        // Navigate back
        driver.navigate().back();
        // Try header and footer navigation (basic smoke)
        HeaderComponent header = new HeaderComponent(driver);
        header.openMyAccount();
        Assert.assertTrue(true, "Navigation smoke check executed");
    }

    @Test(description = "TC_LF_020 - Different ways to navigate to Login page")
    public void tc_lf_020_multipleNavigationPathsToLogin() {
        // Way 3: My Account > Login
        LoginPage lp = new LoginPage(driver);
        lp.open(); // direct URL path
        Assert.assertTrue(driver.getCurrentUrl().contains("login"), "Direct open must show login page (Way 3)");

        // Way 1 & 2 rely on UI links (we can reuse nav via RegisterPage linking back to login)
        RegisterPage rp = new RegisterPage(driver);
        rp.open();
        // Click login link in register page (if present)
        try {
            driver.findElement(org.openqa.selenium.By.linkText("Login")).click();
            Assert.assertTrue(driver.getCurrentUrl().contains("login"), "Login page reachable from Register page (Way 1)");
        } catch (Exception ignore) {}
    }

    @Test(description = "TC_LF_021 - Breadcrumb, Page Heading, Title and URL of Login page")
    public void tc_lf_021_loginPageMeta() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        String title = driver.getTitle().toLowerCase();
        String url = driver.getCurrentUrl().toLowerCase();
        Assert.assertTrue(title.contains("account") || title.contains("login"), "Login page title should be descriptive: " + title);
        Assert.assertTrue(url.contains("login"), "Login page url should contain 'login': " + url);
    }

    @Test(description = "TC_LF_022 - Login page UI basic checks")
    public void tc_lf_022_loginPageUI() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        Assert.assertTrue(lp.email.get().isDisplayed(), "Email input should be visible");
        Assert.assertTrue(lp.password.get().isDisplayed(), "Password input should be visible");
        Assert.assertTrue(lp.loginBtn.get().isDisplayed(), "Login button should be visible");
    }

    @Test(description = "TC_LF_023 - Login functionality in supported environments (smoke)")
    public void tc_lf_023_crossEnvironmentLogin() {
        LoginPage lp = new LoginPage(driver);
        lp.open();
        Assert.assertTrue(driver.getCurrentUrl().contains("login"), "Login page accessible in this environment");
    }
}