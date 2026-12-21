package com.expensetracker.repository;

import com.expensetracker.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    void add(Category category);

    void update(Category category);

    void deleteById(int id);

    Optional<Category> findById(int id);

    List<Category> findAll();
}