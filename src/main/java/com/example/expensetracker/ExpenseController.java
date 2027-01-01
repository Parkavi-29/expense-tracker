
package com.example.expensetracker;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseRepository repository;

    private static final Set<String> CATEGORIES = Set.of(
        "Food", "Travel", "Shopping", "Bills", "Other"
    );

    public ExpenseController(ExpenseRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Expense> getExpenses(
            @RequestParam(required = false) String category) {

        List<Expense> expenses =
                repository.findAllByOrderByDateDescIdDesc();

        if (category == null || category.isBlank()
                || category.equalsIgnoreCase("All")) {
            return expenses;
        }

        return expenses.stream()
                .filter(e -> e.getCategory()
                        .equalsIgnoreCase(category))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Expense addExpense(
            @Valid @RequestBody ExpenseRequest request) {

        validateCategory(request.category());

        Expense expense = new Expense();
        copyRequest(request, expense);

        return repository.save(expense);
    }

    @PutMapping("/{id}")
    public Expense updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request) {

        validateCategory(request.category());

        Expense expense = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Expense not found"));

        copyRequest(request, expense);

        return repository.save(expense);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Expense not found");
        }

        repository.deleteById(id);
    }

    private void validateCategory(String category) {
        if (!CATEGORIES.contains(category)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid category");
        }
    }

    private void copyRequest(
            ExpenseRequest request, Expense expense) {

        expense.setTitle(request.title().trim());
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setDate(request.date());
        expense.setNotes(request.notes());
    }
}
