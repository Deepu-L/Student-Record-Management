package com.srms.exception;

/**
 * Custom unchecked exception thrown when attempting to save a duplicate USN.
 */
public class DuplicateUsnException extends RuntimeException {

    public DuplicateUsnException(String usn) {
        super("A student with USN '" + usn + "' already exists in the database.");
    }
}
