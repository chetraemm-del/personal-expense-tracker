
package com.expensetracker.menu;

import java.util.Scanner;

public class MainMenu {

    private final TransactionMenu transactionMenu;
    private final Scanner scanner;

    public MainMenu(
            TransactionMenu transactionMenu,
            Scanner scanner
    ) {
        this.transactionMenu = transactionMenu;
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
                case "2" -> System.out.println("Category Menu coming next.");
                case "3" -> System.out.println("Budget Menu coming next.");
                case "4" -> System.out.println("Report Menu coming next.");
                case "0" -> {
                    System.out.println("Thank you for using the application!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
