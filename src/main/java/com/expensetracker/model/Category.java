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

}
