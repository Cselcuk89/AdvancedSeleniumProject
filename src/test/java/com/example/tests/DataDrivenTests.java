package com.example.tests;

import com.example.framework.core.BaseTest;
import com.example.framework.pages.RegisterPage;
import com.example.framework.pages.LoginPage;
import com.example.framework.pages.HeaderComponent;
import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.utils.ExcelDataProvider;
import com.example.framework.listeners.TestListener;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;
import org.testng.Assert;

import java.util.Map;

/**
 * Generic data-driven test which expects the sheet to contain columns:
 * TestCaseId, Title, Steps, Expected, TestData (optional)
 *
 * Steps are simple textual instructions which this example parses for common actions.
 * I will improve the parser when you paste your actual sheet rows.
 */
@Listeners({TestListener.class})
public class DataDrivenTests extends BaseTest {

    @Test(dataProvider = "excelRows", dataProviderClass = ExcelDataProvider.class, description = "Data-driven test from sheet")
    public void runTestFromSheet(Map<String, String> row) {
        // Basic mapping example; this generic runner will be replaced by strict per-test methods
        String tcId = row.getOrDefault("TestCaseId", "TC-unknown");
        String title = row.getOrDefault("Title", "");
        String steps = row.getOrDefault("Steps", "");
        String expected = row.getOrDefault("Expected", "");
        String testData = row.getOrDefault("TestData", "");

        // Basic parser: look for keywords and execute corresponding page actions.
        // This is intentionally simple; I will expand to a robust step parser once you provide the sheet.
        if (steps.toLowerCase().contains("register")) {
            // Example: pick data from TestData or generate unique email
            String email = testData.contains("email=") ? extractValue(testData, "email") : "autotest+" + System.currentTimeMillis() + "@example.com";
            String password = testData.contains("password=") ? extractValue(testData, "password") : "Password123!";
            RegisterPage rp = new RegisterPage(driver);
            rp.open()
              .enterFirstName(extractOrDefault(testData, "firstName", "Auto"))
              .enterLastName(extractOrDefault(testData, "lastName", "Tester"))
              .enterEmail(email)
              .enterTelephone(extractOrDefault(testData, "telephone", "5551234567"))
              .enterPassword(password)
              .acceptPrivacyPolicy()
              .submit();

            AccountSuccessPage asp = new AccountSuccessPage(driver);
            String heading = asp.getHeading();
            Assert.assertTrue(heading.toLowerCase().contains(expected.toLowerCase()) || heading.toLowerCase().contains("account"),
                    tcId + " - Expected heading to contain: " + expected + " but got: " + heading);
        } else if (steps.toLowerCase().contains("login")) {
            String email = extractOrDefault(testData, "email", "demo@example.com");
            String password = extractOrDefault(testData, "password", "password");
            LoginPage lp = new LoginPage(driver);
            lp.open()
              .enterEmail(email)
              .enterPassword(password)
              .submit();

            if (expected.toLowerCase().contains("success") || expected.toLowerCase().contains("account")) {
                AccountSuccessPage asp = new AccountSuccessPage(driver);
                String heading = asp.getHeading();
                Assert.assertTrue(heading.toLowerCase().contains("account") || heading.toLowerCase().contains(expected.toLowerCase()),
                        tcId + " - Expected account success, got: " + heading);
            } else {
                String alert = lp.getAlert();
                Assert.assertTrue(!alert.isEmpty() && alert.toLowerCase().contains(expected.toLowerCase()),
                        tcId + " - Expected login alert containing: " + expected + " but got: " + alert);
            }
        } else if (steps.toLowerCase().contains("logout")) {
            HeaderComponent header = new HeaderComponent(driver);
            header.openMyAccount();
            header.logout();
            Assert.assertTrue(header.isLoginVisible(), tcId + " - Expected login link visible after logout");
        } else {
            // No simple mapping — mark as skipped (or fail if you prefer)
            Assert.fail(tcId + " - Steps could not be parsed: " + steps);
        }
    }

    private String extractValue(String testData, String key) {
        for (String kv : testData.split(";")) {
            String[] parts = kv.split("=", 2);
            if (parts.length == 2 && parts[0].trim().equalsIgnoreCase(key)) {
                return parts[1].trim();
            }
        }
        return "";
    }

    private String extractOrDefault(String testData, String key, String defaultVal) {
        String v = extractValue(testData, key);
        return v.isEmpty() ? defaultVal : v;
    }
}