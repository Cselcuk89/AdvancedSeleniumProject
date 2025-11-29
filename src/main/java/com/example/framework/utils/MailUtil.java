package com.example.framework.utils;

import javax.mail.*;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimeMessage;
import java.time.Duration;
import java.time.Instant;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MailUtil: simple IMAP poller and helper to extract the first link from an email.
 *
 * Usage notes:
 * - This utility uses IMAPS (IMAP over SSL). Supply IMAP host/port/user/password as system properties,
 *   or pass them directly when calling.
 * - The waitForEmail method polls the INBOX until a message with subject containing subjectContains is found,
 *   or until timeout elapses.
 *
 * Security: never commit credentials. Provide them at runtime via -Dimap.host/... or env vars forwarded to CI.
 */
public final class MailUtil {
    private MailUtil() {}

    /**
     * Poll INBOX for an email whose subject contains subjectContains.
     * @return the found Message (MimeMessage) or null if none found in timeout
     */
    public static MimeMessage waitForEmail(String host, int port, String user, String password,
                                           String subjectContains, Duration timeout) throws Exception {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        // Additional properties to avoid long hangs
        props.put("mail.imaps.timeout", "10000");
        props.put("mail.imaps.connectiontimeout", "10000");

        Session session = Session.getInstance(props);
        try (Store store = session.getStore("imaps")) {
            store.connect(host, port, user, password);
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            Instant end = Instant.now().plus(timeout);
            while (Instant.now().isBefore(end)) {
                Message[] messages = inbox.getMessages();
                for (int i = messages.length - 1; i >= 0; i--) { // check newest first
                    Message m = messages[i];
                    String subj = m.getSubject() == null ? "" : m.getSubject();
                    if (subj.toLowerCase().contains(subjectContains.toLowerCase())) {
                        return (MimeMessage) m;
                    }
                }
                Thread.sleep(2000);
                // refresh folder
                inbox.close(false);
                inbox.open(Folder.READ_ONLY);
            }
            return null;
        }
    }

    /**
     * Extract the textual content (plain text or html) from a Message.
     */
    public static String getTextFromMessage(Message message) throws Exception {
        if (message == null) return "";
        Object content = message.getContent();
        if (content instanceof String) {
            return (String) content;
        } else if (content instanceof MimeMultipart) {
            MimeMultipart mime = (MimeMultipart) content;
            return getTextFromMimeMultipart(mime);
        } else {
            return content.toString();
        }
    }

    private static String getTextFromMimeMultipart(MimeMultipart mime) throws Exception {
        StringBuilder result = new StringBuilder();
        int count = mime.getCount();
        for (int i = 0; i < count; i++) {
            BodyPart bp = mime.getBodyPart(i);
            Object partContent = bp.getContent();
            if (partContent instanceof String) {
                result.append((String) partContent);
            } else if (partContent instanceof MimeMultipart) {
                result.append(getTextFromMimeMultipart((MimeMultipart) partContent));
            }
        }
        return result.toString();
    }

    /**
     * Extracts the first HTTP/HTTPS URL found in the message text (body or html).
     * Returns null if none found.
     */
    public static String extractFirstLink(Message message) throws Exception {
        String text = getTextFromMessage(message);
        if (text == null || text.isEmpty()) return null;
        // Look for href or plain http(s) links
        Pattern hrefPattern = Pattern.compile("href\\s*=\\s*\"(https?://[^\"]+)\"", Pattern.CASE_INSENSITIVE);
        Matcher m = hrefPattern.matcher(text);
        if (m.find()) {
            return m.group(1);
        }
        // fallback: find any http(s) url
        Pattern urlPattern = Pattern.compile("(https?://[^\\s'\"<>]+)", Pattern.CASE_INSENSITIVE);
        m = urlPattern.matcher(text);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }
}