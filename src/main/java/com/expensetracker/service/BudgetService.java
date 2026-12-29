
package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class BudgetService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;

    // ==========================================
    // Constructor
    // ==========================================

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

    // ==========================================
    // 1. Validation
    // ==========================================

    private void validateBudget(Budget budget) {

        if (budget == null) {
            throw new IllegalArgumentException(
                    "Budget cannot be null."
            );
        }

        int categoryId = budget.getCategory().getCategoryId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found with ID: " + categoryId
                ));

        if (category.getType() != TransactionType.EXPENSE) {
            throw new IllegalArgumentException(
                    "Budget can only be created for EXPENSE categories."
            );
        }
    }

    private void validateBudgetId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Budget ID must be greater than zero."
            );
        }
    }

    private boolean isDuplicateBudget(Budget budget) {

        return budgetRepository.findAll()
                .stream()
                .anyMatch(existingBudget ->
                        existingBudget.getBudgetId() != budget.getBudgetId()
                                && existingBudget.getCategory().getCategoryId()
                                == budget.getCategory().getCategoryId()
                                && existingBudget.getMonth() == budget.getMonth()
                                && existingBudget.getYear() == budget.getYear()
                );
    }

    // ==========================================
    // 2. Create Budget
    // ==========================================

    public void createBudget(Budget budget) {

        validateBudget(budget);
        validateBudgetId(budget.getBudgetId());

        if (budgetRepository.findById(budget.getBudgetId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Budget ID already exists: " + budget.getBudgetId()
            );
        }

        if (isDuplicateBudget(budget)) {
            throw new IllegalArgumentException(
                    "Budget already exists for this category and period."
            );
        }

        budget.setSpentAmount(calculateSpentAmount(budget));

        budgetRepository.add(budget);
    }

    // ==========================================
    // 3. Update Budget
    // ==========================================

    public void updateBudget(Budget budget) {

        validateBudget(budget);
        validateBudgetId(budget.getBudgetId());

        if (budgetRepository.findById(budget.getBudgetId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "Budget not found with ID: " + budget.getBudgetId()
            );
        }

        if (isDuplicateBudget(budget)) {
            throw new IllegalArgumentException(
                    "Budget already exists for this category and period."
            );
        }

        budget.setSpentAmount(calculateSpentAmount(budget));

        budgetRepository.update(budget);
    }

    // ==========================================
    // 4. Delete Budget
    // ==========================================

    public void deleteBudget(int id) {

        validateBudgetId(id);

        if (budgetRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "Budget not found with ID: " + id
            );
        }

        budgetRepository.deleteById(id);
    }

    // ==========================================
    // 5. Get Budget
    // ==========================================

    public List<Budget> getAllBudgets() {

        List<Budget> budgets = budgetRepository.findAll();

        budgets.forEach(this::refreshSpentAmount);

        return budgets;
    }

    public Optional<Budget> getBudgetById(int id) {

        validateBudgetId(id);

        return budgetRepository.findById(id)
                .map(budget -> {
                    refreshSpentAmount(budget);
                    return budget;
                });
    }

    // ==========================================
    // 6. Find Budgets By Month
    // ==========================================

    public List<Budget> getBudgetsByMonth(int month, int year) {

        validateMonthAndYear(month, year);

        return getAllBudgets()
                .stream()
                .filter(budget ->
                        budget.getMonth() == month
                                && budget.getYear() == year
                )
                .toList();
    }

    public List<Budget> getBudgetsByCategory(int categoryId) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than zero."
            );
        }

        return getAllBudgets()
                .stream()
                .filter(budget ->
                        budget.getCategory().getCategoryId() == categoryId
                )
                .toList();
    }

    // ==========================================
    // 7. Calculate Spent Amount
    // ==========================================

    public BigDecimal calculateSpentAmount(Budget budget) {

        Objects.requireNonNull(
                budget,
                "Budget cannot be null."
        );

        return transactionRepository.findAll()
                .stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE
                )
                .filter(transaction ->
                        transaction.getStatus() == TransactionStatus.COMPLETED
                )
                .filter(transaction ->
                        transaction.getCategory().getCategoryId()
                                == budget.getCategory().getCategoryId()
                )
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == budget.getMonth()
                                && transaction.getDate().getYear() == budget.getYear()
                )
                .map(Transaction::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    // ==========================================
    // 8. Refresh Budget Spending
    // ==========================================

    private void refreshSpentAmount(Budget budget) {

        BigDecimal spentAmount = calculateSpentAmount(budget);

        if (budget.getSpentAmount().compareTo(spentAmount) != 0) {

            budget.setSpentAmount(spentAmount);

            budgetRepository.update(budget);
        }
    }

    // ==========================================
    // 9. Remaining Budget
    // ==========================================

    public BigDecimal getRemainingBudget(int budgetId) {

        Budget budget = getBudgetById(budgetId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Budget not found with ID: " + budgetId
                ));

        return budget.getRemainingBudget();
    }

    // ==========================================
    // 10. Over Budget Checking
    // ==========================================

    public boolean isOverBudget(int budgetId) {

        Budget budget = getBudgetById(budgetId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Budget not found with ID: " + budgetId
                ));

        return budget.isExceeded();
    }

    // ==========================================
    // 11. Get Over Budget List
    // ==========================================

    public List<Budget> getOverBudgets(int month, int year) {

        return getBudgetsByMonth(month, year)
                .stream()
                .filter(Budget::isExceeded)
                .toList();
    }

    // ==========================================
    // 12. Validation Helpers
    // ==========================================

    private void validateMonthAndYear(int month, int year) {

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException(
                    "Month must be between 1 and 12."
            );
        }

        if (year <= 0) {
            throw new IllegalArgumentException(
                    "Year must be greater than zero."
            );
        }
    }
}
