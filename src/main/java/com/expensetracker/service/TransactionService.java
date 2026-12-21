package com.expensetracker.service;

import com.expensetracker.model.Transaction;
import com.expensetracker.repository.TransactionRepository;

import java.util.List;
import java.util.Optional;

public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }
    private void validateTransaction(Transaction transaction){
        if(transaction.getAmount() <= 0){
            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero."
            );
        }
        if(transaction.getDescription() == null || transaction.getDescription().isBlank()){
            throw new IllegalArgumentException(
                    "Transaction description cannot be empty."
            );
        }
        if (transaction.getCategory() == null) {
            throw new IllegalArgumentException(
                    "Transaction category cannot be null."
            );
        }
        if (transaction.getType() != transaction.getCategory().getType()) {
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
}