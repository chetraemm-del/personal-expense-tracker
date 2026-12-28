package com.expensetracker.repository;

import com.expensetracker.model.Budget;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository {
    void add(Budget budget);
    void update(Budget budget);
    void deleteById(int id);
    Optional<Budget> findById(int id);
    List<Budget> findAll();


}
