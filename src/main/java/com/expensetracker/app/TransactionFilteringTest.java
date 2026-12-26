package com.expensetracker.app;

import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.CsvCategoryRepository;
import com.expensetracker.repository.CsvTransactionRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class TransactionFilteringTest {

    public static void main(String[] args) {

        CategoryRepository categoryRepository =
                new CsvCategoryRepository();

        TransactionRepository transactionRepository =
                new CsvTransactionRepository(categoryRepository);

        TransactionService service =
                new TransactionService(
                        transactionRepository,
                        categoryRepository
                );

        // Test 1: Filter INCOME
        System.out.println("===== INCOME TRANSACTIONS =====");

        List<Transaction> incomes =
                service.filterByType(TransactionType.INCOME);

        if (incomes.isEmpty()) {
            System.out.println("No income transactions found.");
        } else {
            incomes.forEach(System.out::println);
        }

        System.out.println("Total Income Transactions: " + incomes.size());

        // Test 2: Filter EXPENSE
        System.out.println("\n===== EXPENSE TRANSACTIONS =====");

        List<Transaction> expenses =
                service.filterByType(TransactionType.EXPENSE);

        if (expenses.isEmpty()) {
            System.out.println("No expense transactions found.");
        } else {
            expenses.forEach(System.out::println);
        }

        System.out.println("Total Expense Transactions: " + expenses.size());

        // Test 3: Filter by Category
        System.out.println("\n===== FOOD TRANSACTIONS =====");

        List<Transaction> foodTransactions =
                service.filterByCategory(2);

        foodTransactions.forEach(System.out::println);

        System.out.println(
                "Total Food Transactions: " + foodTransactions.size()
        );

        // Test 4: Filter by Date Range
        System.out.println("\n===== TRANSACTIONS BY DATE RANGE =====");

        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = LocalDate.of(2026, 12, 10);

        List<Transaction> dateTransactions =
                service.filterByDateRange(startDate, endDate);

        dateTransactions.forEach(System.out::println);

        System.out.println(
                "Total Transactions: " + dateTransactions.size()
        );

        // Test 5: Sort by Amount (Ascending)
        System.out.println("\n===== SORT BY AMOUNT (ASCENDING) =====");

        List<Transaction> sortedByAmount =
                service.sortByAmountAscending();

        sortedByAmount.forEach(System.out::println);

        // Test 6: Sort by Amount (Descending)
        System.out.println("\n===== SORT BY AMOUNT (DESCENDING) =====");

        List<Transaction> sortedDescending =
                service.sortByAmountDescending();

        sortedDescending.forEach(System.out::println);

        // Test 7: Sort by Date (Ascending)
        System.out.println("\n===== SORT BY DATE (ASCENDING) =====");

        List<Transaction> sortedByDateAsc =
                service.sortByDateAscending();

        sortedByDateAsc.forEach(System.out::println);

        // Test 8: Sort by Date (Descending)
        System.out.println("\n===== SORT BY DATE (DESCENDING) =====");

        List<Transaction> sortedByDateDesc =
                service.sortByDateDescending();

        sortedByDateDesc.forEach(System.out::println);

        // Test 9: Sort by Description (Ascending)
        System.out.println("\n===== SORT BY DESCRIPTION (A-Z) =====");

        List<Transaction> sortedDescAsc =
                service.sortByDescriptionAscending();

        sortedDescAsc.forEach(System.out::println);

        // Test 10: Sort by Description (Descending)
        System.out.println("\n===== SORT BY DESCRIPTION (Z-A) =====");

        List<Transaction> sortedDescDesc =
                service.sortByDescriptionDescending();

        sortedDescDesc.forEach(System.out::println);

        // Test 11: Total Income
        System.out.println("\n===== TOTAL INCOME =====");

        System.out.println(
                "Total Income: $" + service.getTotalIncome()
        );

        // Test 12: Total Expense
        System.out.println("\n===== TOTAL EXPENSE =====");

        System.out.println(
                "Total Expense: $" + service.getTotalExpense()
        );

        // Test 13: Monthly Income
        System.out.println("\n===== MONTHLY INCOME =====");

        System.out.println(
                "Monthly Income: $" + service.getMonthlyIncome(12, 2026)
        );

        // Test 14: Monthly Expense
        System.out.println("\n===== MONTHLY EXPENSE =====");

        System.out.println(
                "Monthly Expense: $" + service.getMonthlyExpense(12, 2026)
        );

        // Test 15: Income by Category
        System.out.println("\n===== INCOME BY CATEGORY =====");

        Map<String, BigDecimal> incomeByCategory =
                service.getIncomeByCategory();

        incomeByCategory.forEach((category, total) ->
                System.out.println(category + ": $" + total)
        );

        // Test 16: Expense by Category
        System.out.println("\n===== EXPENSE BY CATEGORY =====");

        Map<String, BigDecimal> expenseByCategory =
                service.getExpenseByCategory();

        expenseByCategory.forEach((category, total) ->
                System.out.println(category + ": $" + total)
        );

        // Test 17: Top Spending Category
        System.out.println("\n===== TOP SPENDING CATEGORY =====");

        service.getTopSpendingCategory().ifPresentOrElse(
                entry -> System.out.println(
                        entry.getKey() + ": $" + entry.getValue()
                ),
                () -> System.out.println("No expense found.")
        );

        // Test 18: Lowest Spending Category
        System.out.println("\n===== LOWEST SPENDING CATEGORY =====");

        service.getLowestSpendingCategory().ifPresentOrElse(
                entry -> System.out.println(
                        entry.getKey() + ": $" + entry.getValue()
                ),
                () -> System.out.println("No expense found.")
        );

        // Test 19: Top Income Category
        System.out.println("\n===== TOP INCOME CATEGORY =====");

        service.getTopIncomeCategory().ifPresentOrElse(
                entry -> System.out.println(
                        entry.getKey() + ": $" + entry.getValue()
                ),
                () -> System.out.println("No income found.")
        );

        // Test 20: Lowest Income Category
        System.out.println("\n===== LOWEST INCOME CATEGORY =====");

        service.getLowestIncomeCategory().ifPresentOrElse(
                entry -> System.out.println(
                        entry.getKey() + ": $" + entry.getValue()
                ),
                () -> System.out.println("No income found.")
        );

        System.out.println("\n========== TEST FINISHED ==========");
    }
}