package com.epam.gym.service;

import org.springframework.stereotype.Component;

import java.util.function.Predicate;

/**
 * Builds a username from a first and last name
 * When that value is already taken, the smallest serial number that makes
 * it unique is appended.
 */
@Component
public class UsernameGenerator {

    public String generate(String firstName, String lastName, Predicate<String> taken) {
        String base = firstName + "." + lastName;
        if (!taken.test(base)) {
            return base;
        }
        int suffix = 1;
        String candidate = base + suffix;
        while (taken.test(candidate)) {
            suffix++;
            candidate = base + suffix;
        }
        return candidate;
    }
}
