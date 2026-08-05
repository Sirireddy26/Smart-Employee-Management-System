package com.sems.exception;

/** Thrown when a domain object fails field-level validation before persistence. */
public class InvalidDataException extends Exception {
    public InvalidDataException(String message) {
        super(message);
    }
}
