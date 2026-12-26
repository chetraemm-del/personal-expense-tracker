package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.FakeCategoryRepository;
import com.expensetracker.FakeTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceValidationTest {

    private FakeTransactionRepository transactionRepository;
    private FakeCategoryRepository categoryRepository;
    private TransactionService transactionService;

    private Category incomeCategory;
    private Category expenseCategory;

    @BeforeEach
    void setUp() {
        transactionRepository = new FakeTransactionRepository();

        incomeCategory = new Category(
                1, "Salary", TransactionType.INCOME
        );

        expenseCategory = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        categoryRepository = new FakeCategoryRepository(
                incomeCategory,
                expenseCategory
        );

        transactionService = new TransactionService(
                transactionRepository,
                categoryRepository
        );
    }

    private Income createValidIncome() {
        return new Income(
                1,
                new BigDecimal("1000.00"),
                "Monthly Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );
    }

    private Expense createValidExpense() {
        return new Expense(
                2,
                new BigDecimal("100.00"),
                "Lunch",
                LocalDate.of(2026, 12, 2),
                expenseCategory
        );
    }

    // ==========================================
    // 1. Transaction Validation Tests
    // ==========================================

    @Test
    void testAddNullTransaction() {
        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(null)
        );
    }

    @Test
    void testAddTransactionWithZeroAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    Income income = createValidIncome();
                    income.setAmount(BigDecimal.ZERO);
                    transactionService.addTransaction(income);
                }
        );
    }

    @Test
    void testAddTransactionWithNegativeAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    Income income = createValidIncome();
                    income.setAmount(new BigDecimal("-100.00"));
                    transactionService.addTransaction(income);
                }
        );
    }

    @Test
    void testAddTransactionWithEmptyDescription() {
        Income income = createValidIncome();
        income.setDescription("");

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(income)
        );
    }

    @Test
    void testAddTransactionWithBlankDescription() {
        Income income = createValidIncome();
        income.setDescription("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(income)
        );
    }

    @Test
    void testAddTransactionWithNullDescription() {
        Income income = createValidIncome();
        income.setDescription(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(income)
        );
    }

    @Test
    void testAddTransactionWithNullCategory() {
        Income income = createValidIncome();
        income.setCategory(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(income)
        );
    }

    @Test
    void testAddTransactionWithNonExistingCategory() {
        Category unknownCategory = new Category(
                99, "Unknown", TransactionType.INCOME
        );

        Income income = new Income(
                3,
                new BigDecimal("500.00"),
                "Extra Income",
                LocalDate.of(2026, 12, 3),
                unknownCategory
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(income)
        );
    }

    @Test
    void testAddTransactionWithMismatchedCategoryType() {
        // Income cannot use an EXPENSE category.
        Income income = new Income(
                4,
                new BigDecimal("500.00"),
                "Wrong Category",
                LocalDate.of(2026, 12, 4),
                expenseCategory
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(income)
        );
    }

    // ==========================================
    // 2. Duplicate Transaction ID
    // ==========================================

    @Test
    void testAddDuplicateTransactionId() {
        Income firstIncome = createValidIncome();

        transactionService.addTransaction(firstIncome);

        Income duplicateIncome = new Income(
                1,
                new BigDecimal("500.00"),
                "Another Income",
                LocalDate.of(2026, 12, 5),
                incomeCategory
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.addTransaction(duplicateIncome)
        );
    }

    // ==========================================
    // 3. Update / Delete Validation
    // ==========================================

    @Test
    void testUpdateNonExistingTransaction() {
        Income income = createValidIncome();

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.updateTransaction(income)
        );
    }

    @Test
    void testDeleteNonExistingTransaction() {
        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.deleteTransaction(999)
        );
    }

    // ==========================================
    // 4. Date and Month Validation
    // ==========================================

    @Test
    void testMonthlyReportWithInvalidMonth() {
        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getMonthlyIncome(13, 2026)
        );
    }

    @Test
    void testMonthlyReportWithInvalidYear() {
        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.getMonthlyIncome(12, 0)
        );
    }

    @Test
    void testDateRangeWithNullStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.filterByDateRange(
                        null,
                        LocalDate.of(2026, 12, 31)
                )
        );
    }

    @Test
    void testDateRangeWithNullEndDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.filterByDateRange(
                        LocalDate.of(2026, 12, 1),
                        null
                )
        );
    }

    @Test
    void testDateRangeWithStartDateAfterEndDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.filterByDateRange(
                        LocalDate.of(2026, 12, 31),
                        LocalDate.of(2026, 12, 1)
                )
        );
    }
}