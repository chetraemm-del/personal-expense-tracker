package com.expensetracker.repository;

import com.expensetracker.model.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    void add(Transaction transaction);

    void update(Transaction transaction);

    void deleteById(int id);

    Optional<Transaction> findById(int id);

    List<Transaction> findAll();
}