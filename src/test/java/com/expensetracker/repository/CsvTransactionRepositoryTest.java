package com.expensetracker.repository;

import com.expensetracker.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvTransactionRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvTransactionRepository repository;
    private CsvCategoryRepository categoryRepository;

    private Category incomeCategory;
    private Category expenseCategory;

    private Path transactionPath;
    private Path categoryPath;

    @BeforeEach
    void setUp() throws IOException {

        transactionPath = tempDir.resolve("transactions.csv");
        categoryPath = tempDir.resolve("categories.csv");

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

        incomeCategory = new Category(
                1, "Salary", TransactionType.INCOME
        );

        expenseCategory = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        repository = new CsvTransactionRepository(
                transactionPath,
                categoryRepository
        );
    }

    @Test
    void testAddIncome() {

        Income income = new Income(
                1,
                new BigDecimal("1000.00"),
                "Monthly Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );

        repository.add(income);

        Transaction saved = repository.findById(1).orElseThrow();

        assertEquals(TransactionType.INCOME, saved.getType());
        assertEquals(0, new BigDecimal("1000.00")
                .compareTo(saved.getAmount()));
        assertEquals("Monthly Salary", saved.getDescription());
        assertEquals("Salary", saved.getCategory().getName());
    }

    @Test
    void testAddExpense() {

        Expense expense = new Expense(
                2,
                new BigDecimal("100.00"),
                "Lunch",
                LocalDate.of(2026, 12, 2),
                expenseCategory
        );

        repository.add(expense);

        Transaction saved = repository.findById(2).orElseThrow();

        assertEquals(TransactionType.EXPENSE, saved.getType());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(saved.getAmount()));
        assertEquals("Lunch", saved.getDescription());
        assertEquals("Food", saved.getCategory().getName());
    }

    @Test
    void testFindById() {

        Income income = new Income(
                1,
                new BigDecimal("1000.00"),
                "Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );

        repository.add(income);

        Transaction result = repository.findById(1).orElseThrow();

        assertEquals(1, result.getId());
        assertEquals(0, new BigDecimal("1000.00")
                .compareTo(result.getAmount()));
    }

    @Test
    void testFindByIdNotFound() {

        assertTrue(repository.findById(999).isEmpty());
    }

    @Test
    void testFindAll() {

        repository.add(new Income(
                1,
                new BigDecimal("1000.00"),
                "Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        ));

        repository.add(new Expense(
                2,
                new BigDecimal("100.00"),
                "Lunch",
                LocalDate.of(2026, 12, 2),
                expenseCategory
        ));

        List<Transaction> transactions = repository.findAll();

        assertEquals(2, transactions.size());

        assertEquals(
                TransactionType.INCOME,
                transactions.get(0).getType()
        );

        assertEquals(
                TransactionType.EXPENSE,
                transactions.get(1).getType()
        );
    }

    @Test
    void testUpdateTransaction() {

        repository.add(new Income(
                1,
                new BigDecimal("1000.00"),
                "Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        ));

        Income updatedIncome = new Income(
                1,
                new BigDecimal("1500.00"),
                "Updated Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );

        repository.update(updatedIncome);

        Transaction result = repository.findById(1).orElseThrow();

        assertEquals(0, new BigDecimal("1500.00")
                .compareTo(result.getAmount()));

        assertEquals("Updated Salary", result.getDescription());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void testDeleteTransaction() {

        repository.add(new Income(
                1,
                new BigDecimal("1000.00"),
                "Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        ));

        repository.deleteById(1);

        assertTrue(repository.findById(1).isEmpty());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void testTransactionStatusPersistence() {

        Income income = new Income(
                1,
                new BigDecimal("1000.00"),
                "Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );

        income.setStatus(TransactionStatus.PENDING);

        repository.add(income);

        Transaction result = repository.findById(1).orElseThrow();

        assertEquals(
                TransactionStatus.PENDING,
                result.getStatus()
        );
    }
}