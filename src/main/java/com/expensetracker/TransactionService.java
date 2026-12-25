package com.expensetracker;

import com.expensetracker.model.*;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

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
    private void validateTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException(
                    "Transaction cannot be null."
            );
        }

        if (transaction.getAmount() <= 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero."
            );
        }

        if (transaction.getDescription() == null ||
                transaction.getDescription().isBlank()) {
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
    public void addTransaction(Transaction transaction){
        validateTransaction(transaction);
        validateTransactionId(transaction.getId());
        if (transactionRepository.findById(transaction.getId()).isPresent()) {
            throw new IllegalArgumentException("Duplicate transaction ID");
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
        if (transactionRepository.findById(id).isEmpty()){
            throw new IllegalArgumentException(
                    "Transaction not found."
            );
        }

        transactionRepository.deleteById(id);
    }
    public List<Transaction> getAllTransactions(){
        return transactionRepository.findAll();
    }
    public Optional<Transaction> getTransactionById(int id){
        validateTransactionId(id);
        return transactionRepository.findById(id);
    }
    public List<Transaction> filterByType(TransactionType type){
        return transactionRepository.findAll().stream().filter(transaction -> transaction.getType() == type).toList();
    }
    public List<Transaction> filterByCategory(int categoryId){
        return transactionRepository.findAll().stream().filter(transaction -> transaction.getCategory().getCategoryId() == categoryId).toList();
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
                                && !transaction.getDate().isAfter(endDate))
                .toList();
    }
    public List<Transaction> sortByAmountAscending(){
        return transactionRepository.findAll().stream().sorted(Comparator.comparingDouble(Transaction::getAmount)).toList();
    }
    public List<Transaction> sortByAmountDescending() {
        return transactionRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparingDouble(Transaction::getAmount)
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
    public double getTotalIncome() {
        return calculateTotalByType(TransactionType.INCOME);
    }

    public double getTotalExpense() {
        return calculateTotalByType(TransactionType.EXPENSE);
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }
    public double getMonthlyIncome(int month, int year) {
        return calculateMonthlyTotalByType(
                TransactionType.INCOME, month, year
        );
    }

    public double getMonthlyExpense(int month, int year) {
        return calculateMonthlyTotalByType(
                TransactionType.EXPENSE, month, year
        );
    }
    public double getMonthlyBalance(int month, int year) {
        return getMonthlyIncome(month, year)
                - getMonthlyExpense(month, year);
    }
    public Optional<Transaction> getHighestExpense() {
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .max(Comparator.comparingDouble(Transaction::getAmount));
    }
    public Optional<Transaction> getLowestExpense(){
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .min(Comparator.comparingDouble(Transaction::getAmount));
    }
    public Optional<Transaction> getHighestIncome(){
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .max(Comparator.comparingDouble(Transaction::getAmount));
    }
    public Optional<Transaction> getLowestIncome(){
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .min(Comparator.comparingDouble(Transaction::getAmount));
    }
    public Map<String, Double> getExpenseByCategory() {
        return calculateTotalByCategory(
                TransactionType.EXPENSE, null, null
        );
    }

    public Map<String, Double> getIncomeByCategory() {
        return calculateTotalByCategory(
                TransactionType.INCOME, null, null
        );
    }
    public Map<String, Double> getAverageExpenseByCategory() {
        return calculateAverageByCategory(TransactionType.EXPENSE, null, null);
    }

    public Map<String, Double> getAverageIncomeByCategory() {
        return calculateAverageByCategory(TransactionType.INCOME, null, null);
    }
    public Map<String, Long> getExpenseCountByCategory() {
        return calculateCountByCategory(TransactionType.EXPENSE, null, null);
    }

    public Map<String, Long> getIncomeCountByCategory() {
        return calculateCountByCategory(TransactionType.INCOME, null, null);
    }
    public Optional<Map.Entry<String, Double>> getTopSpendingCategory() {
        return getExpenseByCategory()
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }
    public Optional<Map.Entry<String, Double>> getLowestSpendingCategory() {
        return getExpenseByCategory()
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }
    public Optional<Map.Entry<String, Double>> getTopIncomeCategory() {
        return getIncomeByCategory()
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }
    public Optional<Map.Entry<String, Double>> getLowestIncomeCategory() {
        return getIncomeByCategory()
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }
    public Map<String, Double> getMonthlyExpenseByCategory(
            int month, int year
    ) {
        return calculateTotalByCategory(
                TransactionType.EXPENSE, month, year
        );
    }

    public Map<String, Double> getMonthlyIncomeByCategory(
            int month, int year
    ) {
        return calculateTotalByCategory(
                TransactionType.INCOME, month, year
        );
    }
    public Map<String, Double> getMonthlyAverageExpenseByCategory(int month, int year) {
        return calculateAverageByCategory(TransactionType.EXPENSE, month, year);
    }

    public Map<String, Double> getMonthlyAverageIncomeByCategory(int month, int year) {
        return calculateAverageByCategory(TransactionType.INCOME, month, year);
    }
    public Map<String, Long> getMonthlyExpenseCountByCategory(int month, int year) {
        return calculateCountByCategory(TransactionType.EXPENSE, month, year);
    }

    public Map<String, Long> getMonthlyIncomeCountByCategory(int month, int year) {
        return calculateCountByCategory(TransactionType.INCOME, month, year);
    }
    public Optional<Map.Entry<String, Double>> getMonthlyTopSpendingCategory(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return getMonthlyExpenseByCategory(month, year)
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }
    public Optional<Map.Entry<String, Double>> getMonthlyLowestSpendingCategory(
            int month, int year
    ) {
        return getMonthlyExpenseByCategory(month, year)
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }
    public Optional<Map.Entry<String, Double>> getMonthlyTopIncomeCategory(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return getMonthlyIncomeByCategory(month, year)
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue());
    }
    public Optional<Map.Entry<String, Double>> getMonthlyLowestIncomeCategory(
            int month, int year
    ) {
        return getMonthlyIncomeByCategory(month, year)
                .entrySet()
                .stream()
                .min(Map.Entry.comparingByValue());
    }
    public FinancialSummary getMonthlyFinancialSummary(int month, int year) {
        validateMonthAndYear(month, year);

        List<Transaction> transactions = transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .toList();

        return calculateFinancialSummary(transactions);
    }

    public FinancialSummary getOverallFinancialSummary() {
        List<Transaction> transactions = transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .toList();

        return calculateFinancialSummary(transactions);
    }

    public FinancialSummary getFinancialSummaryByDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);

        List<Transaction> transactions = transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .filter(transaction ->
                        !transaction.getDate().isBefore(startDate)
                                && !transaction.getDate().isAfter(endDate))
                .toList();

        return calculateFinancialSummary(transactions);
    }
    public Map<TransactionStatus, Long> getTransactionCountByStatus() {
        return transactionRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.counting()
                ));
    }
    public Map<TransactionStatus, Double> getTransactionAmountByStatus() {
        return transactionRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }
    public Map<TransactionStatus, Long> getMonthlyTransactionCountByStatus(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream()
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.counting()
                ));
    }
    public Map<TransactionStatus, Double> getMonthlyTransactionAmountByStatus(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream()
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        Transaction::getStatus,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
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
    private void validateDateRange(LocalDate startDate, LocalDate endDate) {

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
    private boolean isCompleted(Transaction transaction) {
        return transaction.getStatus() == TransactionStatus.COMPLETED;
    }
    private double calculateTotalByType(TransactionType type) {
        return transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .filter(transaction -> transaction.getType() == type)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }


    private double calculateMonthlyTotalByType(
            TransactionType type,
            int month,
            int year
    ) {
        validateMonthAndYear(month, year);

        return transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .filter(transaction -> transaction.getType() == type)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
    private FinancialSummary calculateFinancialSummary(List<Transaction> transactions) {
        double totalIncome = 0.0;
        double totalExpense = 0.0;
        long totalIncomeTransactions = 0;
        long totalExpenseTransactions = 0;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.INCOME) {
                totalIncome += transaction.getAmount();
                totalIncomeTransactions++;
            } else if (transaction.getType() == TransactionType.EXPENSE) {
                totalExpense += transaction.getAmount();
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
    private Map<String, Double> calculateTotalByCategory(
            TransactionType type,
            Integer month,
            Integer year
    ) {
        var transactions = transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .filter(transaction -> transaction.getType() == type);

        if ((month == null) != (year == null)) {
            throw new IllegalArgumentException(
                    "Month and year must either both be provided or both be null."
            );
        }

        if (month != null) {
            validateMonthAndYear(month, year);

            transactions = transactions.filter(transaction ->
                    transaction.getDate().getMonthValue() == month
                            && transaction.getDate().getYear() == year
            );
        }

        return transactions.collect(Collectors.groupingBy(
                transaction -> transaction.getCategory().getName(),
                Collectors.summingDouble(Transaction::getAmount)
        ));
    }
    private Map<String, Double> calculateAverageByCategory(
            TransactionType type,
            Integer month,
            Integer year
    ) {
        var transactions = transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .filter(transaction -> transaction.getType() == type);

        if ((month == null) != (year == null)) {
            throw new IllegalArgumentException(
                    "Month and year must either both be provided or both be null."
            );
        }

        if (month != null) {
            validateMonthAndYear(month, year);

            transactions = transactions.filter(transaction ->
                    transaction.getDate().getMonthValue() == month
                            && transaction.getDate().getYear() == year
            );
        }

        return transactions.collect(Collectors.groupingBy(
                transaction -> transaction.getCategory().getName(),
                Collectors.averagingDouble(Transaction::getAmount)
        ));
    }
    private Map<String, Long> calculateCountByCategory(
            TransactionType type,
            Integer month,
            Integer year
    ) {
        var transactions = transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .filter(transaction -> transaction.getType() == type);

        if ((month == null) != (year == null)) {
            throw new IllegalArgumentException(
                    "Month and year must either both be provided or both be null."
            );
        }

        if (month != null) {
            validateMonthAndYear(month, year);

            transactions = transactions.filter(transaction ->
                    transaction.getDate().getMonthValue() == month
                            && transaction.getDate().getYear() == year
            );
        }

        return transactions.collect(Collectors.groupingBy(
                transaction -> transaction.getCategory().getName(),
                Collectors.counting()
        ));
    }
}
