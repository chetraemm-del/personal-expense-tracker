
package com.expensetracker.model;

public class Budget {

    private int budgetId;
    private Category category;
    private double amountLimit;
    private double spentAmount;
    private int month;
    private int year;

    public Budget(int budgetId, Category category,
                  double amountLimit, int month, int year) {

        this.budgetId = budgetId;
        this.category = category;
        this.amountLimit = amountLimit;
        this.month = month;
        this.year = year;
        this.spentAmount = 0.0;
    }

    // Getters
    public int getBudgetId() {
        return budgetId;
    }

    public Category getCategory() {
        return category;
    }

    public double getAmountLimit() {
        return amountLimit;
    }

    public double getSpentAmount() {
        return spentAmount;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    // Setters
    public void setAmountLimit(double amountLimit) {
        this.amountLimit = amountLimit;
    }

    public void setSpentAmount(double spentAmount) {
        this.spentAmount = spentAmount;
    }

    // គណនាថវិកាដែលនៅសល់
    public double getRemainingBudget() {
        return amountLimit - spentAmount;
    }

    // ពិនិត្យថាចំណាយលើស Budget ឬអត់
    public boolean isExceeded() {
        return spentAmount > amountLimit;
    }


    @Override
    public String toString() {
        return String.format(
                "Budget ID: %d | Category: %s | Limit: $%.2f | Spent: $%.2f | Remaining: $%.2f",
                budgetId,
                category.getName(),
                amountLimit,
                spentAmount,
                getRemainingBudget()
        );
    }
}
