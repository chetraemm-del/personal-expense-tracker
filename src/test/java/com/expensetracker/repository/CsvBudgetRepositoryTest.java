
package com.expensetracker.repository;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CsvBudgetRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvBudgetRepository createRepository(
            Path budgetFile,
            Path categoryFile
    ) {
        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        categoryRepository.add(new Category(
                1,
                "Food",
                TransactionType.EXPENSE
        ));

        return new CsvBudgetRepository(
                budgetFile,
                categoryRepository
        );
    }

    private Budget createBudget() {
        Category category = new Category(
                1,
                "Food",
                TransactionType.EXPENSE
        );

        Budget budget = new Budget(
                1,
                category,
                new BigDecimal("500.00"),
                12,
                2026
        );

        budget.setSpentAmount(new BigDecimal("150.00"));

        return budget;
    }

    @Test
    void shouldSaveAndReadBudget() {
        Path budgetFile = tempDir.resolve("budgets.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvBudgetRepository repository =
                createRepository(budgetFile, categoryFile);

        repository.add(createBudget());

        Budget saved = repository.findById(1).orElseThrow();

        assertEquals(
                new BigDecimal("500.00"),
                saved.getAmountLimit()
        );

        assertEquals(
                new BigDecimal("150.00"),
                saved.getSpentAmount()
        );
    }

    @Test
    void shouldPreserveBudgetRemainingAmount() {
        Path budgetFile = tempDir.resolve("budgets.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvBudgetRepository repository =
                createRepository(budgetFile, categoryFile);

        repository.add(createBudget());

        Budget saved = repository.findById(1).orElseThrow();

        assertEquals(
                new BigDecimal("350.00"),
                saved.getRemainingBudget()
        );
    }

    @Test
    void shouldUpdateBudget() {
        Path budgetFile = tempDir.resolve("budgets.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvBudgetRepository repository =
                createRepository(budgetFile, categoryFile);

        repository.add(createBudget());

        Budget updated = createBudget();
        updated.setAmountLimit(new BigDecimal("800.00"));

        repository.update(updated);

        Budget saved = repository.findById(1).orElseThrow();

        assertEquals(
                new BigDecimal("800.00"),
                saved.getAmountLimit()
        );
    }

    @Test
    void shouldDeleteBudget() {
        Path budgetFile = tempDir.resolve("budgets.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvBudgetRepository repository =
                createRepository(budgetFile, categoryFile);

        repository.add(createBudget());
        repository.deleteById(1);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldPreserveLegacyBudgetData() throws Exception {
        Path budgetFile = tempDir.resolve("budgets.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(budgetFile, categoryFile);

        Files.writeString(
                budgetFile,
                "id,categoryId,amountLimit,spentAmount,month,year\n"
                        + "1,1,500.00,150.00,12,2026\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvBudgetRepository repository =
                new CsvBudgetRepository(
                        budgetFile,
                        categoryRepository
                );

        Budget saved = repository.findById(1).orElseThrow();

        assertEquals(12, saved.getMonth());
        assertEquals(2026, saved.getYear());
        assertEquals(
                new BigDecimal("150.00"),
                saved.getSpentAmount()
        );
    }

    @Test
    void shouldRejectInvalidBudgetHeader() throws Exception {
        Path budgetFile = tempDir.resolve("invalid-header.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(budgetFile, categoryFile);

        Files.writeString(
                budgetFile,
                "budgetId,categoryId,amountLimit,spentAmount,month,year\n"
                        + "1,1,500.00,150.00,12,2026\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvBudgetRepository repository =
                new CsvBudgetRepository(budgetFile, categoryRepository);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectInvalidBudgetAmount() throws Exception {
        Path budgetFile = tempDir.resolve("invalid-amount.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(budgetFile, categoryFile);

        Files.writeString(
                budgetFile,
                "id,categoryId,amountLimit,spentAmount,month,year\n"
                        + "1,1,invalid,150.00,12,2026\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvBudgetRepository repository =
                new CsvBudgetRepository(budgetFile, categoryRepository);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectInvalidBudgetMonth() throws Exception {
        Path budgetFile = tempDir.resolve("invalid-month.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(budgetFile, categoryFile);

        Files.writeString(
                budgetFile,
                "id,categoryId,amountLimit,spentAmount,month,year\n"
                        + "1,1,500.00,150.00,13,2026\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvBudgetRepository repository =
                new CsvBudgetRepository(budgetFile, categoryRepository);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectMissingCategoryReference() throws Exception {
        Path budgetFile = tempDir.resolve("missing-category.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(budgetFile, categoryFile);

        Files.writeString(
                budgetFile,
                "id,categoryId,amountLimit,spentAmount,month,year\n"
                        + "1,99,500.00,150.00,12,2026\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvBudgetRepository repository =
                new CsvBudgetRepository(budgetFile, categoryRepository);

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldIncludeRecordNumberInBudgetError() throws Exception {
        Path budgetFile = tempDir.resolve("invalid-record.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(budgetFile, categoryFile);

        Files.writeString(
                budgetFile,
                "id,categoryId,amountLimit,spentAmount,month,year\n"
                        + "1,1,500.00,150.00,12,2026\n"
                        + "2,1,invalid,100.00,12,2026\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvBudgetRepository repository =
                new CsvBudgetRepository(budgetFile, categoryRepository);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                repository::findAll
        );

        assertTrue(exception.getMessage().contains("record 3"));
    }

}
