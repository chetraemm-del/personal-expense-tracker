
package com.expensetracker.repository;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvBudgetRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvBudgetRepository repository;
    private CsvCategoryRepository categoryRepository;
    private Category foodCategory;
    private Path csvPath;

    @BeforeEach
    void setUp() {
        csvPath = tempDir.resolve("budgets.csv");

        categoryRepository = new CsvCategoryRepository(
                tempDir.resolve("categories.csv")
        );

        foodCategory = new Category(
                1,
                "Food",
                TransactionType.EXPENSE
        );

        categoryRepository.add(foodCategory);

        repository = new CsvBudgetRepository(
                csvPath,
                categoryRepository
        );
    }

    // ==========================================
    // Add Budget Tests
    // ==========================================

    @Test
    void testAddBudget() {
        Budget budget = new Budget(
                1,
                foodCategory,
                new BigDecimal("500.00"),
                12,
                2026
        );

        repository.add(budget);

        Budget saved = repository.findById(1).orElseThrow();

        assertEquals(1, saved.getBudgetId());
        assertEquals("500.00", saved.getAmountLimit().toPlainString());
        assertEquals(BigDecimal.ZERO, saved.getSpentAmount());
    }

    @Test
    void testAddDuplicateBudgetId() {
        Budget budget1 = new Budget(
                1, foodCategory,
                new BigDecimal("500.00"), 12, 2026
        );

        Budget budget2 = new Budget(
                1, foodCategory,
                new BigDecimal("300.00"), 12, 2026
        );

        repository.add(budget1);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(budget2)
        );
    }

    // ==========================================
    // Find Budget Tests
    // ==========================================

    @Test
    void testFindById() {
        Budget budget = new Budget(
                1, foodCategory,
                new BigDecimal("500.00"), 12, 2026
        );

        repository.add(budget);

        Budget result = repository.findById(1).orElseThrow();

        assertEquals(1, result.getBudgetId());
        assertEquals("Food", result.getCategory().getName());
    }

    @Test
    void testFindByIdNotFound() {
        assertTrue(repository.findById(999).isEmpty());
    }

    @Test
    void testFindAll() {
        Budget budget1 = new Budget(
                1, foodCategory,
                new BigDecimal("500.00"), 12, 2026
        );

        Budget budget2 = new Budget(
                2, foodCategory,
                new BigDecimal("300.00"), 11, 2026
        );

        repository.add(budget1);
        repository.add(budget2);

        List<Budget> budgets = repository.findAll();

        assertEquals(2, budgets.size());
        assertEquals(1, budgets.get(0).getBudgetId());
        assertEquals(2, budgets.get(1).getBudgetId());
    }

    // ==========================================
    // Update Budget Tests
    // ==========================================

    @Test
    void testUpdateBudget() {
        Budget budget = new Budget(
                1, foodCategory,
                new BigDecimal("500.00"), 12, 2026
        );

        repository.add(budget);

        Budget updatedBudget = new Budget(
                1, foodCategory,
                new BigDecimal("800.00"), 12, 2026
        );

        updatedBudget.setSpentAmount(new BigDecimal("200.00"));

        repository.update(updatedBudget);

        Budget result = repository.findById(1).orElseThrow();

        assertEquals(
                new BigDecimal("800.00"),
                result.getAmountLimit()
        );

        assertEquals(
                new BigDecimal("200.00"),
                result.getSpentAmount()
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testUpdateBudgetNotFound() {
        Budget budget = new Budget(
                999, foodCategory,
                new BigDecimal("500.00"), 12, 2026
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.update(budget)
        );
    }

    // ==========================================
    // Delete Budget Tests
    // ==========================================

    @Test
    void testDeleteBudget() {
        Budget budget = new Budget(
                1, foodCategory,
                new BigDecimal("500.00"), 12, 2026
        );

        repository.add(budget);

        repository.deleteById(1);

        assertTrue(repository.findById(1).isEmpty());
        assertTrue(repository.findAll().isEmpty());
    }

    // ==========================================
    // Persistence Tests
    // ==========================================

    @Test
    void testSpentAmountIsPreservedAfterReadingCsv() {
        Budget budget = new Budget(
                1, foodCategory,
                new BigDecimal("500.00"), 12, 2026
        );

        budget.setSpentAmount(new BigDecimal("150.00"));

        repository.add(budget);

        // Simulate loading the repository again
        CsvBudgetRepository newRepository =
                new CsvBudgetRepository(csvPath, categoryRepository);

        Budget loaded = newRepository.findById(1).orElseThrow();

        assertEquals(
                new BigDecimal("150.00"),
                loaded.getSpentAmount()
        );

        assertEquals(
                new BigDecimal("350.00"),
                loaded.getRemainingBudget()
        );
    }

    @Test
    void testFindAllWithHeaderOnly() throws Exception {
        Files.writeString(
                csvPath,
                "id,categoryId,amountLimit,spentAmount,month,year\n"
        );

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void testFindAllWhenFileDoesNotExist() {
        assertFalse(Files.exists(csvPath));
        assertTrue(repository.findAll().isEmpty());
    }
}
