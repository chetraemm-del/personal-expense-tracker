package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    // ==========================================
    // Constructor
    // ==========================================

    public TransactionService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository
    ) {
        this.transactionRepository = Objects.requireNonNull(
                transactionRepository,
                "TransactionRepository cannot be null."
        );

        this.categoryRepository = Objects.requireNonNull(
                categoryRepository,
                "CategoryRepository cannot be null."
        );
    }

    // ==========================================
    // 1. Validation
    // ==========================================

    private void validateTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException(
                    "Transaction cannot be null."
            );
        }

        if (transaction.getAmount() == null
                || transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero."
            );
        }

        if (transaction.getDescription() == null
                || transaction.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Transaction description cannot be empty."
            );
        }

        if (transaction.getDate() == null) {
            throw new IllegalArgumentException(
                    "Transaction date cannot be null."
            );
        }

        if (transaction.getType() == null) {
            throw new IllegalArgumentException(
                    "Transaction type cannot be null."
            );
        }

        if (transaction.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Transaction status cannot be null."
            );
        }

        if (transaction.getCategory() == null) {
            throw new IllegalArgumentException(
                    "Transaction category cannot be null."
            );
        }

        Category existingCategory = categoryRepository
                .findById(transaction.getCategory().getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found."
                ));

        if (transaction.getType() != existingCategory.getType()) {
            throw new IllegalArgumentException(
                    "Transaction type does not match category type."
            );
        }
    }

    private void validateTransactionId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Transaction ID must be greater than 0."
            );
        }
    }

    private void validateMonthAndYear(int month, int year) {

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException(
                    "Month must be between 1 and 12."
            );
        }

        if (year <= 0) {
            throw new IllegalArgumentException(
                    "Year must be greater than 0."
            );
        }
    }

    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate == null) {
            throw new IllegalArgumentException(
                    "Start date cannot be null."
            );
        }

        if (endDate == null) {
            throw new IllegalArgumentException(
                    "End date cannot be null."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }
    }

    // ==========================================
    // 2. Transaction CRUD
    // ==========================================

    public void addTransaction(Transaction transaction) {

        validateTransaction(transaction);
        validateTransactionId(transaction.getId());

        if (transactionRepository.findById(transaction.getId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Duplicate transaction ID"
            );
        }

        transactionRepository.add(transaction);
    }

    public void updateTransaction(Transaction transaction) {

        validateTransaction(transaction);
        validateTransactionId(transaction.getId());

        if (transactionRepository.findById(transaction.getId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "Transaction not found."
            );
        }

        transactionRepository.update(transaction);
    }

    public void deleteTransaction(int id) {

        validateTransactionId(id);

        if (transactionRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException(
                    "Transaction not found."
            );
        }

        transactionRepository.deleteById(id);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Optional<Transaction> getTransactionById(int id) {

        validateTransactionId(id);

        return transactionRepository.findById(id);
    }

    // ==========================================
    // 3. Filtering
    // ==========================================

    public List<Transaction> filterByType(TransactionType type) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Transaction type cannot be null."
            );
        }

        return transactionRepository.findAll()
                .stream()
                .filter(transaction -> transaction.getType() == type)
                .toList();
    }

    public List<Transaction> filterByCategory(int categoryId) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than 0."
            );
        }

        return transactionRepository.findAll()
                .stream()
                .filter(transaction ->
                        transaction.getCategory() != null
                                && transaction.getCategory().getCategoryId() == categoryId
                )
                .toList();
    }

    public List<Transaction> filterByDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {

        validateDateRange(startDate, endDate);

        return transactionRepository.findAll()
                .stream()
                .filter(transaction ->
                        !transaction.getDate().isBefore(startDate)
                                && !transaction.getDate().isAfter(endDate)
                )
                .toList();
    }

    // ==========================================
    // 4. Sorting
    // ==========================================

    public List<Transaction> sortByAmountAscending() {

        return transactionRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Transaction::getAmount))
                .toList();
    }

    public List<Transaction> sortByAmountDescending() {

        return transactionRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(Transaction::getAmount)
                                .reversed()
                )
                .toList();
    }

    public List<Transaction> sortByDateAscending() {

        return transactionRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Transaction::getDate))
                .toList();
    }

    public List<Transaction> sortByDateDescending() {

        return transactionRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(Transaction::getDate)
                                .reversed()
                )
                .toList();
    }

    public List<Transaction> sortByDescriptionAscending() {

        return transactionRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Transaction::getDescription))
                .toList();
    }

    public List<Transaction> sortByDescriptionDescending() {

        return transactionRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(Transaction::getDescription)
                                .reversed()
                )
                .toList();
    }

    // ==========================================
    // 5. Overall Financial Calculations
    // ==========================================

    public BigDecimal getTotalIncome() {
        return calculateTotalByType(TransactionType.INCOME);
    }

    public BigDecimal getTotalExpense() {
        return calculateTotalByType(TransactionType.EXPENSE);
    }

    public BigDecimal getBalance() {
        return getTotalIncome().subtract(getTotalExpense());
    }

    // ==========================================
    // 6. Monthly Financial Calculations
    // ==========================================

    public BigDecimal getMonthlyIncome(int month, int year) {

        return calculateMonthlyTotalByType(
                TransactionType.INCOME,
                month,
                year
        );
    }

    public BigDecimal getMonthlyExpense(int month, int year) {

        return calculateMonthlyTotalByType(
                TransactionType.EXPENSE,
                month,
                year
        );
    }

    public BigDecimal getMonthlyBalance(int month, int year) {

        return getMonthlyIncome(month, year)
                .subtract(getMonthlyExpense(month, year));
    }

    // ==========================================
    // 7. Highest / Lowest Transactions
    // ==========================================

    public Optional<Transaction> getHighestExpense() {

        return extremeTransaction(
                TransactionType.EXPENSE,
                Comparator.comparing(Transaction::getAmount)
        );
    }

    public Optional<Transaction> getLowestExpense() {

        return extremeTransaction(
                TransactionType.EXPENSE,
                Comparator.comparing(Transaction::getAmount).reversed()
        );
    }

    public Optional<Transaction> getHighestIncome() {

        return extremeTransaction(
                TransactionType.INCOME,
                Comparator.comparing(Transaction::getAmount)
        );
    }

    public Optional<Transaction> getLowestIncome() {

        return extremeTransaction(
                TransactionType.INCOME,
                Comparator.comparing(Transaction::getAmount).reversed()
        );
    }

    // ==========================================
    // 8. Category Financial Statistics
    // ==========================================

    public Map<String, BigDecimal> getExpenseByCategory() {

        return calculateTotalByCategory(
                TransactionType.EXPENSE,
                null,
                null
        );
    }

    public Map<String, BigDecimal> getIncomeByCategory() {

        return calculateTotalByCategory(
                TransactionType.INCOME,
                null,
                null
        );
    }

    public Map<String, BigDecimal> getAverageExpenseByCategory() {

        return calculateAverageByCategory(
                TransactionType.EXPENSE,
                null,
                null
        );
    }

    public Map<String, BigDecimal> getAverageIncomeByCategory() {

        return calculateAverageByCategory(
                TransactionType.INCOME,
                null,
                null
        );
    }

    public Map<String, Long> getExpenseCountByCategory() {

        return calculateCountByCategory(
                TransactionType.EXPENSE,
                null,
                null
        );
    }

    public Map<String, Long> getIncomeCountByCategory() {

        return calculateCountByCategory(
                TransactionType.INCOME,
                null,
                null
        );
    }

    // ==========================================
    // 9. Top / Lowest Categories
    // ==========================================

    public Optional<Map.Entry<String, BigDecimal>> getTopSpendingCategory() {

        return getExpenseByCategory()
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<String, BigDecimal>> getLowestSpendingCategory() {

        return getExpenseByCategory()
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<String, BigDecimal>> getTopIncomeCategory() {

        return getIncomeByCategory()
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<String, BigDecimal>> getLowestIncomeCategory() {

        return getIncomeByCategory()
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }

    // ==========================================
    // 10. Monthly Category Statistics
    // ==========================================

    public Map<String, BigDecimal> getMonthlyExpenseByCategory(
            int month,
            int year
    ) {

        return calculateTotalByCategory(
                TransactionType.EXPENSE,
                month,
                year
        );
    }

    public Map<String, BigDecimal> getMonthlyIncomeByCategory(
            int month,
            int year
    ) {

        return calculateTotalByCategory(
                TransactionType.INCOME,
                month,
                year
        );
    }

    public Map<String, BigDecimal> getMonthlyAverageExpenseByCategory(
            int month,
            int year
    ) {

        return calculateAverageByCategory(
                TransactionType.EXPENSE,
                month,
                year
        );
    }

    public Map<String, BigDecimal> getMonthlyAverageIncomeByCategory(
            int month,
            int year
    ) {

        return calculateAverageByCategory(
                TransactionType.INCOME,
                month,
                year
        );
    }

    public Map<String, Long> getMonthlyExpenseCountByCategory(
            int month,
            int year
    ) {

        return calculateCountByCategory(
                TransactionType.EXPENSE,
                month,
                year
        );
    }

    public Map<String, Long> getMonthlyIncomeCountByCategory(
            int month,
            int year
    ) {

        return calculateCountByCategory(
                TransactionType.INCOME,
                month,
                year
        );
    }

    // ==========================================
    // 11. Monthly Top / Lowest Categories
    // ==========================================

    public Optional<Map.Entry<String, BigDecimal>> getMonthlyTopSpendingCategory(
            int month,
            int year
    ) {

        return getMonthlyExpenseByCategory(month, year)
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<String, BigDecimal>> getMonthlyLowestSpendingCategory(
            int month,
            int year
    ) {

        return getMonthlyExpenseByCategory(month, year)
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<String, BigDecimal>> getMonthlyTopIncomeCategory(
            int month,
            int year
    ) {

        return getMonthlyIncomeByCategory(month, year)
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }

    public Optional<Map.Entry<String, BigDecimal>> getMonthlyLowestIncomeCategory(
            int month,
            int year
    ) {

        return getMonthlyIncomeByCategory(month, year)
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }

    // ==========================================
    // 12. Financial Summary
    // ==========================================

    public FinancialSummary getMonthlyFinancialSummary(
            int month,
            int year
    ) {

        validateMonthAndYear(month, year);

        List<Transaction> transactions = completedTransactionsStream()
                .filter(matchesMonthAndYear(month, year))
                .toList();

        return calculateFinancialSummary(transactions);
    }

    public FinancialSummary getOverallFinancialSummary() {

        List<Transaction> transactions =
                completedTransactionsStream().toList();

        return calculateFinancialSummary(transactions);
    }

    public FinancialSummary getFinancialSummaryByDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {

        validateDateRange(startDate, endDate);

        List<Transaction> transactions = completedTransactionsStream()
                .filter(transaction ->
                        !transaction.getDate().isBefore(startDate)
                                && !transaction.getDate().isAfter(endDate)
                )
                .toList();

        return calculateFinancialSummary(transactions);
    }

    // ==========================================
    // 13. Transaction Status Statistics
    // ==========================================

    public Map<TransactionStatus, Long> getTransactionCountByStatus() {

        return transactionRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.counting()
                ));
    }

    public Map<TransactionStatus, BigDecimal> getTransactionAmountByStatus() {

        return transactionRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add
                        )
                ));
    }

    public Map<TransactionStatus, Long> getMonthlyTransactionCountByStatus(
            int month,
            int year
    ) {

        validateMonthAndYear(month, year);

        return transactionRepository.findAll()
                .stream()
                .filter(matchesMonthAndYear(month, year))
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.counting()
                ));
    }

    public Map<TransactionStatus, BigDecimal> getMonthlyTransactionAmountByStatus(
            int month,
            int year
    ) {

        validateMonthAndYear(month, year);

        return transactionRepository.findAll()
                .stream()
                .filter(matchesMonthAndYear(month, year))
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add
                        )
                ));
    }

    // ==========================================
    // 14. Common Helper Methods
    // ==========================================

    private boolean isCompleted(Transaction transaction) {

        return transaction.getStatus() == TransactionStatus.COMPLETED;
    }

    private Predicate<Transaction> matchesMonthAndYear(
            int month,
            int year
    ) {

        return transaction ->
                transaction.getDate().getMonthValue() == month
                        && transaction.getDate().getYear() == year;
    }

    private Stream<Transaction> completedTransactionsStream() {

        return transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted);
    }

    // ==========================================
    // 15. Extreme Transaction Helper
    // ==========================================

    private Optional<Transaction> extremeTransaction(
            TransactionType type,
            Comparator<Transaction> comparator
    ) {

        return completedTransactionsStream()
                .filter(transaction -> transaction.getType() == type)
                .max(comparator);
    }

    // ==========================================
    // 16. Total Calculations
    // ==========================================

    private BigDecimal calculateTotalByType(TransactionType type) {

        return completedTransactionsStream()
                .filter(transaction -> transaction.getType() == type)
                .map(Transaction::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    private BigDecimal calculateMonthlyTotalByType(
            TransactionType type,
            int month,
            int year
    ) {

        validateMonthAndYear(month, year);

        return completedTransactionsStream()
                .filter(transaction -> transaction.getType() == type)
                .filter(matchesMonthAndYear(month, year))
                .map(Transaction::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    // ==========================================
    // 17. Financial Summary Helper
    // ==========================================

    private FinancialSummary calculateFinancialSummary(
            List<Transaction> transactions
    ) {

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        long totalIncomeTransactions = 0;
        long totalExpenseTransactions = 0;

        for (Transaction transaction : transactions) {

            BigDecimal amount = transaction.getAmount();

            if (transaction.getType() == TransactionType.INCOME) {

                totalIncome = totalIncome.add(amount);
                totalIncomeTransactions++;

            } else if (transaction.getType() == TransactionType.EXPENSE) {

                totalExpense = totalExpense.add(amount);
                totalExpenseTransactions++;
            }
        }

        return new FinancialSummary(
                totalIncome,
                totalExpense,
                transactions.size(),
                totalIncomeTransactions,
                totalExpenseTransactions
        );
    }

    // ==========================================
    // 18. Category Filtering Helper
    // ==========================================

    private Stream<Transaction> filteredCategoryStream(
            TransactionType type,
            Integer month,
            Integer year
    ) {

        if ((month == null) != (year == null)) {
            throw new IllegalArgumentException(
                    "Month and year must either both be provided or both be null."
            );
        }

        Stream<Transaction> stream = completedTransactionsStream()
                .filter(transaction -> transaction.getType() == type);

        if (month != null) {

            validateMonthAndYear(month, year);

            stream = stream.filter(matchesMonthAndYear(month, year));
        }

        return stream;
    }

    // ==========================================
    // 19. Total By Category
    // ==========================================

    private Map<String, BigDecimal> calculateTotalByCategory(
            TransactionType type,
            Integer month,
            Integer year
    ) {

        return filteredCategoryStream(type, month, year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Transaction::getAmount,
                                BigDecimal::add
                        )
                ));
    }

    // ==========================================
    // 20. Average By Category
    // ==========================================

    private Map<String, BigDecimal> calculateAverageByCategory(
            TransactionType type,
            Integer month,
            Integer year
    ) {

        return filteredCategoryStream(type, month, year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                categoryTransactions -> {

                                    BigDecimal total = categoryTransactions
                                            .stream()
                                            .map(Transaction::getAmount)
                                            .reduce(
                                                    BigDecimal.ZERO,
                                                    BigDecimal::add
                                            );

                                    return total.divide(
                                            BigDecimal.valueOf(
                                                    categoryTransactions.size()
                                            ),
                                            2,
                                            RoundingMode.HALF_UP
                                    );
                                }
                        )
                ));
    }

    // ==========================================
    // 21. Count By Category
    // ==========================================

    private Map<String, Long> calculateCountByCategory(
            TransactionType type,
            Integer month,
            Integer year
    ) {

        return filteredCategoryStream(type, month, year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.counting()
                ));
    }
}