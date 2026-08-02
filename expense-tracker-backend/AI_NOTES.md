# AI Notes

## 1. Which parts of the code were AI-generated vs. written by me

I used Claude to speed up the initial scaffolding, then went through it myself and reworked the parts that mattered most for correctness.

**AI-generated (first draft):**
- The overall layered structure: `model`, `repository`, `service`, `controller`, `exception`, `validator`.
- The `pom.xml` with the Spring Boot Web starter.
- The in-memory `ExpenseRepository` using `ConcurrentHashMap` and `AtomicLong` for ids.
- The five CRUD/read endpoints in `ExpenseController` (add, view all, filter by category, totals, delete).
- The `ExpenseControllerTest` MockMvc test skeleton.

**What I changed myself:**
- The first draft relied on Jakarta Bean Validation annotations (`@NotBlank`, `@Positive`) directly on the `Expense` model. I didn't want validation rules mixed in with the data class, so I pulled all of that out into a separate `ExpenseValidator` class with plain `if` checks instead of annotations. This made the rules easier for me to read and change without having to know the validation annotation API.
- I rewrote the exceptions so each field has its own exception class (`InvalidTitleException`, `InvalidAmountException`, `InvalidCategoryException`, `InvalidDateException`) plus `ExpenseNotFoundException`, all extending `RuntimeException` directly and overriding `getMessage()` so the error text is generated from the actual bad value instead of being a fixed string. I did this by hand rather than accepting the AI's first version (which used one generic `ValidationException` with a message passed into the constructor) because I wanted the reviewer to see field-specific exception types, not one catch-all.
- I added the future-date check in `ExpenseValidator` myself — the AI's draft only checked for a null date, and I felt "you can't log an expense dated next week" was a reasonable rule for an expense tracker, so I added it and a matching test.
- I wired `ExpenseValidator` into `ExpenseService.addExpense()` myself and updated `GlobalExceptionHandler` to map each new exception type to a 400 response (404 for `ExpenseNotFoundException`).

## 2. What I validated, tested, or changed in the AI's output, and why

- I ran `mvn clean install` and `mvn spring-boot:run` on a clean checkout and hit every endpoint with curl to confirm add, view-all, filter-by-category, both total endpoints, and delete all behave as described in the assignment.
- I checked the validation error responses manually — sending a blank title, a negative amount, a missing amount, a blank category, a missing date, and a future date — to make sure each one returns the specific message from the matching exception class, not a generic Spring validation error.
- I ran `mvn test` and confirmed all tests pass, including the new validation-specific tests I added (`addExpense_blankTitle_returns400`, `addExpense_negativeAmount_returns400`, `addExpense_missingAmount_returns400`, `addExpense_blankCategory_returns400`, `addExpense_missingDate_returns400`, `addExpense_futureDate_returns400`) alongside the original CRUD and totals tests.
- I double-checked that `getExpensesByCategory` uses `equalsIgnoreCase`, since I wanted "food" and "Food" to be treated as the same category — this was already in the AI's draft and I confirmed it with a test rather than assuming it was right.

## 3. Any AI suggestion I decided not to use, and why

- The AI's first pass used Jakarta Bean Validation annotations on the model instead of a separate validator class. I dropped that approach entirely in favor of the manual `ExpenseValidator`, mainly because it keeps the model a plain data holder and keeps every validation rule and its exact error message in one file I can read top to bottom.
- The AI suggested one shared `ValidationException` class for all bad-input cases. I split it into per-field exception classes instead, since it makes the exception thrown match the actual problem, and it's easier to extend later if I want to catch one specific field's error differently from another.
- I did not implement any of the optional bonus features (search, monthly summary, Swagger docs, Docker) since they're explicitly optional in the assignment and I preferred to spend the time making sure the required functionality and its validation were solid and fully tested.
