
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionStatus;
import com.expensetracker.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CsvTransactionRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvTransactionRepository createRepository(
            Path transactionFile,
            Path categoryFile
    ) {
        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        categoryRepository.add(new Category(
                1,
                "Food",
                TransactionType.EXPENSE
        ));

        return new CsvTransactionRepository(
                transactionFile,
                categoryRepository
        );
    }

    private Expense createExpense(String description) {
        Category category = new Category(
                1,
                "Food",
                TransactionType.EXPENSE
        );

        return new Expense(
                1,
                new BigDecimal("25.50"),
                description,
                LocalDate.of(2026, 12, 29),
                category
        );
    }

    @Test
    void shouldSaveAndReadDescriptionWithComma() {
        Path transactionFile = tempDir.resolve("transactions.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvTransactionRepository repository =
                createRepository(transactionFile, categoryFile);

        repository.add(createExpense("Lunch, Coffee"));

        Transaction saved = repository.findById(1).orElseThrow();

        assertEquals("Lunch, Coffee", saved.getDescription());
    }

    @Test
    void shouldSaveAndReadDescriptionWithDoubleQuotes() {
        Path transactionFile = tempDir.resolve("transactions.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvTransactionRepository repository =
                createRepository(transactionFile, categoryFile);

        repository.add(createExpense("Bought \"Java\" book"));

        Transaction saved = repository.findById(1).orElseThrow();

        assertEquals(
                "Bought \"Java\" book",
                saved.getDescription()
        );
    }

    @Test
    void shouldSaveAndReadDescriptionWithNewline() {
        Path transactionFile = tempDir.resolve("transactions.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvTransactionRepository repository =
                createRepository(transactionFile, categoryFile);

        String description = "Lunch expense\nAt university";

        repository.add(createExpense(description));

        Transaction saved = repository.findById(1).orElseThrow();

        assertEquals(description, saved.getDescription());
    }

    @Test
    void shouldPreserveTransactionStatus() {
        Path transactionFile = tempDir.resolve("transactions.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvTransactionRepository repository =
                createRepository(transactionFile, categoryFile);

        Expense expense = createExpense("Lunch");
        expense.setStatus(TransactionStatus.COMPLETED);

        repository.add(expense);

        Transaction saved = repository.findById(1).orElseThrow();

        assertEquals(TransactionStatus.COMPLETED, saved.getStatus());
    }

    @Test
    void shouldPreserveLegacyTransactionData() throws Exception {
        Path transactionFile = tempDir.resolve("transactions.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(transactionFile, categoryFile);

        Files.writeString(
                transactionFile,
                "id,type,amount,description,date,categoryId,status\n"
                        + "1,EXPENSE,25.50,Lunch,2026-12-29,1,COMPLETED\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvTransactionRepository repository =
                new CsvTransactionRepository(
                        transactionFile,
                        categoryRepository
                );

        Transaction saved = repository.findById(1).orElseThrow();

        assertEquals("Lunch", saved.getDescription());
        assertEquals(new BigDecimal("25.50"), saved.getAmount());
    }

    @Test
    void shouldWriteQuotedDescriptionToCsv() throws Exception {
        Path transactionFile = tempDir.resolve("transactions.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        CsvTransactionRepository repository =
                createRepository(transactionFile, categoryFile);

        repository.add(createExpense("Lunch, Coffee"));

        String content = Files.readString(transactionFile);

        assertTrue(content.contains("\"Lunch, Coffee\""));
    }

    @Test
    void shouldRejectInvalidTransactionHeader() throws Exception {
        Path transactionFile = tempDir.resolve("invalid-header.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(transactionFile, categoryFile);

        Files.writeString(
                transactionFile,
                "id,type,amount,description,date,categoryId\n"
                        + "1,EXPENSE,25.50,Lunch,2026-12-29,1\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvTransactionRepository repository =
                new CsvTransactionRepository(
                        transactionFile,
                        categoryRepository
                );

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectInvalidTransactionAmount() throws Exception {
        Path transactionFile = tempDir.resolve("invalid-amount.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(transactionFile, categoryFile);

        Files.writeString(
                transactionFile,
                "id,type,amount,description,date,categoryId,status\n"
                        + "1,EXPENSE,abc,Lunch,2026-12-29,1,COMPLETED\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvTransactionRepository repository =
                new CsvTransactionRepository(
                        transactionFile,
                        categoryRepository
                );

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectInvalidTransactionDate() throws Exception {
        Path transactionFile = tempDir.resolve("invalid-date.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(transactionFile, categoryFile);

        Files.writeString(
                transactionFile,
                "id,type,amount,description,date,categoryId,status\n"
                        + "1,EXPENSE,25.50,Lunch,invalid-date,1,COMPLETED\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvTransactionRepository repository =
                new CsvTransactionRepository(
                        transactionFile,
                        categoryRepository
                );

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectInvalidTransactionType() throws Exception {
        Path transactionFile = tempDir.resolve("invalid-type.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(transactionFile, categoryFile);

        Files.writeString(
                transactionFile,
                "id,type,amount,description,date,categoryId,status\n"
                        + "1,INVALID,25.50,Lunch,2026-12-29,1,COMPLETED\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvTransactionRepository repository =
                new CsvTransactionRepository(
                        transactionFile,
                        categoryRepository
                );

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldRejectMissingCategoryReference() throws Exception {
        Path transactionFile = tempDir.resolve("missing-category.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(transactionFile, categoryFile);

        Files.writeString(
                transactionFile,
                "id,type,amount,description,date,categoryId,status\n"
                        + "1,EXPENSE,25.50,Lunch,2026-12-29,99,COMPLETED\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvTransactionRepository repository =
                new CsvTransactionRepository(
                        transactionFile,
                        categoryRepository
                );

        assertThrows(
                IllegalStateException.class,
                repository::findAll
        );
    }

    @Test
    void shouldIncludeRecordNumberInTransactionError() throws Exception {
        Path transactionFile = tempDir.resolve("invalid-record.csv");
        Path categoryFile = tempDir.resolve("categories.csv");

        createRepository(transactionFile, categoryFile);

        Files.writeString(
                transactionFile,
                "id,type,amount,description,date,categoryId,status\n"
                        + "1,EXPENSE,25.50,Lunch,2026-12-29,1,COMPLETED\n"
                        + "2,EXPENSE,abc,Dinner,2026-12-29,1,COMPLETED\n"
        );

        CsvCategoryRepository categoryRepository =
                new CsvCategoryRepository(categoryFile);

        CsvTransactionRepository repository =
                new CsvTransactionRepository(
                        transactionFile,
                        categoryRepository
                );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                repository::findAll
        );

        assertTrue(exception.getMessage().contains("record 3"));
    }

}
