package com.bas.model;

/**
 * Core Book Entity extending Publication (INHERITANCE).
 * Implements default discount behavior (0% discount for general books).
 */
public class Book extends Publication {

    public Book() {
        super();
    }

    public Book(int id, String isbn, String title, String author, String publisher, String category, double price, int stockQuantity, String createdAt) {
        super(id, isbn, title, author, publisher, category, price, stockQuantity, createdAt);
    }

    @Override
    public double calculateDiscountedPrice() {
        return getPrice(); // Standard books have standard pricing
    }

    @Override
    public String getItemType() {
        return "General Book";
    }
}
