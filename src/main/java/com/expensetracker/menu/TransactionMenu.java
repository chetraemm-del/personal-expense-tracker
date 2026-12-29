
package com.expensetracker.menu;

import com.expensetracker.model.*;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class TransactionMenu {

    private final TransactionService transactionService;
    private final CategoryRepository categoryRepository;
    private final Scanner scanner;

    public TransactionMenu(
            TransactionService transactionService,
            CategoryRepository categoryRepository,
            Scanner scanner
    ) {
        this.transactionService = transactionService;
        this.categoryRepository = categoryRepository;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n========== TRANSACTION MANAGEMENT ==========");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View All Transactions");
            System.out.println("4. Search Transaction by ID");
            System.out.println("5. Update Transaction");
            System.out.println("6. Delete Transaction");
            System.out.println("7. Filter by Type");
            System.out.println("8. Filter by Category");
            System.out.println("9. Filter by Date Range");
            System.out.println("10. Sort Transactions");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice = readInt();

            try {
                switch (choice) {
                    case 1 -> addTransaction(TransactionType.INCOME);
                    case 2 -> addTransaction(TransactionType.EXPENSE);
                    case 3 -> displayTransactions(
                            transactionService.getAllTransactions()
                    );
                    case 4 -> searchById();
                    case 5 -> updateTransaction();
                    case 6 -> deleteTransaction();
                    case 7 -> filterByType();
                    case 8 -> filterByCategory();
                    case 9 -> filterByDateRange();
                    case 10 -> sortTransactions();
                    case 0 -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addTransaction(TransactionType type) {
        System.out.print("Transaction ID: ");
        int id = readInt();

        System.out.print("Amount: ");
        BigDecimal amount = readBigDecimal();

        System.out.print("Description: ");
        String description = scanner.nextLine();

        System.out.print("Date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());

        showCategories(type);

        System.out.print("Category ID: ");
        int categoryId = readInt();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found."
                ));

        Transaction transaction = type == TransactionType.INCOME
                ? new Income(id, amount, description, date, category)
                : new Expense(id, amount, description, date, category);

        transactionService.addTransaction(transaction);

        System.out.println("Transaction added successfully.");
    }

    private void updateTransaction() {
        System.out.print("Transaction ID: ");
        int id = readInt();

        Optional<Transaction> result =
                transactionService.getTransactionById(id);

        if (result.isEmpty()) {
            System.out.println("Transaction not found.");
            return;
        }

        Transaction old = result.get();

        System.out.println("Current transaction: " + old);

        System.out.print("New amount: ");
        BigDecimal amount = readBigDecimal();

        System.out.print("New description: ");
        String description = scanner.nextLine();

        System.out.print("New date (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());

        showCategories(old.getType());

        System.out.print("New category ID: ");
        int categoryId = readInt();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found."
                ));

        Transaction updated = old.getType() == TransactionType.INCOME
                ? new Income(id, amount, description, date, category)
                : new Expense(id, amount, description, date, category);

        updated.setStatus(old.getStatus());

        transactionService.updateTransaction(updated);

        System.out.println("Transaction updated successfully.");
    }

    private void deleteTransaction() {
        System.out.print("Transaction ID: ");
        int id = readInt();

        transactionService.deleteTransaction(id);

        System.out.println("Transaction deleted successfully.");
    }

    private void searchById() {
        System.out.print("Transaction ID: ");
        int id = readInt();

        transactionService.getTransactionById(id)
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Transaction not found.")
                );
    }

    private void filterByType() {
        System.out.println("1. Income");
        System.out.println("2. Expense");
        System.out.print("Choose: ");

        int choice = readInt();

        TransactionType type = switch (choice) {
            case 1 -> TransactionType.INCOME;
            case 2 -> TransactionType.EXPENSE;
            default -> throw new IllegalArgumentException("Invalid type.");
        };

        displayTransactions(transactionService.filterByType(type));
    }

    private void filterByCategory() {
        System.out.print("Category ID: ");
        int id = readInt();

        displayTransactions(transactionService.filterByCategory(id));
    }

    private void filterByDateRange() {
        System.out.print("Start date (YYYY-MM-DD): ");
        LocalDate start = LocalDate.parse(scanner.nextLine());

        System.out.print("End date (YYYY-MM-DD): ");
        LocalDate end = LocalDate.parse(scanner.nextLine());

        displayTransactions(
                transactionService.filterByDateRange(start, end)
        );
    }

    private void sortTransactions() {
        System.out.println("1. Amount ascending");
        System.out.println("2. Amount descending");
        System.out.println("3. Date ascending");
        System.out.println("4. Date descending");
        System.out.println("5. Description ascending");
        System.out.println("6. Description descending");
        System.out.print("Choose: ");

        int choice = readInt();

        List<Transaction> transactions = switch (choice) {
            case 1 -> transactionService.sortByAmountAscending();
            case 2 -> transactionService.sortByAmountDescending();
            case 3 -> transactionService.sortByDateAscending();
            case 4 -> transactionService.sortByDateDescending();
            case 5 -> transactionService.sortByDescriptionAscending();
            case 6 -> transactionService.sortByDescriptionDescending();
            default -> throw new IllegalArgumentException("Invalid choice.");
        };

        displayTransactions(transactions);
    }

    private void showCategories(TransactionType type) {
        System.out.println("\nAvailable Categories:");

        categoryRepository.findAll().stream()
                .filter(category -> category.getType() == type)
                .forEach(System.out::println);
    }

    private void displayTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        transactions.forEach(System.out::println);
    }

    private int readInt() {
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private BigDecimal readBigDecimal() {
        return new BigDecimal(scanner.nextLine().trim());
    }
}
