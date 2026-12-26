package com.expensetracker;

import com.expensetracker.model.Transaction;
import com.expensetracker.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class FakeTransactionRepository implements TransactionRepository {

    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public void add(Transaction transaction) {
        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null."
        );

        if (findById(transaction.getId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Transaction ID already exists: " + transaction.getId()
            );
        }

        transactions.add(transaction);
    }

    @Override
    public void update(Transaction transaction) {
        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null."
        );

        int index = findIndexById(transaction.getId());

        if (index == -1) {
            throw new IllegalArgumentException(
                    "Transaction not found with ID: " + transaction.getId()
            );
        }

        transactions.set(index, transaction);
    }

    @Override
    public void deleteById(int id) {
        transactions.removeIf(transaction ->
                transaction.getId() == id
        );
    }

    @Override
    public Optional<Transaction> findById(int id) {
        return transactions.stream()
                .filter(transaction ->
                        transaction.getId() == id
                )
                .findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    private int findIndexById(int id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == id) {
                return i;
            }
        }

        return -1;
    }
}