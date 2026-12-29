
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

    @Test
    void shouldRejectInvalidCsvHeader() throws Exception {
        Path file = tempDir.resolve("invalid-header.csv");

        Files.writeString(
                file,
                "categoryId,categoryName,type\n"
                        + "1,Food,EXPENSE\n"
        );

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectMissingColumns() throws Exception {
        Path file = tempDir.resolve("missing-columns.csv");

        Files.writeString(
                file,
                "id,name,type\n"
                        + "1,Food\n"
        );

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectInvalidCategoryId() throws Exception {
        Path file = tempDir.resolve("invalid-id.csv");

        Files.writeString(
                file,
                "id,name,type\n"
                        + "abc,Food,EXPENSE\n"
        );

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectInvalidCategoryType() throws Exception {
        Path file = tempDir.resolve("invalid-type.csv");

        Files.writeString(
                file,
                "id,name,type\n"
                        + "1,Food,INVALID_TYPE\n"
        );

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldIncludeRecordNumberInErrorMessage() throws Exception {
        Path file = tempDir.resolve("invalid-record.csv");

        Files.writeString(
                file,
                "id,name,type\n"
                        + "1,Food,EXPENSE\n"
                        + "abc,Transport,EXPENSE\n"
        );

        CsvCategoryRepository repository =
                new CsvCategoryRepository(file);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                repository::findAll
        );

        assertTrue(exception.getMessage().contains("record 3"));
    }

}
