package com.sems.exception;

/** Thrown when a login attempt fails (bad credentials, or a deactivated account). */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
