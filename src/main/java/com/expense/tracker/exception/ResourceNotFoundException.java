package com.expense.tracker.exception;

// This exception is thrown when something is not found
// Example: "Category with id 99 does not exist"
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}