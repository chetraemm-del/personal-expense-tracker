package com.expensetracker.model;

public class Category {
    private int categoryId;
    private String name;
    private TransactionType type;

    public Category(int categoryId, String name, TransactionType type){
        this.categoryId = categoryId;
        this.name = name;
        this.type = type;
    }

    public int getCategoryId(){
        return categoryId;
    }
    public String getName(){
        return name;
    }
    public TransactionType getType(){
        return type;
    }
    public void setName(String name){
        this.name = name;
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %d | Name: %s | Type: %s",
                categoryId, name, type
        );
    }

}
