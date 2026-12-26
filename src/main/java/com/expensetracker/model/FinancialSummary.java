package com.expensetracker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FinancialSummary {

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;

    private long totalTransactions;
    private long totalIncomeTransactions;
    private long totalExpenseTransactions;

    public FinancialSummary(
            BigDecimal totalIncome,
            BigDecimal totalExpense,
            long totalTransactions,
            long totalIncomeTransactions,
            long totalExpenseTransactions
    ) {
        if (totalIncome == null || totalExpense == null) {
            throw new IllegalArgumentException(
                    "Income and expense cannot be null."
            );
        }

        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = totalIncome.subtract(totalExpense);

        this.totalTransactions = totalTransactions;
        this.totalIncomeTransactions = totalIncomeTransactions;
        this.totalExpenseTransactions = totalExpenseTransactions;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public long getTotalIncomeTransactions() {
        return totalIncomeTransactions;
    }

    public long getTotalExpenseTransactions() {
        return totalExpenseTransactions;
    }

    @Override
    public String toString() {
        return "Financial Summary\n" +
                "Total Income: $" + formatMoney(totalIncome) + "\n" +
                "Total Expense: $" + formatMoney(totalExpense) + "\n" +
                "Balance: $" + formatMoney(balance) + "\n" +
                "Total Transactions: " + totalTransactions + "\n" +
                "Income Transactions: " + totalIncomeTransactions + "\n" +
                "Expense Transactions: " + totalExpenseTransactions;
    }

    private String formatMoney(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}