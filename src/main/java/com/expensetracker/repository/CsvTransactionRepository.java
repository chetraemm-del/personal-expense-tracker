package com.expensetracker.repository;

import com.expensetracker.model.Transaction;

import java.util.List;
import java.util.Optional;

public class CsvTransactionRepository implements TransactionRepository {

    @Override
    public void add(Transaction transaction) {

    }

    @Override
    public void update(Transaction transaction) {

    }

    @Override
    public void deleteById(int id) {

    }

    @Override
    public Optional<Transaction> findById(int id) {
        return Optional.empty();
    }

    @Override
    public List<Transaction> findAll() {
        return List.of();
    }
}