package com.epam.gym.service;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordGeneratorTest {

    private final PasswordGenerator generator = new PasswordGenerator();

    @Test
    void generatesTenCharacterPassword() {
        assertEquals(10, generator.generate().length());
    }

    @Test
    void generatesOnlyAlphanumericCharacters() {
        assertTrue(generator.generate().matches("[A-Za-z0-9]{10}"));
    }

    @Test
    void generatesVaryingPasswords() {
        Set<String> produced = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            produced.add(generator.generate());
        }
        // With a 10-char random space, 100 draws practically never all collide.
        assertTrue(produced.size() > 90);
    }
}
