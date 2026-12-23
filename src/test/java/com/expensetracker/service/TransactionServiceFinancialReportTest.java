package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.FakeCategoryRepository;
import com.expensetracker.FakeTransactionRepository;
import com.expensetracker.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.Map;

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
    private void addTestTransactions() {

        // COMPLETED
        Income income1 = new Income(
                1, 1000, "Salary",
                LocalDate.of(2026, 12, 1),
                incomeCategory
        );

        Expense expense1 = new Expense(
                4, 300, "Food",
                LocalDate.of(2026, 12, 4),
                expenseCategory
        );

        // PENDING
        Income income2 = new Income(
                2, 500, "Freelance",
                LocalDate.of(2026, 12, 5),
                incomeCategory
        );
        income2.setStatus(TransactionStatus.PENDING);

        Expense expense2 = new Expense(
                5, 100, "Coffee",
                LocalDate.of(2026, 12, 6),
                expenseCategory
        );
        expense2.setStatus(TransactionStatus.PENDING);

        // CANCELLED
        Income income3 = new Income(
                3, 200, "Bonus",
                LocalDate.of(2026, 12, 7),
                incomeCategory
        );
        income3.setStatus(TransactionStatus.CANCELLED);

        Expense expense3 = new Expense(
                6, 50, "Snacks",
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

        // Arrange
        addTestTransactions();

        // Act
        double actualIncome = transactionService.getTotalIncome();

        // Assert
        assertEquals(1000.0, actualIncome, 0.001);
    }
    @Test
    void testTotalExpense() {

        // Arrange
        addTestTransactions();

        // Act
        double actualExpense = transactionService.getTotalExpense();

        // Assert
        assertEquals(300.0, actualExpense, 0.001);
    }
    @Test
    void testBalance() {

        // Arrange
        addTestTransactions();

        // Act
        double actualBalance = transactionService.getBalance();

        // Assert
        assertEquals(700.0, actualBalance, 0.001);
    }
    @Test
    void testOverallFinancialSummary() {

        // Arrange
        addTestTransactions();

        // Act
        FinancialSummary summary =
                transactionService.getOverallFinancialSummary();

        // Assert
        assertEquals(1000.0, summary.getTotalIncome(), 0.001);
        assertEquals(300.0, summary.getTotalExpense(), 0.001);
        assertEquals(700.0, summary.getBalance(), 0.001);

        assertEquals(2, summary.getTotalTransactions());
        assertEquals(1, summary.getTotalIncomeTransactions());
        assertEquals(1, summary.getTotalExpenseTransactions());
    }

    @Test
    void testMonthlyFinancialSummary() {
        addTestTransactions();

        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(12, 2026);

        assertEquals(1000.0, summary.getTotalIncome(), 0.001);
        assertEquals(300.0, summary.getTotalExpense(), 0.001);
        assertEquals(700.0, summary.getBalance(), 0.001);

        assertEquals(2, summary.getTotalTransactions());
        assertEquals(1, summary.getTotalIncomeTransactions());
        assertEquals(1, summary.getTotalExpenseTransactions());
    }

    @Test
    void testMonthlyFinancialSummaryWithNoTransactions() {
        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(1, 2026);

        assertEquals(0.0, summary.getTotalIncome(), 0.001);
        assertEquals(0.0, summary.getTotalExpense(), 0.001);
        assertEquals(0.0, summary.getBalance(), 0.001);
        assertEquals(0, summary.getTotalTransactions());
    }

    @Test
    void testMonthlyFinancialSummaryExcludesOtherMonths() {
        addTestTransactions();

        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(1, 2026);

        assertEquals(0.0, summary.getTotalIncome(), 0.001);
        assertEquals(0.0, summary.getTotalExpense(), 0.001);
        assertEquals(0.0, summary.getBalance(), 0.001);
        assertEquals(0, summary.getTotalTransactions());
    }

    @Test
    void testMonthlyFinancialSummaryExcludesPendingAndCancelled() {
        addTestTransactions();

        FinancialSummary summary =
                transactionService.getMonthlyFinancialSummary(12, 2026);

        assertEquals(1000.0, summary.getTotalIncome(), 0.001);
        assertEquals(300.0, summary.getTotalExpense(), 0.001);
        assertEquals(2, summary.getTotalTransactions());
    }

    @Test
    void testHighestExpense() {
        addExpandedTestTransactions();

        Transaction highest = transactionService.getHighestExpense()
                .orElseThrow();

        assertEquals(300.0, highest.getAmount(), 0.001);
        assertEquals("Food", highest.getCategory().getName());
    }

    @Test
    void testLowestExpense() {
        addExpandedTestTransactions();

        Transaction lowest = transactionService.getLowestExpense()
                .orElseThrow();

        assertEquals(100.0, lowest.getAmount(), 0.001);
        assertEquals("Food", lowest.getCategory().getName());
    }

    @Test
    void testHighestIncome() {
        addExpandedTestTransactions();

        Transaction highest = transactionService.getHighestIncome()
                .orElseThrow();

        assertEquals(1000.0, highest.getAmount(), 0.001);
        assertEquals("Salary", highest.getCategory().getName());
    }

    @Test
    void testLowestIncome() {
        addExpandedTestTransactions();

        Transaction lowest = transactionService.getLowestIncome()
                .orElseThrow();

        assertEquals(300.0, lowest.getAmount(), 0.001);
        assertEquals("Freelance", lowest.getCategory().getName());
    }

    @Test
    void testExpenseByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> expenses =
                transactionService.getExpenseByCategory();

        assertEquals(400.0, expenses.get("Food"), 0.001);
        assertEquals(100.0, expenses.get("Transportation"), 0.001);
        assertEquals(2, expenses.size());
    }

    @Test
    void testIncomeByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> incomes =
                transactionService.getIncomeByCategory();

        assertEquals(1500.0, incomes.get("Salary"), 0.001);
        assertEquals(300.0, incomes.get("Freelance"), 0.001);
        assertEquals(2, incomes.size());
    }

    @Test
    void testAverageExpenseByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> averages =
                transactionService.getAverageExpenseByCategory();

        assertEquals(200.0, averages.get("Food"), 0.001);
        assertEquals(100.0, averages.get("Transportation"), 0.001);
        assertEquals(2, averages.size());
    }

    @Test
    void testAverageIncomeByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> averages =
                transactionService.getAverageIncomeByCategory();

        assertEquals(750.0, averages.get("Salary"), 0.001);
        assertEquals(300.0, averages.get("Freelance"), 0.001);
        assertEquals(2, averages.size());
    }
    private void addExpandedTestTransactions() {
        addTestTransactions();

        Category freelanceCategory =
                new Category(3, "Freelance", TransactionType.INCOME);

        Category transportCategory =
                new Category(4, "Transportation", TransactionType.EXPENSE);

        categoryRepository.add(freelanceCategory);
        categoryRepository.add(transportCategory);

        // Additional completed income
        transactionRepository.add(
                new Income(7, 500, "Extra Salary",
                        LocalDate.of(2026, 12, 15), incomeCategory)
        );

        transactionRepository.add(
                new Income(8, 300, "Freelance Project",
                        LocalDate.of(2026, 12, 16), freelanceCategory)
        );

        // Additional completed expenses
        transactionRepository.add(
                new Expense(9, 100, "Groceries",
                        LocalDate.of(2026, 12, 17), expenseCategory)
        );

        transactionRepository.add(
                new Expense(10, 100, "Bus Ticket",
                        LocalDate.of(2026, 12, 19), transportCategory)
        );
    }

    @Test
    void testTopSpendingCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getTopSpendingCategory().orElseThrow();

        assertEquals("Food", result.getKey());
        assertEquals(400.0, result.getValue(), 0.001);
    }

    @Test
    void testLowestSpendingCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getLowestSpendingCategory().orElseThrow();

        assertEquals("Transportation", result.getKey());
        assertEquals(100.0, result.getValue(), 0.001);
    }

    @Test
    void testTopIncomeCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getTopIncomeCategory().orElseThrow();

        assertEquals("Salary", result.getKey());
        assertEquals(1500.0, result.getValue(), 0.001);
    }

    @Test
    void testLowestIncomeCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getLowestIncomeCategory().orElseThrow();

        assertEquals("Freelance", result.getKey());
        assertEquals(300.0, result.getValue(), 0.001);
    }

    @Test
    void testMonthlyTopSpendingCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getMonthlyTopSpendingCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Food", result.getKey());
        assertEquals(400.0, result.getValue(), 0.001);
    }

    @Test
    void testMonthlyLowestSpendingCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getMonthlyLowestSpendingCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Transportation", result.getKey());
        assertEquals(100.0, result.getValue(), 0.001);
    }

    @Test
    void testMonthlyTopIncomeCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getMonthlyTopIncomeCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Salary", result.getKey());
        assertEquals(1500.0, result.getValue(), 0.001);
    }

    @Test
    void testMonthlyLowestIncomeCategory() {
        addExpandedTestTransactions();

        Map.Entry<String, Double> result =
                transactionService.getMonthlyLowestIncomeCategory(12, 2026)
                        .orElseThrow();

        assertEquals("Freelance", result.getKey());
        assertEquals(300.0, result.getValue(), 0.001);
    }

    @Test
    void testMonthlyExpenseByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> result =
                transactionService.getMonthlyExpenseByCategory(12, 2026);

        assertEquals(400.0, result.get("Food"), 0.001);
        assertEquals(100.0, result.get("Transportation"), 0.001);
        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyIncomeByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> result =
                transactionService.getMonthlyIncomeByCategory(12, 2026);

        assertEquals(1500.0, result.get("Salary"), 0.001);
        assertEquals(300.0, result.get("Freelance"), 0.001);
        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyAverageExpenseByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> result =
                transactionService.getMonthlyAverageExpenseByCategory(12, 2026);

        assertEquals(200.0, result.get("Food"), 0.001);
        assertEquals(100.0, result.get("Transportation"), 0.001);
        assertEquals(2, result.size());
    }

    @Test
    void testMonthlyAverageIncomeByCategory() {
        addExpandedTestTransactions();

        Map<String, Double> result =
                transactionService.getMonthlyAverageIncomeByCategory(12, 2026);

        assertEquals(750.0, result.get("Salary"), 0.001);
        assertEquals(300.0, result.get("Freelance"), 0.001);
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

        Map<TransactionStatus, Double> result =
                transactionService.getTransactionAmountByStatus();

        assertEquals(2300.0, result.get(TransactionStatus.COMPLETED), 0.001);
        assertEquals(600.0, result.get(TransactionStatus.PENDING), 0.001);
        assertEquals(250.0, result.get(TransactionStatus.CANCELLED), 0.001);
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

        Map<TransactionStatus, Double> result =
                transactionService.getMonthlyTransactionAmountByStatus(12, 2026);

        assertEquals(2300.0, result.get(TransactionStatus.COMPLETED), 0.001);
        assertEquals(600.0, result.get(TransactionStatus.PENDING), 0.001);
        assertEquals(250.0, result.get(TransactionStatus.CANCELLED), 0.001);
        assertEquals(3, result.size());
    }

}
