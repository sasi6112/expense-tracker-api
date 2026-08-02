package com.expensetracker.exception;

// Thrown when the category field is missing or blank.
public class InvalidCategoryException extends RuntimeException {

    public InvalidCategoryException() {
        super();
    }

    @Override
    public String getMessage() {
        return "Category cannot be empty";
    }
}
