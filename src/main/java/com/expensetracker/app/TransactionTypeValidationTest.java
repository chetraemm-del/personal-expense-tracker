package com.expensetracker.app;

import com.expensetracker.model.*;
import com.expensetracker.repository.CsvTransactionRepository;
import com.expensetracker.repository.CsvCategoryRepository;
import com.expensetracker.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionTypeValidationTest {

    public static void main(String[] args) {

        var categoryRepository = new CsvCategoryRepository();

        var transactionRepository =
                new CsvTransactionRepository(categoryRepository);

        TransactionService service =
                new TransactionService(transactionRepository, categoryRepository);

        // Test 1: Expense + Food (Valid)
        System.out.println("Test 1: Expense + Food");

        Category food = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        Transaction expense = new Expense(
                201,
                new BigDecimal("50.00"),
                "Lunch",
                LocalDate.of(2026, 12, 21),
                food
        );

        service.addTransaction(expense);
        System.out.println("Passed: Valid Expense");


        // Test 2: Expense + Salary (Invalid)
        System.out.println("\nTest 2: Expense + Salary");

        Category salary = new Category(
                1, "Salary", TransactionType.INCOME
        );

        Transaction invalidExpense = new Expense(
                202,
                new BigDecimal("50.00"),
                "Wrong Category",
                LocalDate.of(2026, 12, 21),
                salary
        );

        try {
            service.addTransaction(invalidExpense);
            System.out.println("Failed: Invalid transaction accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Passed: " + e.getMessage());
        }


        // Test 3: Income + Freelance (Valid)
        System.out.println("\nTest 3: Income + Freelance");

        Category freelance = new Category(
                4, "Freelance", TransactionType.INCOME
        );

        Transaction income = new Income(
                203,
                new BigDecimal("150.00"),
                "Web Design",
                LocalDate.of(2026, 12, 21),
                freelance
        );

        service.addTransaction(income);
        System.out.println("Passed: Valid Income");


        // Test 4: Expense + Null Category (Invalid)
        System.out.println("\nTest 4: Expense + Null Category");

        Transaction nullCategoryExpense = new Expense(
                204,
                new BigDecimal("50.00"),
                "Unknown Category",
                LocalDate.of(2026, 12, 21),
                null
        );

        try {
            service.addTransaction(nullCategoryExpense);
            System.out.println("Failed: Null category accepted!");
        } catch (IllegalArgumentException e) {
            System.out.println("Passed: " + e.getMessage());
        }
    }
}