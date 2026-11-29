package com.bas.model;

public class Feedback {
    private int id;
    private int customerId;
    private String customerName;
    private String bookTitle;
    private int rating; // 1 to 5
    private String comments;
    private String createdAt;

    public Feedback() {}

    public Feedback(int id, int customerId, String customerName, String bookTitle, int rating, String comments, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.bookTitle = bookTitle;
        this.rating = rating;
        this.comments = comments;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
