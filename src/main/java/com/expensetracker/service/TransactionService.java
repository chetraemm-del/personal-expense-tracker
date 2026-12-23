package com.expensetracker.service;

import com.expensetracker.model.*;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.TransactionRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository transactionRepository, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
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
    public void addTransaction(Transaction transaction){
        validateTransaction(transaction);
        if (transactionRepository.findById(transaction.getId()).isPresent()) {
            throw new IllegalArgumentException("Duplicate transaction ID");
        }
        transactionRepository.add(transaction);
    }
    public void updateTransaction(Transaction transaction) {

        validateTransaction(transaction);

        if (transactionRepository.findById(transaction.getId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "Transaction not found."
            );
        }

        transactionRepository.update(transaction);
    }
    public void deleteTransaction(int id) {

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
        return transactionRepository.findAll().stream()
                .filter(this::isCompleted)
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalExpense() {
        return transactionRepository.findAll().stream()
                .filter(this::isCompleted)
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }
    public double getMonthlyIncome(int month, int year) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
    public double getMonthlyExpense(int month, int year) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
    public double getMonthlyBalance(int month, int year) {
        validateMonthAndYear(month, year);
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
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }
    public Map<String, Double> getIncomeByCategory(){
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .collect(Collectors.groupingBy(transaction -> transaction.getCategory().getName(),
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }
    public Map<String, Double> getAverageExpenseByCategory() {
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(transaction -> transaction.getCategory().getName(), Collectors.averagingDouble(Transaction::getAmount)));
    }
    public Map<String, Double> getAverageIncomeByCategory() {
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction -> transaction.getType() == TransactionType.INCOME)
                .collect(Collectors.groupingBy(transaction -> transaction.getCategory().getName(), Collectors.averagingDouble(Transaction::getAmount)));
    }
    public Map<String, Long> getExpenseCountByCategory() {
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(transaction -> transaction.getCategory().getName(), Collectors.counting()));
    }
    public Map<String, Long> getIncomeCountByCategory() {
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted).filter(transaction -> transaction.getType() == TransactionType.INCOME)
                .collect(Collectors.groupingBy(transaction -> transaction.getCategory().getName(), Collectors.counting()));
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
    public Map<String, Double> getMonthlyExpenseByCategory(int month, int year) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }
    public Map<String, Double> getMonthlyIncomeByCategory(int month, int year) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }
    public Map<String, Double> getMonthlyAverageExpenseByCategory(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.averagingDouble(Transaction::getAmount)
                ));
    }
    public Map<String, Double> getMonthlyAverageIncomeByCategory(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)

                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.averagingDouble(Transaction::getAmount)
                ));
    }
    public Map<String, Long> getMonthlyExpenseCountByCategory(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.counting()
                ));
    }
    public Map<String, Long> getMonthlyIncomeCountByCategory(
            int month, int year
    ) {
        validateMonthAndYear(month, year);
        return transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.counting()
                ));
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
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        transaction.getDate().getMonthValue() == month
                                && transaction.getDate().getYear() == year)
                .toList();

        double totalIncome = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalExpense = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();

        long totalIncomeTransactions = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .count();

        long totalExpenseTransactions = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .count();

        return new FinancialSummary(
                totalIncome,
                totalExpense,
                transactions.size(),
                totalIncomeTransactions,
                totalExpenseTransactions
        );
    }
    public FinancialSummary getOverallFinancialSummary() {

        List<Transaction> transactions = transactionRepository.findAll()
                .stream()
                .filter(this::isCompleted)
                .toList();

        double totalIncome = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalExpense = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();

        long totalIncomeTransactions = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .count();

        long totalExpenseTransactions = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .count();

        return new FinancialSummary(
                totalIncome,
                totalExpense,
                transactions.size(),
                totalIncomeTransactions,
                totalExpenseTransactions
        );
    }
    public FinancialSummary getFinancialSummaryByDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        validateDateRange(startDate, endDate);
        List<Transaction> transactions = transactionRepository.findAll()
                .stream().filter(this::isCompleted)
                .filter(transaction ->
                        !transaction.getDate().isBefore(startDate)
                                && !transaction.getDate().isAfter(endDate))
                .toList();

        double totalIncome = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalExpense = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();

        long totalIncomeTransactions = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.INCOME)
                .count();

        long totalExpenseTransactions = transactions.stream()
                .filter(transaction ->
                        transaction.getType() == TransactionType.EXPENSE)
                .count();

        return new FinancialSummary(
                totalIncome,
                totalExpense,
                transactions.size(),
                totalIncomeTransactions,
                totalExpenseTransactions
        );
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
}
