package com.expensetracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Covers every capability listed in the assignment email:
// add, view all, filter by category, totals (overall + by category), delete,
// plus the per-field validation rules.
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Map<String, Object> expense(String title, Object amount, String category, String date) {
        Map<String, Object> e = new HashMap<>();
        e.put("title", title);
        e.put("amount", amount);
        e.put("category", category);
        e.put("date", date);
        return e;
    }

    // ---- Add an expense ----

    @Test
    void addExpense_savesAndReturnsIt() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("Groceries", 45.50, "Food", "2026-07-01"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Groceries"))
                .andExpect(jsonPath("$.amount").value(45.50))
                .andExpect(jsonPath("$.category").value("Food"))
                .andExpect(jsonPath("$.date").value("2026-07-01"));
    }

    // ---- Field validation ----

    @Test
    void addExpense_blankTitle_returns400() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("", 20.0, "Food", "2026-07-01"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Title cannot be empty"));
    }

    @Test
    void addExpense_negativeAmount_returns400() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("Snacks", -5.0, "Food", "2026-07-01"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Amount must be greater than zero, but got -5.0"));
    }

    @Test
    void addExpense_missingAmount_returns400() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("Snacks", null, "Food", "2026-07-01"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Amount is required"));
    }

    @Test
    void addExpense_blankCategory_returns400() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("Snacks", 10.0, "", "2026-07-01"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Category cannot be empty"));
    }

    @Test
    void addExpense_missingDate_returns400() throws Exception {
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("Snacks", 10.0, "Food", null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Date is required"));
    }

    @Test
    void addExpense_futureDate_returns400() throws Exception {
        String futureDate = LocalDate.now().plusDays(5).toString();
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("Snacks", 10.0, "Food", futureDate))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Date cannot be in the future"));
    }

    // ---- View all expenses ----

    @Test
    void getExpenses_returnsAllExpenses() throws Exception {
        mockMvc.perform(post("/api/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        expense("Bus ticket", 5.0, "Transport", "2026-07-02"))));

        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // ---- Filter by category ----

    @Test
    void getExpensesByCategory_returnsOnlyThatCategory() throws Exception {
        mockMvc.perform(post("/api/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        expense("Movie", 12.0, "Entertainment", "2026-07-03"))));

        mockMvc.perform(get("/api/expenses/category/Entertainment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.category == 'Entertainment')]").exists());
    }

    @Test
    void getExpenses_withCategoryQueryParam_filtersCorrectly() throws Exception {
        mockMvc.perform(post("/api/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        expense("Electricity bill", 60.0, "Utilities", "2026-07-04"))));

        mockMvc.perform(get("/api/expenses").param("category", "Utilities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.category == 'Utilities')]").exists());
    }

    // ---- Totals ----

    @Test
    void getTotal_returnsOverallTotal() throws Exception {
        mockMvc.perform(get("/api/expenses/total"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").exists());
    }

    @Test
    void getTotalByCategory_returnsCategoryTotal() throws Exception {
        mockMvc.perform(post("/api/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                        expense("Taxi", 15.0, "Transport", "2026-07-05"))));

        mockMvc.perform(get("/api/expenses/total/category/Transport"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Transport"))
                .andExpect(jsonPath("$.total").exists());
    }

    // ---- Delete ----

    @Test
    void deleteExpense_removesIt() throws Exception {
        String response = mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                expense("Coffee", 3.5, "Food", "2026-07-06"))))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(delete("/api/expenses/" + id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteExpense_nonExistentId_returns404() throws Exception {
        mockMvc.perform(delete("/api/expenses/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Expense with id 999999 was not found"));
    }
}
