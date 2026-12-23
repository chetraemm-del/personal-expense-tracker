package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvCategoryRepository implements CategoryRepository {

    private final Path path;

    public CsvCategoryRepository() {
        this(Path.of("data/categories.csv"));
    }

    // Constructor for testing
    public CsvCategoryRepository(Path path) {
        this.path = path;
    }
    @Override
    public void add(Category category) {
        try(BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND)){
            writer.newLine();
            writer.write(
                    category.getCategoryId() + "," + category.getName() + "," + category.getType()
            );
            writer.newLine();
        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void update(Category category) {
        List<Category> categories = findAll();
        try(BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)){
        writer.write("id,name,type");
        writer.newLine();
        for(Category existingCategory : categories){
            if(existingCategory.getCategoryId() == category.getCategoryId()){
                writer.write(category.getCategoryId() + "," + category.getName() + "," + category.getType());
                writer.newLine();
            }

            else{
                writer.write(existingCategory.getCategoryId() + "," + existingCategory.getName() + "," + existingCategory.getType());
                writer.newLine();
            }

        }
        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(int id) {
        List<Category> categories = findAll();
        try(BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)){
            writer.write("id,name,type");
            writer.newLine();
            for(Category category : categories){
                if(category.getCategoryId() != id){
                    writer.write(
                            category.getCategoryId() + "," +
                                    category.getName() + "," +
                                    category.getType()
                    );
                    writer.newLine();
                }
            }

        }catch (IOException e){
            System.out.println("Error: "  + e.getMessage());
        }
    }

    @Override
    public Optional<Category> findById(int id) {
        List<Category> categories = findAll();
        for(Category category : categories){
            if (category.getCategoryId() == id){
                return Optional.of(category);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Category> findAll() {
        List<Category> categories = new ArrayList<>();
        try(BufferedReader reader = Files.newBufferedReader(path)){
            reader.readLine();
            String line;
            while ((line = reader.readLine() )!= null){
                if(line.isBlank()){
                    continue;
                }
                String [] data = line.split(",");
                int id = Integer.parseInt(data[0]);
                String name = data[1];
                TransactionType type = TransactionType.valueOf(data[2]);
                Category category = new Category(id, name, type);
                categories.add(category);
            }
        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
        return categories;
    }
}