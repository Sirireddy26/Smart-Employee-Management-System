package com.sems.model;

import com.sems.exception.InvalidDataException;

/**
 * Contract for any domain object that can validate its own field values
 * before being persisted. Implementing this keeps validation logic close
 * to the data it protects (a small Domain-Driven-Design touch).
 */
public interface Validatable {
    /**
     * @throws InvalidDataException if any field fails validation.
     */
    void validate() throws InvalidDataException;
}
