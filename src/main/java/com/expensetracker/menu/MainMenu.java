
package com.expensetracker.menu;

import java.util.Scanner;

public class MainMenu {

    private final TransactionMenu transactionMenu;
    private final CategoryMenu categoryMenu;
    private final BudgetMenu budgetMenu;
    private final ReportMenu reportMenu;
    private final Scanner scanner;

    public MainMenu(
            TransactionMenu transactionMenu,
            CategoryMenu categoryMenu,
            BudgetMenu budgetMenu,
            ReportMenu reportMenu,
            Scanner scanner
    ) {
        this.transactionMenu = transactionMenu;
        this.categoryMenu = categoryMenu;
        this.budgetMenu = budgetMenu;
        this.reportMenu = reportMenu;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("       PERSONAL EXPENSE TRACKER");
            System.out.println("====================================");
            System.out.println("1. Transaction Management");
            System.out.println("2. Category Management");
            System.out.println("3. Budget Management");
            System.out.println("4. Financial Reports");
            System.out.println("0. Exit");
            System.out.println("====================================");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> transactionMenu.show();
                case "2" -> categoryMenu.show();
                case "3" -> budgetMenu.show();
                case "4" -> reportMenu.show();
                case "0" -> {
                    System.out.println("Thank you for using the application!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
