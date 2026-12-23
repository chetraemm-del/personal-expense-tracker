
package com.expensetracker.service;

import com.expensetracker.model.Transaction;
import com.expensetracker.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FakeTransactionRepository implements TransactionRepository {

    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public void add(Transaction transaction) {
        transactions.add(transaction);
    }

    @Override
    public void update(Transaction transaction) {
        deleteById(transaction.getId());
        transactions.add(transaction);
    }

    @Override
    public void deleteById(int id) {
        transactions.removeIf(transaction -> transaction.getId() == id);
    }

    @Override
    public Optional<Transaction> findById(int id) {
        return transactions.stream()
                .filter(transaction -> transaction.getId() == id)
                .findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }
}
