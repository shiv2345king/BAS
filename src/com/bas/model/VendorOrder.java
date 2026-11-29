package com.bas.model;

public class VendorOrder {
    private int id;
    private int vendorId;
    private String vendorName;
    private int bookId;
    private String bookTitle;
    private int quantity;
    private double unitPrice;
    private double totalCost;
    private String status; // PENDING, DELIVERED, CANCELLED
    private String invoiceNumber;
    private String createdAt;
    private String deliveredAt;

    public VendorOrder() {}

    public VendorOrder(int id, int vendorId, String vendorName, int bookId, String bookTitle, int quantity, double unitPrice, double totalCost, String status, String invoiceNumber, String createdAt, String deliveredAt) {
        this.id = id;
        this.vendorId = vendorId;
        this.vendorName = vendorName;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalCost = totalCost;
        this.status = status;
        this.invoiceNumber = invoiceNumber;
        this.createdAt = createdAt;
        this.deliveredAt = deliveredAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVendorId() { return vendorId; }
    public void setVendorId(int vendorId) { this.vendorId = vendorId; }

    public String getVendorName() { return vendorName; }
    public void setVendorName(String vendorName) { this.vendorName = vendorName; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(String deliveredAt) { this.deliveredAt = deliveredAt; }
}
