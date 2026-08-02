package com.expensetracker.service;

import com.expensetracker.exception.ExpenseNotFoundException;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.validator.ExpenseValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ExpenseValidator expenseValidator;

    public Expense addExpense(Expense expense) {
        expenseValidator.validate(expense);
        return expenseRepository.save(expense);
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public List<Expense> getExpensesByCategory(String category) {
        return expenseRepository.findAll().stream()
                .filter(expense -> expense.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    public double getTotalExpenses() {
        return expenseRepository.findAll().stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public double getTotalExpensesByCategory(String category) {
        return getExpensesByCategory(category).stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public void deleteExpense(Long id) {
        boolean deleted = expenseRepository.deleteById(id);
        if (!deleted) {
            throw new ExpenseNotFoundException(id);
        }
    }
}
