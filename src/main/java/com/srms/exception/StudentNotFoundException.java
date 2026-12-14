package com.srms.exception;

/**
 * Custom unchecked exception thrown when a student ID does not exist.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("Student record not found with ID: " + id);
    }
}
