package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.repository.CsvCategoryRepository;
import com.expensetracker.repository.CsvTransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceIntegrationTest {

    @TempDir
    Path tempDir;

    private CsvCategoryRepository categoryRepository;
    private CsvTransactionRepository transactionRepository;
    private TransactionService transactionService;

    private Category incomeCategory;
    private Category expenseCategory;

    private Path categoryPath;
    private Path transactionPath;

    @BeforeEach
    void setUp() throws IOException {

        categoryPath = tempDir.resolve("categories.csv");
        transactionPath = tempDir.resolve("transactions.csv");

        Files.writeString(
                categoryPath,
                "id,name,type\n" +
                        "1,Salary,INCOME\n" +
                        "2,Food,EXPENSE\n"
        );

        Files.writeString(
                transactionPath,
                "id,type,amount,description,date,categoryId,status\n"
        );

        categoryRepository =
                new CsvCategoryRepository(categoryPath);

        transactionRepository =
                new CsvTransactionRepository(
                        transactionPath,
                        categoryRepository
                );

        transactionService =
                new TransactionService(
                        transactionRepository,
                        categoryRepository
                );

        incomeCategory = categoryRepository.findById(1)
                .orElseThrow();

        expenseCategory = categoryRepository.findById(2)
                .orElseThrow();
    }

    // Helper method for BigDecimal assertions
    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual)
        );
    }

    private Income createIncome() {

        return new Income(
                1,
                new BigDecimal("1000.00"),
                "Monthly Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );
    }

    private Expense createExpense() {

        return new Expense(
                2,
                new BigDecimal("200.00"),
                "Food",
                LocalDate.of(2026, 12, 2),
                expenseCategory
        );
    }

    // ==========================================
    // 1. Add and Read Integration
    // ==========================================

    @Test
    void testAddAndReadTransactions() {

        transactionService.addTransaction(createIncome());
        transactionService.addTransaction(createExpense());

        assertEquals(
                2,
                transactionService.getAllTransactions().size()
        );

        Transaction savedIncome =
                transactionService.getTransactionById(1)
                        .orElseThrow();

        Transaction savedExpense =
                transactionService.getTransactionById(2)
                        .orElseThrow();

        assertMoney("1000.00", savedIncome.getAmount());
        assertEquals("Monthly Salary", savedIncome.getDescription());

        assertMoney("200.00", savedExpense.getAmount());
        assertEquals(TransactionType.EXPENSE, savedExpense.getType());
    }

    // ==========================================
    // 2. Update Integration
    // ==========================================

    @Test
    void testUpdateTransaction() {

        transactionService.addTransaction(createIncome());

        Income updatedIncome = new Income(
                1,
                new BigDecimal("1500.00"),
                "Updated Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );

        transactionService.updateTransaction(updatedIncome);

        Transaction result =
                transactionService.getTransactionById(1)
                        .orElseThrow();

        assertMoney("1500.00", result.getAmount());
        assertEquals("Updated Salary", result.getDescription());

        assertEquals(
                1,
                transactionService.getAllTransactions().size()
        );
    }

    // ==========================================
    // 3. Delete Integration
    // ==========================================

    @Test
    void testDeleteTransaction() {

        transactionService.addTransaction(createIncome());

        transactionService.deleteTransaction(1);

        assertTrue(
                transactionService.getTransactionById(1).isEmpty()
        );

        assertTrue(
                transactionService.getAllTransactions().isEmpty()
        );
    }

    // ==========================================
    // 4. Financial Report Integration
    // ==========================================

    @Test
    void testFinancialReportAfterAddingTransactions() {

        transactionService.addTransaction(createIncome());
        transactionService.addTransaction(createExpense());

        assertMoney(
                "1000.00",
                transactionService.getTotalIncome()
        );

        assertMoney(
                "200.00",
                transactionService.getTotalExpense()
        );

        assertMoney(
                "800.00",
                transactionService.getBalance()
        );
    }

    // ==========================================
    // 5. Duplicate ID Integration
    // ==========================================

    @Test
    void testDuplicateTransactionId() {

        transactionService.addTransaction(createIncome());

        Income duplicate = new Income(
                1,
                new BigDecimal("500.00"),
                "Another Salary",
                LocalDate.of(2026, 12, 5),
                incomeCategory
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(duplicate)
        );

        assertEquals(
                1,
                transactionService.getAllTransactions().size()
        );
    }

    // ==========================================
    // 6. Data Persistence Integration
    // ==========================================

    @Test
    void testTransactionPersistenceAfterRecreatingRepository() {

        transactionService.addTransaction(createIncome());
        transactionService.addTransaction(createExpense());

        // Recreate repositories using the same CSV files.
        CsvCategoryRepository newCategoryRepository =
                new CsvCategoryRepository(categoryPath);

        CsvTransactionRepository newTransactionRepository =
                new CsvTransactionRepository(
                        transactionPath,
                        newCategoryRepository
                );

        TransactionService newTransactionService =
                new TransactionService(
                        newTransactionRepository,
                        newCategoryRepository
                );

        assertEquals(
                2,
                newTransactionService.getAllTransactions().size()
        );

        assertMoney(
                "1000.00",
                newTransactionService.getTotalIncome()
        );

        assertMoney(
                "200.00",
                newTransactionService.getTotalExpense()
        );
    }
}