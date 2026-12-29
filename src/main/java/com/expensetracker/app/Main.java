package com.expensetracker.app;

import com.expensetracker.model.*;
import com.expensetracker.repository.*;
import com.expensetracker.service.BudgetService;
import com.expensetracker.service.TransactionService;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Repositories
        CategoryRepository categoryRepository =
                new CsvCategoryRepository();

        TransactionRepository transactionRepository =
                new CsvTransactionRepository(categoryRepository);

        BudgetRepository budgetRepository =
                new CsvBudgetRepository(categoryRepository);

        // Services
        TransactionService transactionService =
                new TransactionService(
                        transactionRepository,
                        categoryRepository
                );

        BudgetService budgetService =
                new BudgetService(
                        transactionRepository,
                        categoryRepository,
                        budgetRepository
                );

        // Display transactions (temporary testing)
        List<Transaction> transactions =
                transactionService.getAllTransactions();

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }

        // Budget service is now initialized and ready for Budget Menu
    }
}