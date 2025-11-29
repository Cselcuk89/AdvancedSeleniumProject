```markdown
Mail verification for TC_RF_002 (how to configure and run)

Overview
- TC_RF_002 now includes real email verification using IMAP polling (MailUtil).
- The test registers a new account, polls a configured IMAP mailbox for a confirmation email, verifies the subject/from/body (basic checks), extracts the first link from the email body and navigates to it to confirm it lands on the Login page.

Required runtime system properties (do NOT store secrets in code)
- Enable the email-check test:
  -Dmail.check.enabled=true

- IMAP connection properties (example for Mailtrap or MailHog IMAP):
  -Dimap.host=imap.mailtrap.io
  -Dimap.port=993
  -Dimap.user=<imap-username>
  -Dimap.password=<imap-password>

- Email expectations (optional)
  -Dmail.subject.contains="Thank you for registering"
  -Dmail.expected.from="no-reply@example.com"
  -Dmail.timeout.seconds=60

How to run locally (example)
1) Ensure you have a test mailbox that receives the app's registration emails (Mailtrap/MailHog or a test IMAP account).
2) Run:
   mvn -Dtest=RegisterFunctionalTests \
       -Dmail.check.enabled=true \
       -Dimap.host=imap.mailtrap.io \
       -Dimap.port=993 \
       -Dimap.user=YOUR_IMAP_USER \
       -Dimap.password=YOUR_IMAP_PASSWORD \
       -Dmail.subject.contains="Thank you for registering" \
       -Dmail.timeout.seconds=90 \
       -Dtest=RegisterFunctionalTests#tc_rf_002_registerSendsConfirmationEmail test

Security notes
- Never commit credentials (imap.user/imap.password) to source control.
- Use CI secrets (GitHub Actions secrets) or environment variables in your runner. Pass them into Maven with -D or configure surefire to load from env vars.
- For development, Mailtrap is convenient because it avoids sending emails to real addresses and offers IMAP access.

Troubleshooting
- If MailUtil returns null, increase -Dmail.timeout.seconds; also verify the app actually sends to the mailbox you configured.
- If the email body is HTML with a link generated via javascript/templates, ensure the emitted HTML contains a real href; MailUtil attempts to extract href="" values and any plain http(s) URL.

Extending checks
- You can add stronger validations (exact match of subject/body) by passing expected values via system properties and adding assertions in RegisterFunctionalTests.
- You can also implement token extraction and an endpoint health check if the link contains a token to verify.
```