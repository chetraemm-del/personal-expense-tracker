package com.expensetracker.app;

import com.expensetracker.model.*;
import com.expensetracker.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RepositoryTest {

    public static void main(String[] args) {
        CategoryRepository categoryRepository = new CsvCategoryRepository();

        TransactionRepository repository =
                new CsvTransactionRepository(categoryRepository);

        // Test 1: Find All
        List<Transaction> transactions = repository.findAll();

        System.out.println("=== ALL TRANSACTIONS ===");
        transactions.forEach(System.out::println);

        // Test 2: Add
        Category category = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        Transaction expense = new Expense(
                100,
                new BigDecimal("15.50"),
                "Repository Test",
                LocalDate.now(),
                category
        );

        repository.add(expense);

        // Test 3: Find By ID
        Optional<Transaction> result =
                repository.findById(100);

        System.out.println("\n=== FIND BY ID ===");
        result.ifPresent(System.out::println);

        // Test 4: Update
        expense.setAmount(new BigDecimal("25.00"));
        expense.setDescription("Updated Repository Test");

        repository.update(expense);

        System.out.println("\n=== AFTER UPDATE ===");
        repository.findById(100)
                .ifPresent(System.out::println);

        // Test 5: Delete
        repository.deleteById(100);

        System.out.println("\n=== AFTER DELETE ===");
        System.out.println(repository.findById(100).isPresent());
    }
}