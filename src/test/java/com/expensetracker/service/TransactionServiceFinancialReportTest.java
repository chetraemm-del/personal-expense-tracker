package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.FakeCategoryRepository;
import com.expensetracker.FakeTransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionServiceFinancialReportTest {

    private FakeTransactionRepository transactionRepository;
    private TransactionService transactionService;
    private CategoryRepository categoryRepository;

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

    // Helper method for BigDecimal assertions
    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual)
        );
    }

    private void addTestTransactions() {

        // COMPLETED
        Income income1 = new Income(
                1, new BigDecimal("1000"), "Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );

        Expense expense1 = new Expense(
                4, new BigDecimal("300"), "Food",
                LocalDate.of(2026, 12, 4),
                expenseCategory
        );

        // PENDING
        Income income2 = new Income(
                2, new BigDecimal("500"), "Freelance",
                LocalDate.of(2026, 12, 5),
                incomeCategory
        );
        income2.setStatus(TransactionStatus.PENDING);

        Expense expense2 = new Expense(
                5, new BigDecimal("100"), "Coffee",
                LocalDate.of(2026, 12, 6),
                expenseCategory
        );
        expense2.setStatus(TransactionStatus.PENDING);

        // CANCELLED
        Income income3 = new Income(
                3, new BigDecimal("200"), "Bonus",
                LocalDate.of(2026, 12, 7),
                incomeCategory
        );
        income3.setStatus(TransactionStatus.CANCELLED);

        Expense expense3 = new Expense(
                6, new BigDecimal("50"), "Snacks",
                LocalDate.of(2026, 12, 8),
                expenseCategory
        );
        expense3.setStatus(TransactionStatus.CANCELLED);

        transactionRepository.add(income1);
        transactionRepository.add(income2);
        transactionRepository.add(income3);

        transactionRepository.add(expense1);
        transactionRepository.add(expense2);
        transactionRepository.add(expense3);
    }

    @Test
    void testTotalIncome() {

        addTestTransactions();

        BigDecimal actualIncome =
                transactionService.getTotalIncome();

        assertMoney("1000.00", actualIncome);
    }

    @Test
    void testTotalExpense() {

        addTestTransactions();

        BigDecimal actualExpense =
                transactionService.getTotalExpense();

        assertMoney("300.00", actualExpense);
    }

    @Test
    void testBalance() {

        addTestTransactions();

        BigDecimal actualBalance =
                transactionService.getBalance();

        assertMoney("700.00", actualBalance);
    }

    @Test
    void testOverallFinancialSummary() {

        addTestTransactions();

        FinancialSummary summary =
                transactionService.getOverallFinancialSummary();

        assertMoney("1000.00", summary.getTotalIncome());
        assertMoney("300.00", summary.getTotalExpense());
        assertMoney("700.00", summary.getBalance());

        assertEquals(2, summary.getTotalTransactions());
        assertEquals(1, summary.getTotalIncomeTransactions());
        assertEquals(1, summary.getTotalExpenseTransactions());
    }

    @Test
    void testMonthlyFinancialSummary() {

        addTestTransactions();

        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(12, 2026);

        assertMoney("1000.00", summary.getTotalIncome());
        assertMoney("300.00", summary.getTotalExpense());
        assertMoney("700.00", summary.getBalance());

        assertEquals(2, summary.getTotalTransactions());
        assertEquals(1, summary.getTotalIncomeTransactions());
        assertEquals(1, summary.getTotalExpenseTransactions());
    }

    @Test
    void testMonthlyFinancialSummaryWithNoTransactions() {

        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(1, 2026);

        assertMoney("0.00", summary.getTotalIncome());
        assertMoney("0.00", summary.getTotalExpense());
        assertMoney("0.00", summary.getBalance());

        assertEquals(0, summary.getTotalTransactions());
    }

    @Test
    void testMonthlyFinancialSummaryExcludesOtherMonths() {

        addTestTransactions();

        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(1, 2026);

        assertMoney("0.00", summary.getTotalIncome());
        assertMoney("0.00", summary.getTotalExpense());
        assertMoney("0.00", summary.getBalance());

        assertEquals(0, summary.getTotalTransactions());
    }

    @Test
    void testMonthlyFinancialSummaryExcludesPendingAndCancelled() {

        addTestTransactions();

        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(12, 2026);

        assertMoney("1000.00", summary.getTotalIncome());
        assertMoney("300.00", summary.getTotalExpense());

        assertEquals(2, summary.getTotalTransactions());
    }

    private void addExpandedTestTransactions() {

        addTestTransactions();

        Category freelanceCategory = new Category(
                3, "Freelance", TransactionType.INCOME
        );

        Category transportCategory = new Category(
                4, "Transportation", TransactionType.EXPENSE
        );

        categoryRepository.add(freelanceCategory);
        categoryRepository.add(transportCategory);

        // Additional completed income
        transactionRepository.add(
                new Income(
                        7, new BigDecimal("500"), "Extra Salary",
                        LocalDate.of(2026, 12, 15),
                        incomeCategory
                )
        );

        transactionRepository.add(
                new Income(
                        8, new BigDecimal("300"), "Freelance Project",
                        LocalDate.of(2026, 12, 16),
                        freelanceCategory
                )
        );

        // Additional completed expenses
        transactionRepository.add(
                new Expense(
                        9, new BigDecimal("100"), "Groceries",
                        LocalDate.of(2026, 12, 17),
                        expenseCategory
                )
        );

        transactionRepository.add(
                new Expense(
                        10, new BigDecimal("100"), "Bus Ticket",
                        LocalDate.of(2026, 12, 19),
                        transportCategory
                )
        );
    }

    @Test
    void testHighestExpense() {

        addExpandedTestTransactions();

        Transaction highest =
                transactionService.getHighestExpense().orElseThrow();

        assertMoney("300.00", highest.getAmount());
        assertEquals("Food", highest.getCategory().getName());
    }

    @Test
    void testLowestExpense() {

        addExpandedTestTransactions();

        Transaction lowest =
                transactionService.getLowestExpense().orElseThrow();

        assertMoney("100.00", lowest.getAmount());
        assertEquals("Food", lowest.getCategory().getName());
    }

    @Test
    void testHighestIncome() {

        addExpandedTestTransactions();

        Transaction highest =
                transactionService.getHighestIncome().orElseThrow();

        assertMoney("1000.00", highest.getAmount());
        assertEquals("Salary", highest.getCategory().getName());
    }

    @Test
    void testLowestIncome() {

        addExpandedTestTransactions();

        Transaction lowest =
                transactionService.getLowestIncome().orElseThrow();

        assertMoney("300.00", lowest.getAmount());
        assertEquals("Freelance", lowest.getCategory().getName());
    }

    @Test
    void testExpenseByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> expenses =
                transactionService.getExpenseByCategory();

        assertMoney("400.00", expenses.get("Food"));
        assertMoney("100.00", expenses.get("Transportation"));

        assertEquals(2, expenses.size());
    }

    @Test
    void testIncomeByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> incomes =
                transactionService.getIncomeByCategory();

        assertMoney("1500.00", incomes.get("Salary"));
        assertMoney("300.00", incomes.get("Freelance"));

        assertEquals(2, incomes.size());
    }

    @Test
    void testAverageExpenseByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> averages =
                transactionService.getAverageExpenseByCategory();

        assertMoney("200.00", averages.get("Food"));
        assertMoney("100.00", averages.get("Transportation"));

        assertEquals(2, averages.size());
    }

    @Test
    void testAverageIncomeByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> averages =
                transactionService.getAverageIncomeByCategory();

        assertMoney("750.00", averages.get("Salary"));
        assertMoney("300.00", averages.get("Freelance"));

        assertEquals(2, averages.size());
    }

    @Test
    void testTopSpendingCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService.getTopSpendingCategory().orElseThrow();

        assertEquals("Food", result.getKey());
        assertMoney("400.00", result.getValue());
    }

    @Test
    void testLowestSpendingCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService.getLowestSpendingCategory().orElseThrow();

        assertEquals("Transportation", result.getKey());
        assertMoney("100.00", result.getValue());
    }

    @Test
    void testTopIncomeCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService.getTopIncomeCategory().orElseThrow();

        assertEquals("Salary", result.getKey());
        assertMoney("1500.00", result.getValue());
    }

    @Test
    void testLowestIncomeCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService.getLowestIncomeCategory().orElseThrow();

        assertEquals("Freelance", result.getKey());
        assertMoney("300.00", result.getValue());
    }

    @Test
    void testMonthlyTopSpendingCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService
                        .getMonthlyTopSpendingCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Food", result.getKey());
        assertMoney("400.00", result.getValue());
    }

    @Test
    void testMonthlyLowestSpendingCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService
                        .getMonthlyLowestSpendingCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Transportation", result.getKey());
        assertMoney("100.00", result.getValue());
    }

    @Test
    void testMonthlyTopIncomeCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService
                        .getMonthlyTopIncomeCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Salary", result.getKey());
        assertMoney("1500.00", result.getValue());
    }

    @Test
    void testMonthlyLowestIncomeCategory() {

        addExpandedTestTransactions();

        Map.Entry<String, BigDecimal> result =
                transactionService
                        .getMonthlyLowestIncomeCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Freelance", result.getKey());
        assertMoney("300.00", result.getValue());
    }

    @Test
    void testMonthlyExpenseByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> result =
                transactionService.getMonthlyExpenseByCategory(12, 2026);

        assertMoney("400.00", result.get("Food"));
        assertMoney("100.00", result.get("Transportation"));

        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyIncomeByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> result =
                transactionService.getMonthlyIncomeByCategory(12, 2026);

        assertMoney("1500.00", result.get("Salary"));
        assertMoney("300.00", result.get("Freelance"));

        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyAverageExpenseByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> result =
                transactionService.getMonthlyAverageExpenseByCategory(12, 2026);

        assertMoney("200.00", result.get("Food"));
        assertMoney("100.00", result.get("Transportation"));

        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyAverageIncomeByCategory() {

        addExpandedTestTransactions();

        Map<String, BigDecimal> result =
                transactionService.getMonthlyAverageIncomeByCategory(12, 2026);

        assertMoney("750.00", result.get("Salary"));
        assertMoney("300.00", result.get("Freelance"));

        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyExpenseCountByCategory() {

        addExpandedTestTransactions();

        Map<String, Long> result =
                transactionService.getMonthlyExpenseCountByCategory(12, 2026);

        assertEquals(2L, result.get("Food"));
        assertEquals(1L, result.get("Transportation"));

        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyIncomeCountByCategory() {

        addExpandedTestTransactions();

        Map<String, Long> result =
                transactionService.getMonthlyIncomeCountByCategory(12, 2026);

        assertEquals(2L, result.get("Salary"));
        assertEquals(1L, result.get("Freelance"));

        assertEquals(2, result.size());
    }

    @Test
    void testTransactionCountByStatus() {

        addExpandedTestTransactions();

        Map<TransactionStatus, Long> result =
                transactionService.getTransactionCountByStatus();

        assertEquals(6L, result.get(TransactionStatus.COMPLETED));
        assertEquals(2L, result.get(TransactionStatus.PENDING));
        assertEquals(2L, result.get(TransactionStatus.CANCELLED));

        assertEquals(3, result.size());
    }

    @Test
    void testTransactionAmountByStatus() {

        addExpandedTestTransactions();

        Map<TransactionStatus, BigDecimal> result =
                transactionService.getTransactionAmountByStatus();

        assertMoney("2300.00", result.get(TransactionStatus.COMPLETED));
        assertMoney("600.00", result.get(TransactionStatus.PENDING));
        assertMoney("250.00", result.get(TransactionStatus.CANCELLED));

        assertEquals(3, result.size());
    }

    @Test
    void testMonthlyTransactionCountByStatus() {

        addExpandedTestTransactions();

        Map<TransactionStatus, Long> result =
                transactionService.getMonthlyTransactionCountByStatus(12, 2026);

        assertEquals(6L, result.get(TransactionStatus.COMPLETED));
        assertEquals(2L, result.get(TransactionStatus.PENDING));
        assertEquals(2L, result.get(TransactionStatus.CANCELLED));

        assertEquals(3, result.size());
    }

    @Test
    void testMonthlyTransactionAmountByStatus() {

        addExpandedTestTransactions();

        Map<TransactionStatus, BigDecimal> result =
                transactionService.getMonthlyTransactionAmountByStatus(12, 2026);

        assertMoney("2300.00", result.get(TransactionStatus.COMPLETED));
        assertMoney("600.00", result.get(TransactionStatus.PENDING));
        assertMoney("250.00", result.get(TransactionStatus.CANCELLED));

        assertEquals(3, result.size());
    }
}