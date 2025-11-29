```markdown
Login Test Implementation Notes & How I mapped your spreadsheet (TC_LF_001 .. TC_LF_023)

Overview
- Implemented LoginPage (enhanced) and LoginFunctionalTests mapping the sheet scenarios to TestNG tests.
- Tests favor robustness and are cautious about environment-specific checks (clipboard, session persistence, long waits).
- Tests use system properties to avoid hard-coding sensitive credentials.

Key files added/updated
- src/main/java/com/example/framework/pages/LoginPage.java
- src/test/java/com/example/tests/LoginFunctionalTests.java

How tests map to your cases
- TC_LF_001 -> tc_lf_001_validLogin()
  * Uses system properties login.valid.email / login.valid.password, defaults to amotoori3@gmail.com / 12345 if not provided.
- TC_LF_002 -> tc_lf_002_invalidCredentials()
- TC_LF_003 -> tc_lf_003_invalidEmailValidPassword()
- TC_LF_004 -> tc_lf_004_validEmailInvalidPassword()
- TC_LF_005 -> tc_lf_005_emptyCredentials()
- TC_LF_006 -> tc_lf_006_forgottenPasswordLink()
- TC_LF_007 -> tc_lf_007_keyboardLogin() (uses Actions sendKeys/Tab/Enter)
- TC_LF_008 -> tc_lf_008_placeholders()
- TC_LF_009 -> tc_lf_009_backButtonKeepsLoggedIn()
- TC_LF_010 -> tc_lf_010_logoutAndBackShouldNotReLogin()
- TC_LF_011 -> tc_lf_011_inactiveAccount() (guarded: set -Dlogin.inactive.enabled=true and credentials)
- TC_LF_012 -> tc_lf_012_unsuccessfulAttemptsLockout() (guarded: enable -Dlogin.lockout.test.enabled=true)
- TC_LF_013 -> tc_lf_013_passwordHidden()
- TC_LF_014 -> tc_lf_014_copyPasswordDisabled() (guarded: enable -Dlogin.clipboard.test.enabled=true; clipboard tests are environment-dependent)
- TC_LF_015 -> tc_lf_015_passwordNotInPageSource()
- TC_LF_016 -> tc_lf_016_changePasswordFlow() (guarded: enable and provide credentials)
- TC_LF_017 -> tc_lf_017_sessionAfterBrowserClose() (skipped - requires environment-specific browser persistence)
- TC_LF_018 -> tc_lf_018_sessionTimeout() (skipped - requires long wait)
- TC_LF_019 -> tc_lf_019_navigationFromLoginPage()
- TC_LF_020 -> tc_lf_020_multipleNavigationPathsToLogin()
- TC_LF_021 -> tc_lf_021_loginPageMeta()
- TC_LF_022 -> tc_lf_022_loginPageUI()
- TC_LF_023 -> tc_lf_023_crossEnvironmentLogin()

Running tests
- Run all login tests:
  mvn -Dtest=LoginFunctionalTests test

- Run a single test (example):
  mvn -Dtest=LoginFunctionalTests#tc_lf_001_validLogin test

- Override credentials (recommended to avoid hard-coded secrets):
  mvn -Dtest=LoginFunctionalTests#tc_lf_001_validLogin -Dlogin.valid.email=you@example.com -Dlogin.valid.password=YourPass test

Environment-dependent tests
- Clipboard test (TC_LF_014):
  - Enable via -Dlogin.clipboard.test.enabled=true
  - May fail or be skipped in headless CI; use local desktop browser to run.
- Inactive account / change-password flow:
  - Provide credentials via system properties and enable the test with the respective property flags described in the test class.
- Lockout test (TC_LF_012):
  - Enable via -Dlogin.lockout.test.enabled=true
  - Adjust threshold with -Dlogin.lockout.threshold=N (default 5)
- Session persistence and timeout:
  - These are environment-specific and require dedicated test strategies (persistent browser profiles, long-running test runner).

Notes and guidance (for learning)
- Actions-based keyboard automation:
  - We used Actions.sendKeys and element clicks to simulate tabbing and Enter. Keyboard-only flows can be brittle; prefer focusing on functional inputs unless accessibility testing is needed.
- Guarded tests:
  - Tests that rely on system or external state are guarded and skipped unless the tester explicitly enables them. This avoids false failures in CI or when running locally without the necessary infrastructure.
- Assertions:
  - Where UI text can vary, assertions use contains()/lowercase checks. If you want exact match to the ER column values in your spreadsheet, provide exact expected strings and I will tighten assertions to equals().
- Extensibility:
  - The tests use BasePage functional patterns, making them easy to adapt to new selectors or flows. Add more page-level helpers for account/profile pages if you want to assert stored profile values.

If you'd like me to:
- Convert all contains() checks to exact-string checks using your sheet's ER column strings, I will do so — confirm you want strict matching.
- Implement persistent session and timeout tests, I will add them but need environment details (how sessions persist, session cookie name, etc.)
- Push these changes and open a PR in your repository — provide owner/repo and I will create a branch and PR with mapping details.

```