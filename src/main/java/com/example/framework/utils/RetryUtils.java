package com.example.framework.utils;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Simple retry utility with exponential backoff.
 */
public final class RetryUtils {
    private RetryUtils() {}

    public static <T> T retry(Supplier<T> action, int maxAttempts, Duration initialDelay) {
        int attempts = 0;
        Duration delay = initialDelay;
        while (true) {
            try {
                return action.get();
            } catch (Exception e) {
                attempts++;
                if (attempts >= maxAttempts) {
                    throw e;
                }
                try {
                    Thread.sleep(delay.toMillis());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(ie);
                }
                delay = delay.plus(delay); // exponential
            }
        }
    }
}