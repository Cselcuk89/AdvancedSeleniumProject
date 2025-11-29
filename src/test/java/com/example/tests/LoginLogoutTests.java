package com.example.tests;

import com.example.framework.core.BaseTest;
import com.example.framework.pages.LoginPage;
import com.example.framework.pages.HeaderComponent;
import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.utils.TestDataUtil;
import com.example.framework.listeners.TestListener;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;
import org.testng.Assert;

@Listeners({TestListener.class})
public class LoginLogoutTests extends BaseTest {

    @Test(description = "Positive: Login with known credentials and logout")
    public void loginAndLogout() {
        // NOTE: Please replace these credentials with working ones from your XLSX if different.
        String email = "demo@example.com";
        String password = "password";

        LoginPage login = new LoginPage(driver);
        login.open()
                .enterEmail(email)
                .enterPassword(password)
                .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        String heading = success.getHeading();
        Assert.assertTrue(heading.toLowerCase().contains("my account") ||
                          heading.toLowerCase().contains("account"),
                "Expected account page heading, got: " + heading);

        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        // After logout, the login link should be visible again
        Assert.assertTrue(header.isLoginVisible(), "Expected login link visible after logout");
    }

    @Test(description = "Negative: Login with wrong password shows error")
    public void loginWithWrongPasswordShouldFail() {
        String email = "demo@example.com";
        String wrongPassword = "wrongPass123";

        LoginPage login = new LoginPage(driver);
        login.open()
                .enterEmail(email)
                .enterPassword(wrongPassword)
                .submit();

        String alert = login.getAlert();
        Assert.assertTrue(!alert.isEmpty(), "Expected an alert message for failed login");
    }

    @Test(description = "Negative: Login with non-existent user shows error")
    public void loginWithNonexistentUserShouldFail() {
        String email = TestDataUtil.uniqueEmail();
        String password = "Password123!";

        LoginPage login = new LoginPage(driver);
        login.open()
                .enterEmail(email)
                .enterPassword(password)
                .submit();

        String alert = login.getAlert();
        Assert.assertTrue(!alert.isEmpty(), "Expected alert for non-existent user login attempt");
    }
}