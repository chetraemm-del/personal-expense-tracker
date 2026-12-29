
package com.expensetracker.service;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;

import java.util.Objects;

public class BudgetService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;

    public BudgetService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository,
            BudgetRepository budgetRepository
    ) {
        this.transactionRepository = Objects.requireNonNull(
                transactionRepository,
                "TransactionRepository cannot be null."
        );

        this.categoryRepository = Objects.requireNonNull(
                categoryRepository,
                "CategoryRepository cannot be null."
        );

        this.budgetRepository = Objects.requireNonNull(
                budgetRepository,
                "BudgetRepository cannot be null."
        );
    }

    public void createBudget(Budget budget) {

        // 1. Check budget is not null
        Objects.requireNonNull(
                budget,
                "Budget cannot be null."
        );

        // 2. Check budget ID already exists
        if (budgetRepository.findById(budget.getBudgetId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Budget ID already exists: " + budget.getBudgetId()
            );
        }

        // 3. Check category exists
        int categoryId = budget.getCategory().getCategoryId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found with ID: " + categoryId
                ));

        // 4. Only EXPENSE category can have a budget
        if (category.getType() != TransactionType.EXPENSE) {
            throw new IllegalArgumentException(
                    "Budget can only be created for EXPENSE categories."
            );
        }

        // 5. Check duplicate category, month and year
        boolean duplicateBudget = budgetRepository.findAll()
                .stream()
                .anyMatch(existingBudget ->
                        existingBudget.getCategory().getCategoryId() == categoryId
                                && existingBudget.getMonth() == budget.getMonth()
                                && existingBudget.getYear() == budget.getYear()
                );

        if (duplicateBudget) {
            throw new IllegalArgumentException(
                    "Budget already exists for this category and period."
            );
        }

        // 6. Save budget
        budgetRepository.add(budget);
    }

}
