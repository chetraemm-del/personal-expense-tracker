
package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FakeCategoryRepository implements CategoryRepository {

    private final List<Category> categories = new ArrayList<>();

    public FakeCategoryRepository(Category... categories) {
        this.categories.addAll(List.of(categories));
    }

    @Override
    public void add(Category category) {
        categories.add(category);
    }

    @Override
    public void update(Category category) {
        deleteById(category.getCategoryId());
        categories.add(category);
    }

    @Override
    public void deleteById(int id) {
        categories.removeIf(category ->
                category.getCategoryId() == id);
    }

    @Override
    public Optional<Category> findById(int id) {
        return categories.stream()
                .filter(category -> category.getCategoryId() == id)
                .findFirst();
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(categories);
    }
}
