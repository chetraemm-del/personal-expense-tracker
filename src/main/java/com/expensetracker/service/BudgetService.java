
package com.expensetracker.service;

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
}
