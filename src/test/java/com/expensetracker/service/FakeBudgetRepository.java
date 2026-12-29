
package com.expensetracker.service;

import com.expensetracker.model.Budget;
import com.expensetracker.repository.BudgetRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class FakeBudgetRepository implements BudgetRepository {

    private final List<Budget> budgets = new ArrayList<>();

    public FakeBudgetRepository(Budget... initialBudgets) {
        for (Budget budget : initialBudgets) {
            add(budget);
        }
    }

    @Override
    public void add(Budget budget) {

        Objects.requireNonNull(
                budget,
                "Budget cannot be null."
        );

        if (findById(budget.getBudgetId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Budget ID already exists: " + budget.getBudgetId()
            );
        }

        budgets.add(budget);
    }

    @Override
    public void update(Budget budget) {

        Objects.requireNonNull(
                budget,
                "Budget cannot be null."
        );

        for (int i = 0; i < budgets.size(); i++) {

            if (budgets.get(i).getBudgetId() == budget.getBudgetId()) {
                budgets.set(i, budget);
                return;
            }
        }

        throw new IllegalArgumentException(
                "Budget not found with ID: " + budget.getBudgetId()
        );
    }

    @Override
    public void deleteById(int id) {

        budgets.removeIf(budget ->
                budget.getBudgetId() == id
        );
    }

    @Override
    public Optional<Budget> findById(int id) {

        return budgets.stream()
                .filter(budget ->
                        budget.getBudgetId() == id
                )
                .findFirst();
    }

    @Override
    public List<Budget> findAll() {
        return new ArrayList<>(budgets);
    }
}
