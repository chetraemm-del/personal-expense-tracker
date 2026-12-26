package com.expensetracker.app;

import com.expensetracker.model.*;
import com.expensetracker.repository.*;
import com.expensetracker.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CategoryExistenceValidationTest {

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

        // Test 1: Valid Category ID (Food)
        System.out.println("Test 1: Valid Category");

        Category food = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        Transaction validExpense = new Expense(
                401,
                new BigDecimal("50.00"),
                "Lunch",
                LocalDate.of(2026, 12, 22),
                food
        );

        try {
            service.addTransaction(validExpense);
            System.out.println("Passed: Valid category accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: " + e.getMessage());
        }

        // Test 2: Fake Category ID
        System.out.println("\nTest 2: Fake Category ID");

        Category fakeCategory = new Category(
                999, "Fake Category", TransactionType.EXPENSE
        );

        Transaction fakeExpense = new Expense(
                402,
                new BigDecimal("50.00"),
                "Fake Expense",
                LocalDate.of(2026, 12, 22),
                fakeCategory
        );

        try {
            service.addTransaction(fakeExpense);
            System.out.println("Failed: Fake category was accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Passed: " + e.getMessage());
        }

        // Test 3: Income + Food (Invalid)
        System.out.println("\nTest 3: Category Type Mismatch");

        Category foodCategory = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        Transaction wrongIncome = new Income(
                403,
                new BigDecimal("50.00"),
                "Wrong Category Type",
                LocalDate.of(2026, 12, 22),
                foodCategory
        );

        try {
            service.addTransaction(wrongIncome);
            System.out.println("Failed: Wrong category type accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Passed: " + e.getMessage());
        }
    }
}