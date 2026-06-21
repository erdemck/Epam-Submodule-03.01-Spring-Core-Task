package com.epam.gym.service;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsernameGeneratorTest {

    private final UsernameGenerator generator = new UsernameGenerator();

    @Test
    void usesPlainBaseWhenFree() {
        String username = generator.generate("John", "Smith", taken -> false);

        assertEquals("John.Smith", username);
    }

    @Test
    void appendsSerialWhenBaseTaken() {
        Predicate<String> existing = Set.of("John.Smith")::contains;

        String username = generator.generate("John", "Smith", existing);

        assertEquals("John.Smith1", username);
    }

    @Test
    void incrementsUntilUnique() {
        Predicate<String> existing = Set.of("John.Smith", "John.Smith1", "John.Smith2")::contains;

        String username = generator.generate("John", "Smith", existing);

        assertEquals("John.Smith3", username);
    }
}
