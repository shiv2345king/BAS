package com.bas.model;

public class BookRequest {
    private int id;
    private int customerId;
    private String customerName;
    private String bookTitle;
    private String author;
    private String publisher;
    private String notes;
    private String status; // PENDING, ORDERED_FROM_VENDOR, FULFILLED, REJECTED
    private String createdAt;

    public BookRequest() {}

    public BookRequest(int id, int customerId, String customerName, String bookTitle, String author, String publisher, String notes, String status, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.bookTitle = bookTitle;
        this.author = author;
        this.publisher = publisher;
        this.notes = notes;
        this.status = status;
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

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
