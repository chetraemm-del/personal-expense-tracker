
package com.expensetracker.app;

import com.expensetracker.menu.MainMenu;
import com.expensetracker.menu.TransactionMenu;
import com.expensetracker.repository.*;
import com.expensetracker.service.TransactionService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        CategoryRepository categoryRepository =
                new CsvCategoryRepository();

        TransactionRepository transactionRepository =
                new CsvTransactionRepository(categoryRepository);

        TransactionService transactionService =
                new TransactionService(
                        transactionRepository,
                        categoryRepository
                );

        TransactionMenu transactionMenu =
                new TransactionMenu(
                        transactionService,
                        categoryRepository,
                        scanner
                );

        MainMenu mainMenu =
                new MainMenu(transactionMenu, scanner);

        mainMenu.show();
    }
}
