
package com.expensetracker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Budget {

    private int budgetId;
    private Category category;
    private BigDecimal amountLimit;
    private BigDecimal spentAmount;
    private int month;
    private int year;

    public Budget(int budgetId, Category category,
                  BigDecimal amountLimit, int month, int year) {

        if (budgetId <= 0) {
            throw new IllegalArgumentException(
                    "Budget ID must be greater than zero."
            );
        }

        this.category = Objects.requireNonNull(
                category, "Category cannot be null."
        );

        validatePositiveAmount(amountLimit, "Amount limit");
        validateMonth(month);
        validateYear(year);

        this.budgetId = budgetId;
        this.amountLimit = amountLimit;
        this.spentAmount = BigDecimal.ZERO;
        this.month = month;
        this.year = year;
    }

    private void validatePositiveAmount(
            BigDecimal amount, String fieldName) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than zero."
            );
        }
    }

    private void validateNonNegativeAmount(
            BigDecimal amount, String fieldName) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be null or negative."
            );
        }
    }

    private void validateMonth(int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException(
                    "Month must be between 1 and 12."
            );
        }
    }

    private void validateYear(int year) {
        if (year < 1) {
            throw new IllegalArgumentException(
                    "Year must be greater than zero."
            );
        }
    }

    // Getters
    public int getBudgetId() {
        return budgetId;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getAmountLimit() {
        return amountLimit;
    }

    public BigDecimal getSpentAmount() {
        return spentAmount;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    // Setters
    public void setAmountLimit(BigDecimal amountLimit) {
        validatePositiveAmount(amountLimit, "Amount limit");
        this.amountLimit = amountLimit;
    }

    public void setSpentAmount(BigDecimal spentAmount) {
        validateNonNegativeAmount(spentAmount, "Spent amount");
        this.spentAmount = spentAmount;
    }

    // Calculate remaining budget
    public BigDecimal getRemainingBudget() {
        return amountLimit.subtract(spentAmount);
    }

    // Check whether spending exceeds the budget
    public boolean isExceeded() {
        return spentAmount.compareTo(amountLimit) > 0;
    }

    @Override
    public String toString() {
        return String.format(
                "Budget ID: %d | Category: %s | Month: %d/%d"
                        + " | Limit: $%s | Spent: $%s | Remaining: $%s",
                budgetId,
                category.getName(),
                month,
                year,
                amountLimit.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                spentAmount.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                getRemainingBudget().setScale(2, RoundingMode.HALF_UP).toPlainString()
        );
    }
}
