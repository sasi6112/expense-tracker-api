package com.expensetracker.controller;

import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    // Add an expense
    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody Expense expense) {
        Expense saved = expenseService.addExpense(expense);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // View all expenses, or filter by category using ?category=Food
    @GetMapping
    public ResponseEntity<List<Expense>> getExpenses(
            @RequestParam(required = false) String category) {
        List<Expense> expenses = (category == null || category.isBlank())
                ? expenseService.getAllExpenses()
                : expenseService.getExpensesByCategory(category);
        return ResponseEntity.ok(expenses);
    }

    // Explicit filter-by-category path, e.g. /api/expenses/category/Food
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Expense>> getExpensesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(expenseService.getExpensesByCategory(category));
    }

    // Overall total
    @GetMapping("/total")
    public ResponseEntity<Map<String, Object>> getTotal() {
        Map<String, Object> response = new HashMap<>();
        response.put("total", expenseService.getTotalExpenses());
        return ResponseEntity.ok(response);
    }

    // Total for one category
    @GetMapping("/total/category/{category}")
    public ResponseEntity<Map<String, Object>> getTotalByCategory(@PathVariable String category) {
        Map<String, Object> response = new HashMap<>();
        response.put("category", category);
        response.put("total", expenseService.getTotalExpensesByCategory(category));
        return ResponseEntity.ok(response);
    }

    // Delete an expense
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}
