package com.epam.gym.util;

/**
 * Helper methods that check required fields before a create or update.
 */
public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
