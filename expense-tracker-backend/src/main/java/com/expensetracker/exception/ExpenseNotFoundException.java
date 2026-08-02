package com.expensetracker.exception;

// Thrown when someone tries to fetch or delete an expense that doesn't exist.
public class ExpenseNotFoundException extends RuntimeException {

    private final Long expenseId;

    public ExpenseNotFoundException(Long expenseId) {
        super();
        this.expenseId = expenseId;
    }

    @Override
    public String getMessage() {
        return "Expense with id " + expenseId + " was not found";
    }
}
