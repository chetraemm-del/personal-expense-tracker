
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.CsvCategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvCategoryRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvCategoryRepository repository;
    private Path csvPath;

    @BeforeEach
    void setUp() throws IOException {
        csvPath = tempDir.resolve("categories.csv");

        Files.writeString(
                csvPath,
                "id,name,type\n" +
                        "1,Salary,INCOME\n" +
                        "2,Food,EXPENSE\n"
        );

        repository = new CsvCategoryRepository(csvPath);
    }

    @Test
    void testAddCategory() {
        Category category =
                new Category(3, "Transportation", TransactionType.EXPENSE);

        repository.add(category);

        Category saved = repository.findById(3).orElseThrow();

        assertEquals("Transportation", saved.getName());
        assertEquals(TransactionType.EXPENSE, saved.getType());
    }

    @Test
    void testFindById() {
        Category category = repository.findById(1).orElseThrow();

        assertEquals(1, category.getCategoryId());
        assertEquals("Salary", category.getName());
        assertEquals(TransactionType.INCOME, category.getType());
    }

    @Test
    void testFindByIdNotFound() {
        assertTrue(repository.findById(999).isEmpty());
    }

    @Test
    void testFindAll() {
        List<Category> categories = repository.findAll();

        assertEquals(2, categories.size());
        assertEquals("Salary", categories.get(0).getName());
        assertEquals("Food", categories.get(1).getName());
    }

    @Test
    void testUpdateCategory() {
        Category updatedCategory =
                new Category(1, "Updated Salary", TransactionType.INCOME);

        repository.update(updatedCategory);

        Category result = repository.findById(1).orElseThrow();

        assertEquals("Updated Salary", result.getName());
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void testDeleteCategory() {
        repository.deleteById(1);

        assertTrue(repository.findById(1).isEmpty());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testFindAllWithHeaderOnly() throws IOException {
        Files.writeString(csvPath, "id,name,type\n");

        assertTrue(repository.findAll().isEmpty());
    }
}
