package com.expensetracker.exception;

// Thrown when amount is missing, zero, or negative.
public class InvalidAmountException extends RuntimeException {

    private final Double amount;

    public InvalidAmountException(Double amount) {
        super();
        this.amount = amount;
    }

    @Override
    public String getMessage() {
        if (amount == null) {
            return "Amount is required";
        }
        return "Amount must be greater than zero, but got " + amount;
    }
}
