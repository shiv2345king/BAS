package com.bas.model;

/**
 * Base Abstract Class demonstrating INHERITANCE and ENCAPSULATION.
 * Encapsulates core publication attributes with strict validation checks.
 */
public abstract class Publication {
    private int id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String category;
    private double price;
    private int stockQuantity;
    private String createdAt;

    public Publication() {}

    public Publication(int id, String isbn, String title, String author, String publisher, String category, double price, int stockQuantity, String createdAt) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.category = category;
        setPrice(price);                 // Encapsulation validation
        setStockQuantity(stockQuantity); // Encapsulation validation
        this.createdAt = createdAt;
    }

    // === Encapsulated Getters & Setters with Business Rules ===

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be empty.");
        }
        this.isbn = isbn.trim();
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author != null ? author.trim() : "Unknown"; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher != null ? publisher.trim() : "General"; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category != null ? category.trim() : "General"; }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price < 0.0) {
            throw new IllegalArgumentException("Price cannot be negative: ₹" + price);
        }
        this.price = price;
    }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative: " + stockQuantity);
        }
        this.stockQuantity = stockQuantity;
    }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    /**
     * Polymorphic method overridden by specialized subclasses.
     * Calculates category-specific discounted prices.
     */
    public abstract double calculateDiscountedPrice();

    /**
     * Polymorphic description of item type.
     */
    public abstract String getItemType();

    @Override
    public String toString() {
        return "[" + getItemType() + "] " + title + " by " + author + " — ₹" + price + " (Stock: " + stockQuantity + ")";
    }
}
