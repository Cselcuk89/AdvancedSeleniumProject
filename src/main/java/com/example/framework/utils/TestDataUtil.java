package com.example.framework.utils;

import java.util.UUID;

/**
 * Simple test data helper for generating unique emails and sample data.
 */
public final class TestDataUtil {
    private TestDataUtil() {}

    public static String uniqueEmail() {
        String token = UUID.randomUUID().toString().substring(0, 8);
        return "autotest+" + token + "@example.com";
    }
}