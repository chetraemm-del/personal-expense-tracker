package com.expensetracker.model;

public class FinancialSummary {

    private double totalIncome;
    private double totalExpense;
    private double balance;

    private long totalTransactions;
    private long totalIncomeTransactions;
    private long totalExpenseTransactions;

    public FinancialSummary(
            double totalIncome,
            double totalExpense,
            long totalTransactions,
            long totalIncomeTransactions,
            long totalExpenseTransactions
    ) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = totalIncome - totalExpense;

        this.totalTransactions = totalTransactions;
        this.totalIncomeTransactions = totalIncomeTransactions;
        this.totalExpenseTransactions = totalExpenseTransactions;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public double getTotalExpense() {
        return totalExpense;
    }

    public double getBalance() {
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
                "Total Income: $" + totalIncome + "\n" +
                "Total Expense: $" + totalExpense + "\n" +
                "Balance: $" + balance + "\n" +
                "Total Transactions: " + totalTransactions + "\n" +
                "Income Transactions: " + totalIncomeTransactions + "\n" +
                "Expense Transactions: " + totalExpenseTransactions;
    }
}