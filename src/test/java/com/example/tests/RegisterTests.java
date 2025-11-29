package com.example.tests;

import com.example.framework.core.BaseTest;
import com.example.framework.pages.RegisterPage;
import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.utils.TestDataUtil;
import com.example.framework.listeners.TestListener;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;
import org.testng.Assert;

@Listeners({TestListener.class})
public class RegisterTests extends BaseTest {

    @Test(description = "Positive: Register a new user and verify success heading")
    public void shouldRegisterNewUser() {
        String email = TestDataUtil.uniqueEmail();
        RegisterPage register = new RegisterPage(driver);
        register.open()
                .enterFirstName("Jane")
                .enterLastName("Doe")
                .enterEmail(email)
                .enterTelephone("5551234567")
                .enterPassword("Password123!")
                .acceptPrivacyPolicy()
                .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        String heading = success.getHeading();
        Assert.assertTrue(heading.toLowerCase().contains("your account has been created") ||
                          heading.toLowerCase().contains("account created"),
                "Expected account creation heading, got: " + heading);
    }

    @Test(description = "Negative: Attempt to register with existing email")
    public void shouldNotRegisterWithExistingEmail() {
        String email = "demo@example.com"; // site demo email typical
        RegisterPage register = new RegisterPage(driver);
        register.open()
                .enterFirstName("Jane")
                .enterLastName("Doe")
                .enterEmail(email)
                .enterTelephone("5551234567")
                .enterPassword("Password123!")
                .acceptPrivacyPolicy()
                .submit();

        String warning = register.getWarning();
        Assert.assertTrue(warning.toLowerCase().contains("warning") || warning.toLowerCase().contains("already"),
                "Expected warning about existing email, got: " + warning);
    }

    @Test(description = "Negative: Missing mandatory fields should show validation")
    public void shouldShowValidationForMissingFields() {
        RegisterPage register = new RegisterPage(driver);
        register.open()
                .enterFirstName("") // empty first name
                .enterLastName("")  // empty last name
                .enterEmail("")     // empty
                .enterTelephone("") // empty
                .enterPassword("")  // empty
                .acceptPrivacyPolicy()
                .submit();

        String warning = register.getWarning();
        Assert.assertTrue(!warning.isEmpty(), "Expected validation warnings, got none");
    }
}