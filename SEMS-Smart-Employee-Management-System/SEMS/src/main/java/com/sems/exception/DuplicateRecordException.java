package com.sems.exception;

/** Thrown when a uniqueness constraint (e.g. duplicate email or employee ID) would be violated. */
public class DuplicateRecordException extends Exception {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
