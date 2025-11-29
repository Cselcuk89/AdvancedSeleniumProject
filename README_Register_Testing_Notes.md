```markdown
Register Test Implementation Notes & How I mapped your spreadsheet

Overview
- File: RegisterFunctionalTests.java implements a mapping of many TC_RF_x rows from your sheet.
- File: RegisterPage.java contains enhanced capabilities to perform and validate register page interactions.
- These files are designed to plug into the previously-provided framework (DriverFactory, BasePage, WaitUtils, TestDataUtil, TestListener).

Mapping of spreadsheet rows to tests
- TC_RF_001 -> tc_rf_001_registerMandatoryFields()
  * Fills mandatory fields and asserts account success heading.
- TC_RF_002 -> tc_rf_002_registerSendsConfirmationEmail()
  * Stubbed: requires external mail capture. See "Email verification" below for integration steps.
- TC_RF_003 -> tc_rf_003_registerAllFieldsWithNewsletterYes()
  * Registers with Newsletter=Yes.
- TC_RF_004 -> tc_rf_004_mandatoryFieldValidations()
  * Submits an empty form, asserts field-level warnings.
- TC_RF_005 / TC_RF_006 -> Newsletter yes/no tests
- TC_RF_008 -> tc_rf_008_passwordMismatch()
  * Asserts "Password confirmation does not match" warning.
- TC_RF_009 -> tc_rf_009_existingEmailShouldFail()
  * Uses demo email or configurable existing email system property.
- TC_RF_010 -> tc_rf_010_invalidEmailFormats()
  * Iterates invalid emails and asserts error.
- TC_RF_011 -> tc_rf_011_invalidTelephoneFormats()
  * Iterates invalid telephones and asserts error.
- TC_RF_012 -> Keyboard-only test: marked as Skip. This requires more robust Actions-based workflow and is UI/selenium specific.
- TC_RF_013 -> tc_rf_013_verifyPlaceholders()
  * Asserts placeholders for inputs exist.
- TC_RF_014 -> tc_rf_014_mandatoryStarPresence()
  * Visual/label check (may need CSS-class update to be precise).
- TC_RF_016 -> tc_rf_016_spacesOnlyNotAllowed()
  * Submits spaces-only values and checks warnings.
- TC_RF_017 -> tc_rf_017_passwordComplexity()
  * Inputs weak password '12345' and asserts a warning appears (specific messaging can be tightened).
- TC_RF_019 -> tc_rf_019_trimLeadingTrailingSpaces()
  * Submits fields with leading/trailing spaces; success implies trimming. For DB-level verification, implement DB read.
- TC_RF_020 -> tc_rf_020_privacyNotSelectedByDefault()
  * Asserts privacy checkbox default state.
- TC_RF_021 -> tc_rf_021_registerWithoutPrivacyPolicy()
  * Submit without privacy consent and assert page-level warning.
- TC_RF_022 -> tc_rf_022_passwordHidden()
  * Asserts input type='password'.
- TC_RF_024 -> tc_rf_024_passwordConfirmMissing()
  * Submit password without confirm; assert warning.
- TC_RF_025 to TC_RF_027 -> Basic checks: breadcrumb/title/UI/compatibility stubs or smoke checks.

Selectors & Robustness
- Selector choices are conservative and commonly used on Tutorialsninja/OpenCart-based demos:
  - Inputs by id (input-firstname, input-email, etc.)
  - Field warnings discovered as sibling divs using classes text-danger / warning
  - Page-level alerts use ".alert.alert-danger"
- If your site uses different markup, update the locators in RegisterPage accordingly.

Email verification (TC_RF_002) — how to enable
- Options:
  1) Use MailHog / Mailtrap or a test SMTP capture. Set test-system to send emails to that local SMTP. Then configure IMAP/POP polling in test to fetch message.
  2) Use a dedicated test inbox (IMAP) and configure credentials via environment variables.
- To activate the email test, pass system properties:
  - -Dmail.check.enabled=true -Dimap.host=... -Dimap.user=... -Dimap.password=...
- Implement a MailUtil that uses JavaMail to poll the mailbox for a message addressed to the registration email used.

Database verification (TC_RF_015)
- The test currently asserts success page only.
- To verify DB storage:
  - Provide DB connection details securely as environment variables (never commit secrets).
  - Add a small DAO that queries the customers table for the test email.
  - Ensure tests run against a dedicated test DB or a snapshot environment.

Running tests
- Run single class:
  mvn -Dtest=RegisterFunctionalTests test
- Run mail-enabled test (if you configure IMAP):
  mvn -Dtest=RegisterFunctionalTests -Dmail.check.enabled=true test
- Use testng.xml to run across multiple classes.

Extending and hardening
- Convert the simple string-assertions to explicit message lookups (exact messages from your sheet).
- Parameterize tests via DataProviders to iterate more inputs (e.g., multiple invalid emails).
- Add a CSV/XLSX-driven data provider (we already discussed ExcelReader/CSVDataProvider) so you can feed the TestData column from your spreadsheet directly into each TC method.

Learning notes (why I implemented certain patterns)
- Functional elements (Supplier<WebElement>) defer lookup until action time; this reduces stale element errors when DOM updates occur.
- Explicit Waits in WaitUtils centralize waiting strategy and make locators deterministic.
- Test design favors small focused tests that map to single test-case IDs. This helps debugging and traceability to your sheet.
- Use of Allure @Step in page methods (already added in the other RegisterPage) creates a readable test trace in the report.
- Tests avoid hard-coded expectations where message text can vary; once you provide exact Expected column text I will convert assertions to exact-match checks.

If you want me to:
- Convert every TC_RF_### into a dedicated test method with exact expected message matching (I already created many). I will do the remaining ones and refine selectors to match exact site HTML.
- Push to your repository and open a PR: provide owner/repo (owner/name). I’ll push changes on a branch and create a PR titled "feature/register-tests-TC_RF_001-027".
- Integrate email and DB checks: provide secure access or tell me to implement mocks/stubs.

```