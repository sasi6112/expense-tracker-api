package com.expensetracker.exception;

// Thrown when the title field is missing or blank.
public class InvalidTitleException extends RuntimeException {

    public InvalidTitleException() {
        super();
    }

    @Override
    public String getMessage() {
        return "Title cannot be empty";
    }
}
