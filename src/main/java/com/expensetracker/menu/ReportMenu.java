
package com.expensetracker.menu;

import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionStatus;
import com.expensetracker.service.TransactionService;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class ReportMenu {

    private final TransactionService transactionService;
    private final Scanner scanner;

    public ReportMenu(
            TransactionService transactionService,
            Scanner scanner
    ) {
        this.transactionService = transactionService;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n========== FINANCIAL REPORTS ==========");
            System.out.println("1. Overall Financial Summary");
            System.out.println("2. Monthly Financial Summary");
            System.out.println("3. Expense by Category");
            System.out.println("4. Income by Category");
            System.out.println("5. Highest / Lowest Transactions");
            System.out.println("6. Transaction Status Report");
            System.out.println("0. Back");
            System.out.println("=======================================");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> showOverallSummary();
                    case "2" -> showMonthlySummary();
                    case "3" -> showExpenseByCategory();
                    case "4" -> showIncomeByCategory();
                    case "5" -> showExtremeTransactions();
                    case "6" -> showTransactionStatus();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showOverallSummary() {
        System.out.println("\n========== OVERALL FINANCIAL SUMMARY ==========");

        BigDecimal income = transactionService.getTotalIncome();
        BigDecimal expense = transactionService.getTotalExpense();
        BigDecimal balance = transactionService.getBalance();

        printFinancialSummary(income, expense, balance);
    }

    private void showMonthlySummary() {
        System.out.println("\n========== MONTHLY FINANCIAL SUMMARY ==========");

        System.out.print("Month (1-12): ");
        int month = readInt();

        System.out.print("Year: ");
        int year = readInt();

        BigDecimal income =
                transactionService.getMonthlyIncome(month, year);

        BigDecimal expense =
                transactionService.getMonthlyExpense(month, year);

        BigDecimal balance =
                transactionService.getMonthlyBalance(month, year);

        System.out.println("Period: " + month + "/" + year);

        printFinancialSummary(income, expense, balance);
    }

    private void showExpenseByCategory() {
        System.out.println("\n========== EXPENSE BY CATEGORY ==========");

        Map<String, BigDecimal> expenses =
                transactionService.getExpenseByCategory();

        displayAmountMap(expenses);
    }

    private void showIncomeByCategory() {
        System.out.println("\n========== INCOME BY CATEGORY ==========");

        Map<String, BigDecimal> incomes =
                transactionService.getIncomeByCategory();

        displayAmountMap(incomes);
    }

    private void showExtremeTransactions() {
        System.out.println("\n========== HIGHEST / LOWEST TRANSACTIONS ==========");

        System.out.println("\n--- Highest Expense ---");
        displayTransaction(transactionService.getHighestExpense());

        System.out.println("\n--- Lowest Expense ---");
        displayTransaction(transactionService.getLowestExpense());

        System.out.println("\n--- Highest Income ---");
        displayTransaction(transactionService.getHighestIncome());

        System.out.println("\n--- Lowest Income ---");
        displayTransaction(transactionService.getLowestIncome());
    }

    private void showTransactionStatus() {
        System.out.println("\n========== TRANSACTION STATUS REPORT ==========");

        Map<TransactionStatus, Long> counts =
                transactionService.getTransactionCountByStatus();

        Map<TransactionStatus, BigDecimal> amounts =
                transactionService.getTransactionAmountByStatus();

        for (TransactionStatus status : TransactionStatus.values()) {
            System.out.println("\nStatus: " + status);
            System.out.println(
                    "Transaction Count: " + counts.getOrDefault(status, 0L)
            );
            System.out.println(
                    "Total Amount: " +
                            amounts.getOrDefault(status, BigDecimal.ZERO)
            );
        }
    }

    private void printFinancialSummary(
            BigDecimal income,
            BigDecimal expense,
            BigDecimal balance
    ) {
        System.out.println("-----------------------------------------");
        System.out.println("Total Income  : " + income);
        System.out.println("Total Expense : " + expense);
        System.out.println("Balance       : " + balance);
        System.out.println("-----------------------------------------");

        if (balance.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Financial Status: Positive Balance");
        } else if (balance.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Financial Status: Negative Balance");
        } else {
            System.out.println("Financial Status: Balanced");
        }
    }

    private void displayAmountMap(Map<String, BigDecimal> data) {
        if (data.isEmpty()) {
            System.out.println("No data available.");
            return;
        }

        data.forEach((category, amount) ->
                System.out.println(category + " : " + amount)
        );
    }

    private void displayTransaction(Optional<Transaction> transaction) {
        transaction.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("No transaction found.")
        );
    }

    private int readInt() {
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
