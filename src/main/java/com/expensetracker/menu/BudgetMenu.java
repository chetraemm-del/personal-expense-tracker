
package com.expensetracker.menu;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.service.BudgetService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class BudgetMenu {

    private final BudgetService budgetService;
    private final CategoryRepository categoryRepository;
    private final Scanner scanner;

    public BudgetMenu(
            BudgetService budgetService,
            CategoryRepository categoryRepository,
            Scanner scanner
    ) {
        this.budgetService = budgetService;
        this.categoryRepository = categoryRepository;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n========== BUDGET MANAGEMENT ==========");
            System.out.println("1. Create Budget");
            System.out.println("2. View All Budgets");
            System.out.println("3. View Budget by ID");
            System.out.println("4. View Budgets by Month");
            System.out.println("5. View Budgets by Category");
            System.out.println("6. Update Budget");
            System.out.println("7. Delete Budget");
            System.out.println("8. Check Remaining Budget");
            System.out.println("9. View Over-budget Alerts");
            System.out.println("0. Back");
            System.out.println("=======================================");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> createBudget();
                    case "2" -> viewAllBudgets();
                    case "3" -> viewBudgetById();
                    case "4" -> viewBudgetsByMonth();
                    case "5" -> viewBudgetsByCategory();
                    case "6" -> updateBudget();
                    case "7" -> deleteBudget();
                    case "8" -> checkRemainingBudget();
                    case "9" -> viewOverBudgets();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void createBudget() {
        System.out.println("\n--- Create Budget ---");

        System.out.print("Budget ID: ");
        int id = readInt();

        Category category = selectExpenseCategory();

        System.out.print("Budget Limit: ");
        BigDecimal amount = readBigDecimal();

        System.out.print("Month (1-12): ");
        int month = readInt();

        System.out.print("Year: ");
        int year = readInt();

        Budget budget = new Budget(
                id, category, amount, month, year
        );

        budgetService.createBudget(budget);

        System.out.println("Budget created successfully.");
    }

    private void viewAllBudgets() {
        System.out.println("\n--- All Budgets ---");

        displayBudgets(budgetService.getAllBudgets());
    }

    private void viewBudgetById() {
        System.out.print("Budget ID: ");
        int id = readInt();

        Optional<Budget> budget = budgetService.getBudgetById(id);

        budget.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Budget not found.")
        );
    }

    private void viewBudgetsByMonth() {
        System.out.print("Month (1-12): ");
        int month = readInt();

        System.out.print("Year: ");
        int year = readInt();

        displayBudgets(
                budgetService.getBudgetsByMonth(month, year)
        );
    }

    private void viewBudgetsByCategory() {
        Category category = selectExpenseCategory();

        displayBudgets(
                budgetService.getBudgetsByCategory(
                        category.getCategoryId()
                )
        );
    }

    private void updateBudget() {
        System.out.println("\n--- Update Budget ---");

        System.out.print("Budget ID: ");
        int id = readInt();

        Optional<Budget> result = budgetService.getBudgetById(id);

        if (result.isEmpty()) {
            System.out.println("Budget not found.");
            return;
        }

        System.out.println("Current Budget: " + result.get());

        Category category = selectExpenseCategory();

        System.out.print("New Budget Limit: ");
        BigDecimal amount = readBigDecimal();

        System.out.print("New Month (1-12): ");
        int month = readInt();

        System.out.print("New Year: ");
        int year = readInt();

        Budget updatedBudget = new Budget(
                id, category, amount, month, year
        );

        budgetService.updateBudget(updatedBudget);

        System.out.println("Budget updated successfully.");
    }

    private void deleteBudget() {
        System.out.print("Budget ID: ");
        int id = readInt();

        Optional<Budget> result = budgetService.getBudgetById(id);

        if (result.isEmpty()) {
            System.out.println("Budget not found.");
            return;
        }

        System.out.println(result.get());
        System.out.print("Confirm deletion? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {
            budgetService.deleteBudget(id);
            System.out.println("Budget deleted successfully.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void checkRemainingBudget() {
        System.out.print("Budget ID: ");
        int id = readInt();

        BigDecimal remaining = budgetService.getRemainingBudget(id);

        System.out.println("Remaining Budget: " + remaining);

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("WARNING: Budget exceeded!");
        }
    }

    private void viewOverBudgets() {
        System.out.print("Month (1-12): ");
        int month = readInt();

        System.out.print("Year: ");
        int year = readInt();

        List<Budget> budgets =
                budgetService.getOverBudgets(month, year);

        if (budgets.isEmpty()) {
            System.out.println("No over-budget categories. Great job!");
            return;
        }

        System.out.println("\n========== OVER-BUDGET ALERTS ==========");

        budgets.forEach(budget -> {
            System.out.println(budget);
            System.out.println("WARNING: Budget exceeded!");
        });
    }

    private Category selectExpenseCategory() {
        System.out.println("\nAvailable Expense Categories:");

        List<Category> categories = categoryRepository.findAll()
                .stream()
                .filter(category ->
                        category.getType() == TransactionType.EXPENSE
                )
                .toList();

        if (categories.isEmpty()) {
            throw new IllegalStateException(
                    "No expense categories available. Create one first."
            );
        }

        categories.forEach(System.out::println);

        System.out.print("Category ID: ");
        int categoryId = readInt();

        return categories.stream()
                .filter(category ->
                        category.getCategoryId() == categoryId
                )
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Expense category not found."
                ));
    }

    private void displayBudgets(List<Budget> budgets) {
        if (budgets.isEmpty()) {
            System.out.println("No budgets found.");
            return;
        }

        budgets.forEach(System.out::println);
    }

    private int readInt() {
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private BigDecimal readBigDecimal() {
        return new BigDecimal(scanner.nextLine().trim());
    }
}
