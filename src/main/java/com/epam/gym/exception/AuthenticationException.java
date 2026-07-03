package com.epam.gym.exception;

/**
 * Thrown when a username and password do not match a profile.
 */
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
