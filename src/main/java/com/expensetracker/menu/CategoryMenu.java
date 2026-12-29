
package com.expensetracker.menu;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import com.expensetracker.service.CategoryService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CategoryMenu {

    private final CategoryService categoryService;
    private final Scanner scanner;

    public CategoryMenu(
            CategoryService categoryService,
            Scanner scanner
    ) {
        this.categoryService = categoryService;
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n========== CATEGORY MANAGEMENT ==========");
            System.out.println("1. Add Category");
            System.out.println("2. View All Categories");
            System.out.println("3. Search Category by ID");
            System.out.println("4. Update Category");
            System.out.println("5. Delete Category");
            System.out.println("0. Back");
            System.out.println("=========================================");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addCategory();
                    case "2" -> viewAllCategories();
                    case "3" -> searchCategory();
                    case "4" -> updateCategory();
                    case "5" -> deleteCategory();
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

    private void addCategory() {
        System.out.println("\n--- Add Category ---");

        System.out.print("Category ID: ");
        int id = readInt();

        System.out.print("Category Name: ");
        String name = scanner.nextLine().trim();

        TransactionType type = selectType();

        Category category = new Category(id, name, type);

        categoryService.addCategory(category);

        System.out.println("Category added successfully.");
    }

    private void viewAllCategories() {
        System.out.println("\n--- All Categories ---");

        List<Category> categories =
                categoryService.getAllCategories();

        displayCategories(categories);
    }

    private void searchCategory() {
        System.out.println("\n--- Search Category ---");

        System.out.print("Category ID: ");
        int id = readInt();

        Optional<Category> category =
                categoryService.getCategoryById(id);

        category.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Category not found.")
        );
    }

    private void updateCategory() {
        System.out.println("\n--- Update Category ---");

        System.out.print("Category ID: ");
        int id = readInt();

        Optional<Category> result =
                categoryService.getCategoryById(id);

        if (result.isEmpty()) {
            System.out.println("Category not found.");
            return;
        }

        Category oldCategory = result.get();

        System.out.println("Current Category: " + oldCategory);

        System.out.print("New Category Name: ");
        String name = scanner.nextLine().trim();

        System.out.println("Select New Category Type:");
        TransactionType type = selectType();

        Category updatedCategory =
                new Category(id, name, type);

        categoryService.updateCategory(updatedCategory);

        System.out.println("Category updated successfully.");
    }

    private void deleteCategory() {
        System.out.println("\n--- Delete Category ---");

        System.out.print("Category ID: ");
        int id = readInt();

        Optional<Category> result =
                categoryService.getCategoryById(id);

        if (result.isEmpty()) {
            System.out.println("Category not found.");
            return;
        }

        System.out.println("Category: " + result.get());
        System.out.print("Are you sure? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {
            categoryService.deleteCategory(id);
            System.out.println("Category deleted successfully.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private TransactionType selectType() {
        System.out.println("1. INCOME");
        System.out.println("2. EXPENSE");
        System.out.print("Choose type: ");

        int choice = readInt();

        return switch (choice) {
            case 1 -> TransactionType.INCOME;
            case 2 -> TransactionType.EXPENSE;
            default -> throw new IllegalArgumentException(
                    "Invalid transaction type."
            );
        };
    }

    private void displayCategories(List<Category> categories) {
        if (categories.isEmpty()) {
            System.out.println("No categories found.");
            return;
        }

        categories.forEach(System.out::println);
    }

    private int readInt() {
        return Integer.parseInt(scanner.nextLine().trim());
    }
}
