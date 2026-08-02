package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory storage for expenses. Data lives only for the lifetime of the
 * running application (as permitted by the assignment - no database required).
 * ConcurrentHashMap + AtomicLong are used so the API stays thread-safe if
 * multiple requests come in at once.
 */
@Repository
public class ExpenseRepository {

    private final Map<Long, Expense> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public Expense save(Expense expense) {
        long id = idGenerator.incrementAndGet();
        expense.setId(id);
        store.put(id, expense);
        return expense;
    }

    public List<Expense> findAll() {
        return List.copyOf(store.values());
    }

    public Optional<Expense> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
