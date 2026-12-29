
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import com.expensetracker.util.CsvUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvCategoryRepository implements CategoryRepository {

    private static final String HEADER = "id,name,type";

    private final Path path;

    public CsvCategoryRepository() {
        this(Path.of("data/categories.csv"));
    }

    public CsvCategoryRepository(Path path) {
        this.path = path;
    }

    @Override
    public void add(Category category) {
        if (findById(category.getCategoryId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Category ID already exists: " + category.getCategoryId()
            );
        }

        createParentDirectory();

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND
        )) {
            if (!Files.exists(path) || Files.size(path) == 0) {
                writer.write(HEADER);
                writer.newLine();
            }

            CsvUtils.writeRecord(writer, List.of(
                    String.valueOf(category.getCategoryId()),
                    category.getName(),
                    category.getType().name()
            ));

        } catch (IOException e) {
            throw new IllegalStateException("Failed to save category.", e);
        }
    }

    @Override
    public void update(Category category) {
        List<Category> categories = findAll();

        boolean updated = false;

        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getCategoryId() == category.getCategoryId()) {
                categories.set(i, category);
                updated = true;
                break;
            }
        }

        if (!updated) {
            throw new IllegalArgumentException(
                    "Category not found: " + category.getCategoryId()
            );
        }

        saveAll(categories);
    }

    @Override
    public void deleteById(int id) {
        List<Category> categories = findAll();

        boolean removed = categories.removeIf(
                category -> category.getCategoryId() == id
        );

        if (!removed) {
            throw new IllegalArgumentException("Category not found: " + id);
        }

        saveAll(categories);
    }

    @Override
    public Optional<Category> findById(int id) {
        return findAll().stream()
                .filter(category -> category.getCategoryId() == id)
                .findFirst();
    }

    @Override
    public List<Category> findAll() {
        List<List<String>> records = readRecords();

        if (records.isEmpty()) {
            return new ArrayList<>();
        }

        validateHeader(records.get(0));

        List<Category> categories = new ArrayList<>();

        for (int i = 1; i < records.size(); i++) {
            List<String> row = records.get(i);
            int recordNumber = i + 1;

            try {
                if (row.size() != 3) {
                    throw new IllegalArgumentException("Expected 3 columns.");
                }

                int id = Integer.parseInt(row.get(0));
                String name = row.get(1);
                TransactionType type = TransactionType.valueOf(row.get(2));

                categories.add(new Category(id, name, type));

            } catch (RuntimeException e) {
                throw new IllegalStateException(
                        "Invalid category data in " + path
                                + " at record " + recordNumber + ": " + row,
                        e
                );
            }
        }

        return categories;
    }

    private List<List<String>> readRecords() {
        try {
            return CsvUtils.readAll(path);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read categories from " + path, e
            );
        }
    }

    private void validateHeader(List<String> header) {
        if (!header.equals(List.of("id", "name", "type"))) {
            throw new IllegalStateException(
                    "Invalid category CSV header in " + path
            );
        }
    }

    private void saveAll(List<Category> categories) {
        createParentDirectory();

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.TRUNCATE_EXISTING
        )) {
            writer.write(HEADER);
            writer.newLine();

            for (Category category : categories) {
                CsvUtils.writeRecord(writer, List.of(
                        String.valueOf(category.getCategoryId()),
                        category.getName(),
                        category.getType().name()
                ));
            }

        } catch (IOException e) {
            throw new IllegalStateException("Failed to save categories.", e);
        }
    }

    private void createParentDirectory() {
        try {
            Path parent = path.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to create category directory.", e
            );
        }
    }
}
