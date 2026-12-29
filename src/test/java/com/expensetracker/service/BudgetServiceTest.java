
package com.expensetracker.service;

import com.expensetracker.FakeCategoryRepository;
import com.expensetracker.FakeTransactionRepository;
import com.expensetracker.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BudgetServiceTest {

    private BudgetService budgetService;

    private FakeBudgetRepository budgetRepository;
    private FakeCategoryRepository categoryRepository;
    private FakeTransactionRepository transactionRepository;

    private Category foodCategory;
    private Category salaryCategory;

    @BeforeEach
    void setUp() {

        foodCategory = new Category(
                1, "Food", TransactionType.EXPENSE
        );

        salaryCategory = new Category(
                2, "Salary", TransactionType.INCOME
        );

        categoryRepository = new FakeCategoryRepository(
                foodCategory,
                salaryCategory
        );

        transactionRepository = new FakeTransactionRepository();

        budgetRepository = new FakeBudgetRepository();

        budgetService = new BudgetService(
                transactionRepository,
                categoryRepository,
                budgetRepository
        );
    }

    private Budget createSampleBudget() {
        return new Budget(
                1,
                foodCategory,
                new BigDecimal("500.00"),
                12,
                2026
        );
    }

    private Expense createExpense(
            int id,
            BigDecimal amount,
            Category category,
            LocalDate date,
            TransactionStatus status
    ) {
        Expense expense = new Expense(
                id,
                amount,
                "Test expense",
                date,
                category
        );

        expense.setStatus(status);

        return expense;
    }

    // ==========================================
    // Create Budget Tests
    // ==========================================

    @Test
    void testCreateBudget() {

        Budget budget = createSampleBudget();

        budgetService.createBudget(budget);

        Budget saved = budgetRepository
                .findById(1)
                .orElseThrow();

        assertEquals(1, saved.getBudgetId());
        assertEquals(
                new BigDecimal("500.00"),
                saved.getAmountLimit()
        );
    }

    @Test
    void testCreateBudgetWithNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.createBudget(null)
        );
    }

    @Test
    void testCreateBudgetWithDuplicateId() {

        budgetService.createBudget(createSampleBudget());

        Budget duplicate = new Budget(
                1,
                foodCategory,
                new BigDecimal("300.00"),
                11,
                2026
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.createBudget(duplicate)
        );
    }

    @Test
    void testCreateDuplicateCategoryAndPeriod() {

        budgetService.createBudget(createSampleBudget());

        Budget duplicate = new Budget(
                2,
                foodCategory,
                new BigDecimal("300.00"),
                12,
                2026
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.createBudget(duplicate)
        );
    }

    @Test
    void testCreateBudgetWithIncomeCategory() {

        Budget budget = new Budget(
                1,
                salaryCategory,
                new BigDecimal("1000.00"),
                12,
                2026
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.createBudget(budget)
        );
    }

    // ==========================================
    // Update Budget Tests
    // ==========================================

    @Test
    void testUpdateBudget() {

        budgetService.createBudget(createSampleBudget());

        Budget updated = new Budget(
                1,
                foodCategory,
                new BigDecimal("800.00"),
                12,
                2026
        );

        budgetService.updateBudget(updated);

        Budget result = budgetRepository
                .findById(1)
                .orElseThrow();

        assertEquals(
                new BigDecimal("800.00"),
                result.getAmountLimit()
        );
    }

    @Test
    void testUpdateBudgetNotFound() {

        Budget budget = createSampleBudget();

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.updateBudget(budget)
        );
    }

    // ==========================================
    // Delete Budget Tests
    // ==========================================

    @Test
    void testDeleteBudget() {

        budgetService.createBudget(createSampleBudget());

        budgetService.deleteBudget(1);

        assertTrue(budgetRepository.findById(1).isEmpty());
    }

    @Test
    void testDeleteBudgetNotFound() {

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.deleteBudget(999)
        );
    }

    // ==========================================
    // Spending Calculation Tests
    // ==========================================

    @Test
    void testCalculateSpentAmount() {

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("100.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 5),
                        TransactionStatus.COMPLETED
                )
        );

        transactionRepository.add(
                createExpense(
                        2,
                        new BigDecimal("80.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 10),
                        TransactionStatus.COMPLETED
                )
        );

        Budget budget = createSampleBudget();

        BigDecimal spent = budgetService.calculateSpentAmount(budget);

        assertEquals(
                new BigDecimal("180.00"),
                spent
        );
    }

    @Test
    void testIgnorePendingAndCancelledExpenses() {

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("100.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 5),
                        TransactionStatus.COMPLETED
                )
        );

        transactionRepository.add(
                createExpense(
                        2,
                        new BigDecimal("50.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 10),
                        TransactionStatus.PENDING
                )
        );

        transactionRepository.add(
                createExpense(
                        3,
                        new BigDecimal("30.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 15),
                        TransactionStatus.CANCELLED
                )
        );

        assertEquals(
                new BigDecimal("100.00"),
                budgetService.calculateSpentAmount(createSampleBudget())
        );
    }

    @Test
    void testIgnoreDifferentMonth() {

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("100.00"),
                        foodCategory,
                        LocalDate.of(2026, 11, 15),
                        TransactionStatus.COMPLETED
                )
        );

        assertEquals(
                BigDecimal.ZERO,
                budgetService.calculateSpentAmount(createSampleBudget())
        );
    }

    @Test
    void testIgnoreDifferentCategory() {

        Category transport = new Category(
                3, "Transport", TransactionType.EXPENSE
        );

        categoryRepository.add(transport);

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("100.00"),
                        transport,
                        LocalDate.of(2026, 12, 15),
                        TransactionStatus.COMPLETED
                )
        );

        assertEquals(
                BigDecimal.ZERO,
                budgetService.calculateSpentAmount(createSampleBudget())
        );
    }

    // ==========================================
    // Remaining Budget Tests
    // ==========================================

    @Test
    void testGetRemainingBudget() {

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("150.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 5),
                        TransactionStatus.COMPLETED
                )
        );

        budgetService.createBudget(createSampleBudget());

        assertEquals(
                new BigDecimal("350.00"),
                budgetService.getRemainingBudget(1)
        );
    }

    // ==========================================
    // Over Budget Tests
    // ==========================================

    @Test
    void testIsOverBudget() {

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("600.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 5),
                        TransactionStatus.COMPLETED
                )
        );

        budgetService.createBudget(createSampleBudget());

        assertTrue(budgetService.isOverBudget(1));
    }

    @Test
    void testIsNotOverBudget() {

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("300.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 5),
                        TransactionStatus.COMPLETED
                )
        );

        budgetService.createBudget(createSampleBudget());

        assertFalse(budgetService.isOverBudget(1));
    }

    // ==========================================
    // Find Budgets Tests
    // ==========================================

    @Test
    void testGetBudgetsByMonth() {

        budgetService.createBudget(createSampleBudget());

        Budget another = new Budget(
                2,
                foodCategory,
                new BigDecimal("400.00"),
                11,
                2026
        );

        budgetService.createBudget(another);

        List<Budget> budgets =
                budgetService.getBudgetsByMonth(12, 2026);

        assertEquals(1, budgets.size());
        assertEquals(12, budgets.get(0).getMonth());
    }

    @Test
    void testGetBudgetsByCategory() {

        budgetService.createBudget(createSampleBudget());

        List<Budget> budgets =
                budgetService.getBudgetsByCategory(1);

        assertEquals(1, budgets.size());
        assertEquals(
                "Food",
                budgets.get(0).getCategory().getName()
        );
    }

    @Test
    void testGetOverBudgets() {

        transactionRepository.add(
                createExpense(
                        1,
                        new BigDecimal("600.00"),
                        foodCategory,
                        LocalDate.of(2026, 12, 5),
                        TransactionStatus.COMPLETED
                )
        );

        budgetService.createBudget(createSampleBudget());

        List<Budget> overBudgets =
                budgetService.getOverBudgets(12, 2026);

        assertEquals(1, overBudgets.size());
        assertTrue(overBudgets.get(0).isExceeded());
    }
}
