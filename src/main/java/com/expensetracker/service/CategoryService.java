
package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.repository.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    // Backward-compatible constructor
    public CategoryService(CategoryRepository categoryRepository) {
        this(categoryRepository, null, null);
    }

    // Constructor for application use
    public CategoryService(
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository,
            BudgetRepository budgetRepository
    ) {
        this.categoryRepository = Objects.requireNonNull(
                categoryRepository,
                "CategoryRepository cannot be null."
        );

        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    private void validateCategory(Category category) {

        if (category == null) {
            throw new IllegalArgumentException(
                    "Category cannot be null."
            );
        }

        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty."
            );
        }

        if (category.getType() == null) {
            throw new IllegalArgumentException(
                    "Category type cannot be null."
            );
        }

        category.setName(category.getName().trim());
    }

    private void validateCategoryId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than 0."
            );
        }
    }

    public void addCategory(Category category) {

        validateCategory(category);
        validateCategoryId(category.getCategoryId());

        if (categoryRepository.findById(category.getCategoryId()).isPresent()) {
            throw new IllegalArgumentException("Duplicate category ID");
        }

        for (Category existingCategory : categoryRepository.findAll()) {

            if (existingCategory.getName().equalsIgnoreCase(category.getName())
                    && existingCategory.getType() == category.getType()) {

                throw new IllegalArgumentException(
                        "Category name already exists."
                );
            }
        }

        categoryRepository.add(category);
    }

    public void updateCategory(Category category) {

        validateCategory(category);
        validateCategoryId(category.getCategoryId());

        if (categoryRepository.findById(category.getCategoryId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "Category not found."
            );
        }

        for (Category existingCategory : categoryRepository.findAll()) {

            if (existingCategory.getCategoryId() != category.getCategoryId()
                    && existingCategory.getName().equalsIgnoreCase(category.getName())
                    && existingCategory.getType() == category.getType()) {

                throw new IllegalArgumentException(
                        "Category name already exists."
                );
            }
        }

        categoryRepository.update(category);
    }

    public void deleteCategory(int id) {

        validateCategoryId(id);

        if (categoryRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "Category not found."
            );
        }

        // Prevent deletion if the category is used by transactions
        if (transactionRepository != null) {

            boolean hasTransactions = transactionRepository.findAll()
                    .stream()
                    .anyMatch(transaction ->
                            transaction.getCategory() != null
                                    && transaction.getCategory().getCategoryId() == id
                    );

            if (hasTransactions) {
                throw new IllegalStateException(
                        "Cannot delete category because it is used by transactions."
                );
            }
        }

        // Prevent deletion if the category is used by budgets
        if (budgetRepository != null) {

            boolean hasBudgets = budgetRepository.findAll()
                    .stream()
                    .anyMatch(budget ->
                            budget.getCategory() != null
                                    && budget.getCategory().getCategoryId() == id
                    );

            if (hasBudgets) {
                throw new IllegalStateException(
                        "Cannot delete category because it is used by budgets."
                );
            }
        }

        categoryRepository.deleteById(id);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<Category> getCategoryById(int id) {
        validateCategoryId(id);
        return categoryRepository.findById(id);
    }
}
