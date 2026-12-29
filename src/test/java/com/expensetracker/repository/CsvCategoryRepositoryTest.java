
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CsvCategoryRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndReadCategoryWithComma() {
        Path file = tempDir.resolve("categories.csv");

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        Category category = new Category(
                1,
                "Food, Drinks",
                TransactionType.EXPENSE
        );

        repository.add(category);

        Category saved = repository.findById(1).orElseThrow();

        assertEquals("Food, Drinks", saved.getName());
        assertEquals(TransactionType.EXPENSE, saved.getType());
    }

    @Test
    void shouldSaveAndReadCategoryWithDoubleQuotes() {
        Path file = tempDir.resolve("categories.csv");

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        Category category = new Category(
                1,
                "Books \"Special\"",
                TransactionType.EXPENSE
        );

        repository.add(category);

        Category saved = repository.findById(1).orElseThrow();

        assertEquals("Books \"Special\"", saved.getName());
    }

    @Test
    void shouldPreserveLegacyCategoryData() throws Exception {
        Path file = tempDir.resolve("categories.csv");

        Files.writeString(
                file,
                "id,name,type\n1,Food,EXPENSE\n"
        );

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        Category category = repository.findById(1).orElseThrow();

        assertEquals("Food", category.getName());
    }

    @Test
    void shouldWriteQuotedCategoryNameToCsv() throws Exception {
        Path file = tempDir.resolve("categories.csv");

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        repository.add(new Category(
                1,
                "Food, Drinks",
                TransactionType.EXPENSE
        ));

        String content = Files.readString(file);

        assertTrue(content.contains("\"Food, Drinks\""));
    }
}
