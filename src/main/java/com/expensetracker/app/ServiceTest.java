package com.expensetracker.app;

import com.expensetracker.model.*;
import com.expensetracker.repository.*;
import com.expensetracker.service.TransactionService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ServiceTest {

    public static void main(String[] args) {
        CategoryRepository categoryRepository = new CsvCategoryRepository();
        TransactionRepository repository =
                new CsvTransactionRepository(categoryRepository);

        TransactionService service =
                new TransactionService(repository, categoryRepository);

        Category food = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        System.out.println("========== SERVICE TEST ==========");

        // Test 1: Add Valid Transaction
        System.out.println("\n--- Test 1: Add Valid Transaction ---");

        Transaction expense = new Expense(
                101,
                30.00,
                "Test Lunch",
                LocalDate.now(),
                food
        );

        try {
            service.addTransaction(expense);
            System.out.println("Transaction added successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test 2: Add Duplicate ID
        System.out.println("\n--- Test 2: Add Duplicate ID ---");

        try {
            service.addTransaction(expense);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 3: Add Negative Amount
        System.out.println("\n--- Test 3: Add Negative Amount ---");

        Transaction invalidExpense = new Expense(
                102,
                -50,
                "Invalid Expense",
                LocalDate.now(),
                food
        );

        try {
            service.addTransaction(invalidExpense);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 4: Add Empty Description
        System.out.println("\n--- Test 4: Add Empty Description ---");

        Transaction emptyDescription = new Expense(
                103,
                20,
                "   ",
                LocalDate.now(),
                food
        );

        try {
            service.addTransaction(emptyDescription);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 5: Update Existing Transaction
        System.out.println("\n--- Test 5: Update Existing Transaction ---");

        expense.setAmount(45.00);
        expense.setDescription("Updated Lunch");

        try {
            service.updateTransaction(expense);
            System.out.println("Transaction updated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test 6: Update Non-existing Transaction
        System.out.println("\n--- Test 6: Update Non-existing Transaction ---");

        Transaction notFound = new Expense(
                999,
                50,
                "Not Found",
                LocalDate.now(),
                food
        );

        try {
            service.updateTransaction(notFound);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 7: Get All Transactions
        System.out.println("\n--- Test 7: Get All Transactions ---");

        List<Transaction> transactions = service.getAllTransactions();

        transactions.forEach(System.out::println);

        // Test 8: Get Transaction By ID
        System.out.println("\n--- Test 8: Get Transaction By ID ---");

        Optional<Transaction> result = service.getTransactionById(101);

        result.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Transaction not found.")
        );

        // Test 9: Delete Existing Transaction
        System.out.println("\n--- Test 9: Delete Existing Transaction ---");

        try {
            service.deleteTransaction(101);
            System.out.println("Transaction deleted successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test 10: Delete Non-existing Transaction
        System.out.println("\n--- Test 10: Delete Non-existing Transaction ---");

        try {
            service.deleteTransaction(999);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        System.out.println("\n========== TEST FINISHED ==========");
    }
}