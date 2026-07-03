package com.epam.gym.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationUtilsTest {

    @Test
    void returnsValueWhenPresent() {
        assertEquals("John", ValidationUtils.requireText("John", "First name"));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationUtils.requireText(null, "First name"));
    }

    @Test
    void rejectsBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationUtils.requireText("   ", "First name"));
    }
}
