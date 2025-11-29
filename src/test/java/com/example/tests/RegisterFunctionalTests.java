package com.example.tests;

import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.pages.RegisterPage;
import com.example.framework.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegisterFunctionalTests extends BaseTest {

    @Test(description = "TC_RF_001 - Register with mandatory fields")
    public void tc_rf_001_registerMandatoryFields() {
        RegisterPage reg = new RegisterPage(driver);
        reg.enterFirstName("John")
                .enterLastName("Doe")
                .enterEmail(TestData.VALID_EMAIL)
                .enterTelephone("1234567890")
                .enterPassword(TestData.VALID_PASSWORD)
                .enterPasswordConfirm(TestData.VALID_PASSWORD)
                .acceptPrivacyPolicy()
                .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        Assert.assertTrue(success.getHeading().toLowerCase().contains("account has been created"),
                "Expected account success message");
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
}
