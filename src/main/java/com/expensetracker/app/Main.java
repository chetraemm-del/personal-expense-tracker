
package com.expensetracker.app;

import com.expensetracker.menu.*;
import com.expensetracker.repository.*;
import com.expensetracker.service.*;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // =====================================
        // 1. Repositories
        // =====================================

        CategoryRepository categoryRepository =
                new CsvCategoryRepository();

        TransactionRepository transactionRepository =
                new CsvTransactionRepository(categoryRepository);

        BudgetRepository budgetRepository =
                new CsvBudgetRepository(categoryRepository);

        // =====================================
        // 2. Services
        // =====================================

        CategoryService categoryService =
                new CategoryService(categoryRepository);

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

        // =====================================
        // 3. Menus
        // =====================================

        TransactionMenu transactionMenu =
                new TransactionMenu(
                        transactionService,
                        categoryRepository,
                        scanner
                );

        CategoryMenu categoryMenu =
                new CategoryMenu(
                        categoryService,
                        scanner
                );

        BudgetMenu budgetMenu =
                new BudgetMenu(
                        budgetService,
                        categoryRepository,
                        scanner
                );

        ReportMenu reportMenu =
                new ReportMenu(
                        transactionService,
                        scanner
                );

        // =====================================
        // 4. Main Menu
        // =====================================

        MainMenu mainMenu =
                new MainMenu(
                        transactionMenu,
                        categoryMenu,
                        budgetMenu,
                        reportMenu,
                        scanner
                );

        mainMenu.show();
    }
}
