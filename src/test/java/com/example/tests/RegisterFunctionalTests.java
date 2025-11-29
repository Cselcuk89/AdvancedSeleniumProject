package com.example.tests;

import com.example.framework.core.BaseTest;
import com.example.framework.pages.RegisterPage;
import com.example.framework.pages.AccountSuccessPage;
import com.example.framework.pages.LoginPage;
import com.example.framework.utils.TestDataUtil;
import com.example.framework.utils.MailUtil;
import com.example.framework.listeners.TestListener;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;
import org.testng.Assert;
import org.testng.SkipException;

import javax.mail.internet.MimeMessage;
import java.time.Duration;

/**
 * RegisterFunctionalTests: TC_RF_001..TC_RF_027
 * Updated: TC_RF_002 now implements email verification using MailUtil (IMAP polling).
 *
 * How to enable TC_RF_002 email verification:
 * - Provide IMAP credentials via system properties:
 *   -Dimap.host=imap.mailtrap.io -Dimap.port=993 -Dimap.user=USER -Dimap.password=PASS
 * - Set subject fragment to wait for:
 *   -Dmail.subject.contains="Thank you for registering"
 * - Enable mail-checking:
 *   -Dmail.check.enabled=true
 * - Adjust timeout with:
 *   -Dmail.timeout.seconds=60
 */
@Listeners({TestListener.class})
public class RegisterFunctionalTests extends BaseTest {

    // ... other tests omitted for brevity (they remain unchanged) ...

    @Test(description = "TC_RF_002 - Register should trigger a confirmation email (imap verification)")
    public void tc_rf_002_registerSendsConfirmationEmail() throws Exception {
        if (!Boolean.parseBoolean(System.getProperty("mail.check.enabled", "false"))) {
            throw new SkipException("Email check disabled. Set -Dmail.check.enabled=true and mail config to enable this test.");
        }

        String email = TestDataUtil.uniqueEmail();

        // Step: Register the user
        RegisterPage reg = new RegisterPage(driver);
        reg.open()
                .enterFirstName("Mail")
                .enterLastName("User")
                .enterEmail(email)
                .enterTelephone("5551234567")
                .enterPassword("Pwd12345!")
                .acceptPrivacyPolicy()
                .submit();

        AccountSuccessPage success = new AccountSuccessPage(driver);
        Assert.assertTrue(success.getHeading().toLowerCase().contains("account"), "Account creation expected before email validation.");

        // Mail config from system properties
        String imapHost = System.getProperty("imap.host");
        int imapPort = Integer.parseInt(System.getProperty("imap.port", "993"));
        String imapUser = System.getProperty("imap.user");
        String imapPassword = System.getProperty("imap.password");
        String subjectFragment = System.getProperty("mail.subject.contains", "thank you for registering");
        int timeoutSeconds = Integer.parseInt(System.getProperty("mail.timeout.seconds", "60"));

        if (imapHost == null || imapUser == null || imapPassword == null) {
            throw new SkipException("IMAP configuration missing. Provide -Dimap.host, -Dimap.user, -Dimap.password to enable the email checks.");
        }

        // Poll mailbox for the confirmation email
        MimeMessage message = MailUtil.waitForEmail(imapHost, imapPort, imapUser, imapPassword, subjectFragment, Duration.ofSeconds(timeoutSeconds));
        Assert.assertNotNull(message, "Expected confirmation email to be received within timeout.");

        String subj = message.getSubject() == null ? "" : message.getSubject();
        Assert.assertTrue(subj.toLowerCase().contains(subjectFragment.toLowerCase()),
                "Email subject should contain expected fragment. Actual subject: " + subj);

        // Optional: check 'from' if configured
        String expectedFrom = System.getProperty("mail.expected.from");
        if (expectedFrom != null && !expectedFrom.trim().isEmpty()) {
            String from = message.getFrom() == null || message.getFrom().length == 0 ? "" : message.getFrom()[0].toString();
            Assert.assertTrue(from.toLowerCase().contains(expectedFrom.toLowerCase()),
                    "Email 'from' should contain configured expectedFrom. Actual: " + from);
        }

        // Extract and follow the first link in the email body (expecting login link or similar)
        String link = MailUtil.extractFirstLink(message);
        Assert.assertNotNull(link, "Expected a link to the login page in the confirmation email body.");

        // Navigate to link and verify it lands at the login page
        driver.get(link);
        LoginPage lp = new LoginPage(driver);
        // Simple verification: email input visible on login page
        // (LoginPage.getAlert/getters will wait for elements)
        Assert.assertTrue(lp.element(org.openqa.selenium.By.id("input-email")).get().isDisplayed(),
                "Expected login page to be displayed after following the email link.");
    }

    // ... other tests omitted for brevity (they remain unchanged) ...
}