package com.epam.gym;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ApplicationTest {

    @Test
    void mainRunsTheScenarioWithoutErrors() {
        assertDoesNotThrow(() -> Application.main(new String[]{}));
    }
}
