package com.expensetracker.app;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.CsvCategoryRepository;
import com.expensetracker.service.CategoryService;

import java.util.List;
import java.util.Optional;

public class CategoryServiceTest {

    public static void main(String[] args) {

        CategoryRepository repository = new CsvCategoryRepository();

        CategoryService service = new CategoryService(repository);

        System.out.println("========== CATEGORY SERVICE TEST ==========");

        // Test 1: Add Valid Category
        System.out.println("\n--- Test 1: Add Valid Category ---");

        Category food = new Category(
                101, "Healthcare", TransactionType.EXPENSE
        );

        try {
            service.addCategory(food);
            System.out.println("Category added successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test 2: Add Duplicate ID
        System.out.println("\n--- Test 2: Add Duplicate ID ---");

        try {
            service.addCategory(food);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 3: Add Duplicate Name + Type
        System.out.println("\n--- Test 3: Add Duplicate Name ---");

        Category duplicateName = new Category(
                102, "healthcare", TransactionType.EXPENSE
        );

        try {
            service.addCategory(duplicateName);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 4: Add Empty Name
        System.out.println("\n--- Test 4: Add Empty Name ---");

        Category emptyName = new Category(
                103, "   ", TransactionType.EXPENSE
        );

        try {
            service.addCategory(emptyName);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 5: Add Name With Spaces
        System.out.println("\n--- Test 5: Trim Category Name ---");

        Category spacedName = new Category(
                104,
                "   Personal Care   ",
                TransactionType.EXPENSE
        );

        try {
            service.addCategory(spacedName);
            System.out.println("Saved Name: [" + spacedName.getName() + "]");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test 6: Update Existing Category
        System.out.println("\n--- Test 6: Update Existing Category ---");

        Category updated = new Category(
                101, "Medical Expenses", TransactionType.EXPENSE
        );

        try {
            service.updateCategory(updated);
            System.out.println("Category updated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test 7: Update Duplicate Name
        System.out.println("\n--- Test 7: Update Duplicate Name ---");

        Category duplicateUpdate = new Category(
                101, "Food", TransactionType.EXPENSE
        );

        try {
            service.updateCategory(duplicateUpdate);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 8: Update Non-existing Category
        System.out.println("\n--- Test 8: Update Non-existing Category ---");

        Category notFound = new Category(
                999, "Unknown", TransactionType.EXPENSE
        );

        try {
            service.updateCategory(notFound);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        // Test 9: Get All Categories
        System.out.println("\n--- Test 9: Get All Categories ---");

        List<Category> categories = service.getAllCategories();

        categories.forEach(System.out::println);

        // Test 10: Get Category By ID
        System.out.println("\n--- Test 10: Get Category By ID ---");

        Optional<Category> result = service.getCategoryById(101);

        result.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Category not found.")
        );

        // Test 11: Delete Existing Category
        System.out.println("\n--- Test 11: Delete Existing Category ---");

        try {
            service.deleteCategory(101);
            System.out.println("Category deleted successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // Test 12: Delete Non-existing Category
        System.out.println("\n--- Test 12: Delete Non-existing Category ---");

        try {
            service.deleteCategory(999);
        } catch (IllegalArgumentException e) {
            System.out.println("Expected Error: " + e.getMessage());
        }

        System.out.println("\n========== TEST FINISHED ==========");
    }
}