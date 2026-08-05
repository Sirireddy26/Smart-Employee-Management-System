package com.sems.exception;

/** Thrown when a lookup by ID does not match any stored record. */
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
