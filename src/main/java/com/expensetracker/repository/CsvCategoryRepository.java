package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CsvCategoryRepository implements CategoryRepository {

    private static final String HEADER = "id,name,type";

    private final Path path;

    public CsvCategoryRepository() {
        this(Path.of("data/categories.csv"));
    }

    // Constructor for testing
    public CsvCategoryRepository(Path path) {
        this.path = Objects.requireNonNull(
                path,
                "File path cannot be null."
        );
    }

    // ==========================================
    // Helper Methods
    // ==========================================

    private void createParentDirectory() throws IOException {
        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private void writeHeader(BufferedWriter writer) throws IOException {
        writer.write(HEADER);
        writer.newLine();
    }

    private void writeCategory(
            BufferedWriter writer,
            Category category
    ) throws IOException {

        writer.write(
                category.getCategoryId() + "," +
                        category.getName() + "," +
                        category.getType()
        );

        writer.newLine();
    }

    private int findIndexById(List<Category> categories, int id) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getCategoryId() == id) {
                return i;
            }
        }

        return -1;
    }

    // ==========================================
    // Add Category
    // ==========================================

    @Override
    public void add(Category category) {

        Objects.requireNonNull(
                category,
                "Category cannot be null."
        );

        if (findById(category.getCategoryId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Category ID already exists: " +
                            category.getCategoryId()
            );
        }

        try {
            createParentDirectory();

            boolean fileExists = Files.exists(path);
            boolean isEmpty = !fileExists || Files.size(path) == 0;

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            )) {

                if (isEmpty) {
                    writeHeader(writer);
                }

                writeCategory(writer, category);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to add category.",
                    e
            );
        }
    }

    // ==========================================
    // Update Category
    // ==========================================

    @Override
    public void update(Category category) {

        Objects.requireNonNull(
                category,
                "Category cannot be null."
        );

        List<Category> categories = findAll();

        int index = findIndexById(
                categories,
                category.getCategoryId()
        );

        if (index == -1) {
            throw new IllegalArgumentException(
                    "Category not found with ID: " +
                            category.getCategoryId()
            );
        }

        categories.set(index, category);

        saveAll(categories);
    }

    // ==========================================
    // Delete Category
    // ==========================================

    @Override
    public void deleteById(int id) {

        List<Category> categories = findAll();

        categories.removeIf(category ->
                category.getCategoryId() == id
        );

        saveAll(categories);
    }

    // ==========================================
    // Find Category By ID
    // ==========================================

    @Override
    public Optional<Category> findById(int id) {

        return findAll().stream()
                .filter(category ->
                        category.getCategoryId() == id
                )
                .findFirst();
    }

    // ==========================================
    // Find All Categories
    // ==========================================

    @Override
    public List<Category> findAll() {

        List<Category> categories = new ArrayList<>();

        if (!Files.exists(path)) {
            return categories;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            reader.readLine(); // Skip header

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 3) {
                    throw new IllegalArgumentException(
                            "Invalid category CSV row: " + line
                    );
                }

                int id = Integer.parseInt(data[0]);

                String name = data[1];

                TransactionType type =
                        TransactionType.valueOf(data[2]);

                Category category = new Category(
                        id,
                        name,
                        type
                );

                categories.add(category);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read categories.",
                    e
            );
        }

        return categories;
    }

    // ==========================================
    // Save All Categories
    // ==========================================

    private void saveAll(List<Category> categories) {

        try {
            createParentDirectory();

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            )) {

                writeHeader(writer);

                for (Category category : categories) {
                    writeCategory(writer, category);
                }
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save categories.",
                    e
            );
        }
    }
}