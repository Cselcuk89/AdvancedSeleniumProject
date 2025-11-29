package com.example.tests;

import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.pages.LoginPage;
import com.example.framework.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginFunctionalTests extends BaseTest {

    @Test(description = "TC_LF_001 - Verify login with valid credentials")
    public void tc_lf_001_validLogin() {
        LoginPage lp = new LoginPage(driver);
        lp.enterEmail(TestData.VALID_EMAIL)
          .enterPassword(TestData.VALID_PASSWORD)
          .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        String heading = success.getHeading().toLowerCase();
        Assert.assertTrue(heading.contains("account") || heading.contains("my account"),
                "Expected to be on Account page after login, got heading: " + heading);
    }

    @Test(description = "TC_LF_002 - Login with invalid credentials shows warning")
    public void tc_lf_002_invalidCredentials() {
        LoginPage lp = new LoginPage(driver);
        lp.enterEmail(TestData.INVALID_EMAIL)
          .enterPassword(TestData.INVALID_PASSWORD)
          .submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for invalid login, got: " + alert);
    }

    @Test(description = "TC_LF_003 - Invalid email with valid password")
    public void tc_lf_003_invalidEmailValidPassword() {
        LoginPage lp = new LoginPage(driver);
        lp.enterEmail(TestData.INVALID_EMAIL)
          .enterPassword(TestData.VALID_PASSWORD)
          .submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for invalid email, got: " + alert);
    }

    @Test(description = "TC_LF_004 - Valid email and invalid password")
    public void tc_lf_004_validEmailInvalidPassword() {
        LoginPage lp = new LoginPage(driver);
        lp.enterEmail(TestData.VALID_EMAIL)
          .enterPassword(TestData.INVALID_PASSWORD)
          .submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for wrong password, got: " + alert);
    }

    @Test(description = "TC_LF_005 - Login with empty credentials")
    public void tc_lf_005_emptyCredentials() {
        LoginPage lp = new LoginPage(driver);
        lp.submit();

        String alert = lp.getAlert();
        Assert.assertTrue(alert.toLowerCase().contains("no match") || alert.toLowerCase().contains("warning"),
                "Expected warning for empty credentials, got: " + alert);
    }
}
