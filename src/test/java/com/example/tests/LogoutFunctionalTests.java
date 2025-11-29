package com.example.tests;

import com.example.framework.pages.AccountLogoutPage;
import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.pages.HeaderComponent;
import com.example.framework.pages.LoginPage;
import com.example.framework.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LogoutFunctionalTests extends BaseTest {

    @BeforeMethod
    public void login() {
        LoginPage lp = new LoginPage(driver);
        lp.enterEmail(TestData.VALID_EMAIL)
          .enterPassword(TestData.VALID_PASSWORD)
          .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        Assert.assertTrue(success.getHeading().toLowerCase().contains("account"),
                "Expected to be on Account page after login");
    }

    @Test(description = "TC_LG_001 - Logout via My Account dropmenu")
    public void tc_lg_001_logoutViaMyAccount() {
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        String heading = logoutPage.getHeading().toLowerCase();
        Assert.assertTrue(heading.contains("account") || heading.contains("logout"),
                "Expected Account Logout page heading after logout, got: " + heading);
    }

    @Test(description = "TC_LG_004 - Logout and then browser back should not log user back in")
    public void tc_lg_004_logoutAndBackShouldNotRelogin() {
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        logoutPage.clickContinue();

        // After clicking Continue, use browser back
        driver.navigate().back();
        Assert.assertTrue(header.isLoginVisible(), "After logout and navigating back, Login link should remain visible (user should not be logged in)");
    }

    @Test(description = "TC_LG_008 - Logout then login immediately again")
    public void tc_lg_008_logoutThenImmediateLogin() {
        HeaderComponent header = new HeaderComponent(driver);
        header.logout();

        AccountLogoutPage logoutPage = new AccountLogoutPage(driver);
        logoutPage.clickContinue();

        // Now login again (same credentials)
        LoginPage lp = new LoginPage(driver);
        lp.enterEmail(TestData.VALID_EMAIL).enterPassword(TestData.VALID_PASSWORD).submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        Assert.assertTrue(success.getHeading().toLowerCase().contains("account"), "Expected login to succeed immediately after logout");
    }
}
