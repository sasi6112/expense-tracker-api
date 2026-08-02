package com.expensetracker.exception;

// Thrown when the date field is missing or is set in the future.
public class InvalidDateException extends RuntimeException {

    private final String reason;

    public InvalidDateException(String reason) {
        super();
        this.reason = reason;
    }

    @Override
    public String getMessage() {
        return reason;
    }
}
