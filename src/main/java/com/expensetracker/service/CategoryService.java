package com.expensetracker.service;

import com.expensetracker.model.Category;
import com.expensetracker.repository.CategoryRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = Objects.requireNonNull(
                categoryRepository,
                "CategoryRepository cannot be null."
        );
    }
    private void validateCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException(
                    "Category cannot be null."
            );
        }

        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty."
            );
        }

        if (category.getType() == null) {
            throw new IllegalArgumentException(
                    "Category type cannot be null."
            );
        }

        category.setName(category.getName().trim());
    }
    private void validateCategoryId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Category ID must be greater than 0."
            );
        }
    }
    public void addCategory(Category category){
        validateCategory(category);
        validateCategoryId(category.getCategoryId());
        if (categoryRepository.findById(category.getCategoryId()).isPresent()) {
            throw new IllegalArgumentException("Duplicate category ID");
        }
        for (Category existingCategory : categoryRepository.findAll()) {

            if (existingCategory.getName().equalsIgnoreCase(category.getName())
                    && existingCategory.getType() == category.getType()) {

                throw new IllegalArgumentException(
                        "Category name already exists."
                );
            }
        }
        categoryRepository.add(category);
    }
    public void updateCategory(Category category) {

        validateCategory(category);
        validateCategoryId(category.getCategoryId());
        if (categoryRepository.findById(category.getCategoryId()).isEmpty()) {
            throw new IllegalArgumentException(
                    "Category not found."
            );
        }

        for (Category existingCategory : categoryRepository.findAll()) {

            if (existingCategory.getCategoryId() != category.getCategoryId()
                    && existingCategory.getName().equalsIgnoreCase(category.getName())
                    && existingCategory.getType() == category.getType()) {

                throw new IllegalArgumentException(
                        "Category name already exists."
                );
            }
        }

        categoryRepository.update(category);
    }
    public void deleteCategory(int id) {
        validateCategoryId(id);
        if (categoryRepository.findById(id).isEmpty()){
            throw new IllegalArgumentException(
                    "Category not found."
            );
        }

        categoryRepository.deleteById(id);
    }
    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }
    public Optional<Category> getCategoryById(int id){
        validateCategoryId(id);
        return categoryRepository.findById(id);
    }
}