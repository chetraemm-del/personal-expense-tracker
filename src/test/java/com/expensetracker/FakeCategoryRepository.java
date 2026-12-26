 package com.expensetracker;

import com.expensetracker.model.Category;
import com.expensetracker.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class FakeCategoryRepository implements CategoryRepository {

    private final List<Category> categories = new ArrayList<>();

    public FakeCategoryRepository(Category... categories) {
        Objects.requireNonNull(categories, "Categories cannot be null.");

        for (Category category : categories) {
            add(category);
        }
    }

    @Override
    public void add(Category category) {
        Objects.requireNonNull(category, "Category cannot be null.");

        if (findById(category.getCategoryId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Category ID already exists: " + category.getCategoryId()
            );
        }

        categories.add(category);
    }

    @Override
    public void update(Category category) {
        Objects.requireNonNull(category, "Category cannot be null.");

        int index = findIndexById(category.getCategoryId());

        if (index == -1) {
            throw new IllegalArgumentException(
                    "Category not found with ID: " + category.getCategoryId()
            );
        }

        categories.set(index, category);
    }

    @Override
    public void deleteById(int id) {
        categories.removeIf(category ->
                category.getCategoryId() == id
        );
    }

    @Override
    public Optional<Category> findById(int id) {
        return categories.stream()
                .filter(category ->
                        category.getCategoryId() == id
                )
                .findFirst();
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(categories);
    }

    private int findIndexById(int id) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getCategoryId() == id) {
                return i;
            }
        }

        return -1;
    }
}