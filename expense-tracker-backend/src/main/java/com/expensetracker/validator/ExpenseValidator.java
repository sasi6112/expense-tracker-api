package com.expensetracker.validator;

import com.expensetracker.exception.InvalidAmountException;
import com.expensetracker.exception.InvalidCategoryException;
import com.expensetracker.exception.InvalidDateException;
import com.expensetracker.exception.InvalidTitleException;
import com.expensetracker.model.Expense;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Checks every field of an Expense before it is saved.
 * Kept as a plain class with simple if-checks (no annotations) so the
 * validation logic and error messages are easy to follow and change.
 */
@Component
public class ExpenseValidator {

    public void validate(Expense expense) {
        validateTitle(expense.getTitle());
        validateAmount(expense.getAmount());
        validateCategory(expense.getCategory());
        validateDate(expense.getDate());
    }

    private void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTitleException();
        }
    }

    private void validateAmount(Double amount) {
        if (amount == null || amount <= 0) {
            throw new InvalidAmountException(amount);
        }
    }

    private void validateCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidCategoryException();
        }
    }

    private void validateDate(LocalDate date) {
        if (date == null) {
            throw new InvalidDateException("Date is required");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new InvalidDateException("Date cannot be in the future");
        }
    }
}
