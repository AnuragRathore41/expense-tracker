package com.expense.tracker.exception;

import java.time.LocalDateTime;

// This is the clean error message sent to user
// Instead of ugly Java errors, user sees this nice format
public class ErrorResponse {

    private int status;           // Error code: 400, 404, 500
    private String message;       // Human readable message
    private LocalDateTime timestamp; // When error happened

    public ErrorResponse(int status, String message) {
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    // Getters
    public int getStatus() { return status; }
    public String getMessage() { return message; }
    public LocalDateTime getTimestamp() { return timestamp; }
}