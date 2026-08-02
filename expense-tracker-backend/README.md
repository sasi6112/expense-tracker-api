# Smart Expense Tracker API

A REST API to manage personal expenses, built for the Software Engineering Apprenticeship 2026 take-home assignment.

- **Stack:** Java 17, Spring Boot 3.3, Maven
- **Storage:** in-memory (`ConcurrentHashMap`), no database required — data resets when the app restarts

## What it does

- Add an expense (title, amount, category, date)
- View all expenses
- Filter expenses by category
- Calculate total expenses (overall and by category)
- Delete an expense

## Project structure

```
your-repo/
  README.md
  AI_NOTES.md
  pom.xml
  src/
    main/java/com/expensetracker/
      ExpenseTrackerApplication.java
      model/Expense.java
      repository/ExpenseRepository.java
      service/ExpenseService.java
      controller/ExpenseController.java
      validator/ExpenseValidator.java
      exception/
        ExpenseNotFoundException.java
        InvalidTitleException.java
        InvalidAmountException.java
        InvalidCategoryException.java
        InvalidDateException.java
        GlobalExceptionHandler.java
    main/resources/application.properties
    test/java/com/expensetracker/controller/ExpenseControllerTest.java
```

## Prerequisites

- Java 17+
- Maven 3.8+

## Install, run, test

```bash
mvn clean install
mvn spring-boot:run
```

The API starts on **http://localhost:8080**.

Run the tests:

```bash
mvn test
```

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/expenses` | Add an expense. Body: `{ "title": "Groceries", "amount": 45.5, "category": "Food", "date": "2026-07-30" }` |
| GET | `/api/expenses` | Get all expenses |
| GET | `/api/expenses?category=Food` | Get expenses filtered by category |
| GET | `/api/expenses/category/{category}` | Same filter, as a path param |
| GET | `/api/expenses/total` | Overall total of all expenses |
| GET | `/api/expenses/total/category/{category}` | Total for one category |
| DELETE | `/api/expenses/{id}` | Delete an expense by id |

Quick manual test with curl:

```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Content-Type: application/json" \
  -d '{"title":"Groceries","amount":45.50,"category":"Food","date":"2026-07-30"}'

curl http://localhost:8080/api/expenses
curl http://localhost:8080/api/expenses/total
```

## Notes on data storage

Expenses are stored in memory (a `ConcurrentHashMap` in `ExpenseRepository`), as allowed by the assignment. Restarting the app clears all data. Swapping this for a local JSON file or a database would only require changing `ExpenseRepository` — the service and controller layers wouldn't need to change.

## Design decisions

- **Layered architecture** (Controller → Service → Repository) to keep validation, business logic, and storage separate and testable.
- **Field injection with `@Autowired`** and plain getters/setters instead of Lombok, to keep the code dependency-light and easy to read at a glance.
- **Manual validation, not annotations.** Instead of `@NotBlank`/`@Positive` on the model, all field rules live in `ExpenseValidator` as plain `if` checks. `ExpenseService.addExpense()` calls it before saving. This keeps `Expense` a plain data holder and keeps every validation rule in one readable place.
- **One exception class per field**, each extending `RuntimeException` directly and overriding `getMessage()` to build the message from the actual bad value: `InvalidTitleException`, `InvalidAmountException`, `InvalidCategoryException`, `InvalidDateException`, plus `ExpenseNotFoundException` for the delete/lookup case.
- **`@RestControllerAdvice`** (`GlobalExceptionHandler`) catches each exception type and returns a consistent JSON error body — 400 for validation failures, 404 for a missing expense.
- **CORS enabled** on the controller (`@CrossOrigin(origins = "*")`) so any frontend can call the API during local testing.

## Validation rules

| Field | Rule | Exception |
|---|---|---|
| `title` | required, not blank | `InvalidTitleException` |
| `amount` | required, must be > 0 | `InvalidAmountException` |
| `category` | required, not blank | `InvalidCategoryException` |
| `date` | required, cannot be in the future | `InvalidDateException` |
