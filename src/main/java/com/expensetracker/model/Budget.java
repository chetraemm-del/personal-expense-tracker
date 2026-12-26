
package com.expensetracker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Budget {

    private int budgetId;
    private Category category;
    private BigDecimal amountLimit;
    private BigDecimal spentAmount;
    private int month;
    private int year;

    public Budget(int budgetId, Category category,
                  BigDecimal amountLimit, int month, int year) {
        validateAmount(amountLimit, "Amount limit");
        this.budgetId = budgetId;
        this.category = category;
        this.amountLimit = amountLimit;
        this.month = month;
        this.year = year;
        this.spentAmount = BigDecimal.ZERO;
    }
    private void validateAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be null or negative."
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
        validateAmount(amountLimit, "Amount limit");
        this.amountLimit = amountLimit;
    }

    public void setSpentAmount(BigDecimal spentAmount) {
        validateAmount(spentAmount, "Spent amount");
        this.spentAmount = spentAmount;
    }

    // គណនាថវិកាដែលនៅសល់
    public BigDecimal getRemainingBudget() {
        return amountLimit.subtract(spentAmount);
    }

    // ពិនិត្យថាចំណាយលើស Budget ឬអត់
    public boolean isExceeded() {
        return spentAmount.compareTo(amountLimit) > 0;
    }


    @Override
    public String toString() {
        return String.format(
                "Budget ID: %d | Category: %s | Limit: $%s | Spent: $%s | Remaining: $%s",
                budgetId,
                category.getName(),
                amountLimit.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                spentAmount.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                getRemainingBudget().setScale(2, RoundingMode.HALF_UP).toPlainString()
        );
    }
}
