package com.expensetracker.repository;

import com.expensetracker.model.Category;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class CsvCategoryRepository implements CategoryRepository {

    private final Path path;

    public CsvCategoryRepository() {
        this.path = Path.of("data/categories.csv");
    }

    @Override
    public void add(Category category) {

    }

    @Override
    public void update(Category category) {

    }

    @Override
    public void deleteById(int id) {

    }

    @Override
    public Optional<Category> findById(int id) {

        return Optional.empty();
    }

    @Override
    public List<Category> findAll() {

        return List.of();
    }
}