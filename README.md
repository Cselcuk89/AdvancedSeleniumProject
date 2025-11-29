```markdown
Additional steps to run Data-driven tests from your Google Sheet / XLSX

1) Place your XLSX file in the repository at:
   test-data/testcases.xlsx
   OR pass a custom path with -Dtestcases.file=/absolute/path/to/file.xlsx

2) Ensure the sheet name you want to use is in system property testcases.sheet (default: Sheet1).
   Example: -Dtestcases.sheet=Sheet1

3) Run tests (Maven):
   mvn clean test -Dtestcases.file=test-data/testcases.xlsx -Dtestcases.sheet=Sheet1

4) Alternatively, if you prefer to paste sheet rows in the chat, paste the rows for columns:
   TestCaseId | Title | Steps | Expected | TestData | Priority
   I will map them 1:1.

Mapping & how I will implement each test row
- For each row (map), I will parse:
  - TestCaseId -> test method name (sanitized)
  - Title -> Allure @Description / test description
  - Steps -> sequence of actions. I'll transform common phrases into page calls:
      - "Open register page", "Go to register" -> RegisterPage.open()
      - "Enter first name: John" -> RegisterPage.enterFirstName("John")
      - "Enter email: john@example.com" -> RegisterPage.enterEmail("john@example.com")
      - "Click Continue" -> RegisterPage.submit()
      - "Login with email X and password Y" -> LoginPage.open(); enterEmail(X); enterPassword(Y); submit();
      - "Logout" -> HeaderComponent.logout()
  - Expected -> strict assertion after mapping, e.g. check AccountSuccessPage.getHeading() equals or contains expected text; or check RegisterPage.getWarning() contains expected message.

- If Steps contain placeholders like {{email}} I will support TestData cell to override values (or use a unique generated email).

Security note:
- If sheet contains secret credentials, do NOT paste them. Instead provide test-only credentials or allow me to implement placeholders read from environment variables.

If you want me to push the code to a repository and implement tests directly from the Google Sheet:
- Either provide an owner/repo (owner/name) and confirm the XLSX will be uploaded at test-data/testcases.xlsx in the repo, or paste the sheet rows here.

```