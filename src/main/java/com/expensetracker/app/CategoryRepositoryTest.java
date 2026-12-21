package com.expensetracker.app;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.CsvCategoryRepository;

import java.util.List;
import java.util.Optional;

public class CategoryRepositoryTest {

    public static void main(String[] args) {

        CategoryRepository repository =
                new CsvCategoryRepository();

        System.out.println("========== CATEGORY REPOSITORY TEST ==========");

        // Test 1: Find All
        System.out.println("\n--- Test 1: Find All Categories ---");

        List<Category> categories = repository.findAll();

        categories.forEach(System.out::println);

        // Test 2: Add
        System.out.println("\n--- Test 2: Add Category ---");

        Category category = new Category(
                100,
                "Healthcare",
                TransactionType.EXPENSE
        );

        repository.add(category);

        System.out.println("Category added successfully.");

        // Test 3: Find By ID
        System.out.println("\n--- Test 3: Find By ID ---");

        Optional<Category> result = repository.findById(100);

        result.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Category not found.")
        );

        // Test 4: Update
        System.out.println("\n--- Test 4: Update Category ---");

        Category updatedCategory = new Category(
                100,
                "Medical Expenses",
                TransactionType.EXPENSE
        );

        repository.update(updatedCategory);

        repository.findById(100).ifPresent(System.out::println);

        // Test 5: Delete
        System.out.println("\n--- Test 5: Delete Category ---");

        repository.deleteById(100);

        Optional<Category> deletedResult = repository.findById(100);

        System.out.println(
                "Category exists after deletion: "
                        + deletedResult.isPresent()
        );

        System.out.println("\n========== TEST FINISHED ==========");
    }
}