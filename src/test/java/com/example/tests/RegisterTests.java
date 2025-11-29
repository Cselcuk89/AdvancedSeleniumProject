package com.example.tests;

import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.pages.RegisterPage;
import com.example.framework.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegisterTests extends BaseTest {

    @Test(description = "Positive: Register a new user and verify success heading")
    public void shouldRegisterNewUser() {
        RegisterPage register = new RegisterPage(driver);
        register.enterFirstName("Jane")
                .enterLastName("Doe")
                .enterEmail(TestData.VALID_EMAIL)
                .enterTelephone("5551234567")
                .enterPassword(TestData.VALID_PASSWORD)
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
        RegisterPage register = new RegisterPage(driver);
        register.enterFirstName("Jane")
                .enterLastName("Doe")
                .enterEmail(TestData.VALID_EMAIL)
                .enterTelephone("5551234567")
                .enterPassword(TestData.VALID_PASSWORD)
                .acceptPrivacyPolicy()
                .submit();

        Assert.assertTrue(register.getWarning().toLowerCase().contains("warning"),
                "Expected warning about existing email");
    }

    @Test(description = "Negative: Missing mandatory fields should show validation")
    public void shouldShowValidationForMissingFields() {
        RegisterPage register = new RegisterPage(driver);
        register.enterFirstName("") // empty first name
                .enterLastName("")  // empty last name
                .enterEmail("")     // empty
                .enterTelephone("") // empty
                .enterPassword("")  // empty
                .acceptPrivacyPolicy()
                .submit();

        Assert.assertTrue(register.getWarning().toLowerCase().contains("warning"),
                "Expected validation warnings");
    }
}
