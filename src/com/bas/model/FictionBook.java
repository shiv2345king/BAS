package com.bas.model;

/**
 * Fiction / Literature Entity demonstrating INHERITANCE and POLYMORPHISM.
 * Extends Book and overrides calculateDiscountedPrice() to apply a 5% Book Club Discount.
 */
public class FictionBook extends Book {

    private String genre;
    private boolean isBestseller;

    public FictionBook(int id, String isbn, String title, String author, String publisher, double price, int stockQuantity, String genre, boolean isBestseller) {
        super(id, isbn, title, author, publisher, "Fiction & Literature", price, stockQuantity, null);
        this.genre = genre;
        this.isBestseller = isBestseller;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public boolean isBestseller() {
        return isBestseller;
    }

    public void setBestseller(boolean bestseller) {
        isBestseller = bestseller;
    }

    /**
     * POLYMORPHISM: 5% Book Club Promotional Discount applied dynamically.
     */
    @Override
    public double calculateDiscountedPrice() {
        return getPrice() * 0.95; // 5% promotional discount
    }

    @Override
    public String getItemType() {
        return "Fiction (" + genre + (isBestseller ? " ★ Bestseller" : "") + ")";
    }
}
