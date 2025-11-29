```markdown
Logout Test Implementation Notes & Mapping (TC_LG_001 .. TC_LG_011)

Overview
- Implemented LogoutFunctionalTests.java which maps the sheet's TC_LG_001..TC_LG_011 to concrete TestNG tests.
- Added AccountLogoutPage and enhanced HeaderComponent to make the logout flows robust and readable.
- Tests use existing login utilities and TestDataUtil to generate or use configured credentials.

How each test maps
- TC_LG_001 -> tc_lg_001_logoutViaMyAccount()
  * Login, select Logout from My Account, assert Account Logout page and that Login link appears.
- TC_LG_002 -> tc_lg_002_logoutViaRightColumn()
  * Login, click Logout from Right Column or fallback to menu, assert logout behavior.
- TC_LG_003 -> tc_lg_003_sessionPersistenceAfterBrowserClose()
  * Skipped: requires persistent browser profiles, not implemented here.
- TC_LG_004 -> tc_lg_004_logoutAndBackShouldNotRelogin()
  * Logout then navigate back — user should remain logged out.
- TC_LG_005 -> tc_lg_005_logoutNotShownBeforeLogin()
  * Ensure Logout is not visible in My Account menu prior to login.
- TC_LG_006 -> tc_lg_006_logoutNotInRightColumnBeforeLogin()
  * Ensure Logout link not in Right Column before login.
- TC_LG_007 -> tc_lg_007_logoutFromOneDeviceShouldLogOutOther()
  * Skipped: multi-device scenario requires separate sessions on different machines/browsers.
- TC_LG_008 -> tc_lg_008_logoutThenImmediateLogin()
  * Logout then login again immediately; assert successful login.
- TC_LG_009 -> tc_lg_009_accountLogoutPageMeta()
  * Verify heading, breadcrumb, title, URL of Account Logout page.
- TC_LG_010 -> tc_lg_010_logoutUI()
  * Basic UI smoke checks for the logout option and logout page.
- TC_LG_011 -> tc_lg_011_logoutCrossEnvironment()
  * Smoke test for logout across environments.

How to run
- Run only logout tests:
  mvn -Dtest=LogoutFunctionalTests test

- Run a single logout test:
  mvn -Dtest=LogoutFunctionalTests#tc_lg_001_logoutViaMyAccount test

- Provide login credentials via system properties to avoid hard-coded accounts:
  mvn -Dtest=LogoutFunctionalTests#tc_lg_001_logoutViaMyAccount -Dlogin.valid.email=you@example.com -Dlogin.valid.password=YourPass test

Notes / Next steps
- TC_LG_003 and TC_LG_007 require multi-session setups or persistent browser profiles. If you need them automated:
  - Provide a mechanism to create two independent WebDriver sessions (two remote WebDriver nodes or two local browsers) and share session identifiers via central storage for verification, or use cloud infrastructure (BrowserStack/Sauce) to run coordinated sessions.
- If you want stricter UI checks (pixel-perfect, color of the * marker, exact spacing), integrate a visual testing solution (Applitools, or screenshot-diff) and provide baseline images.
- All tests attach screenshots on failure through TestListener and show Allure steps if you run Allure reporting.

If you want me to:
- Push these changes and open a PR to your GitHub repo, give me owner/repo and I will create branch feature/logout-tests-TC_LG_001-011 and open the PR with a checklist linking each test to the spreadsheet row.
- Implement multi-session testing for TC_LG_003 and TC_LG_007, tell me which remote/grid infrastructure you want (Selenium Grid, BrowserStack, Sauce) and I will design a coordinated session runner.

```