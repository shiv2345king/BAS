package com.bas.model;

/**
 * Customer User Subclass demonstrating INHERITANCE and POLYMORPHISM.
 */
public class CustomerUser extends User {

    private int loyaltyPoints;
    private String membershipTier;

    public CustomerUser(int id, String username, String password, String fullName, String email, String phone, int loyaltyPoints) {
        super(id, username, password, fullName, "CUSTOMER", email, phone, null);
        this.loyaltyPoints = loyaltyPoints;
        this.membershipTier = loyaltyPoints > 500 ? "Gold Patron" : (loyaltyPoints > 200 ? "Silver Reader" : "Standard");
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void addLoyaltyPoints(int points) {
        this.loyaltyPoints += points;
        this.membershipTier = this.loyaltyPoints > 500 ? "Gold Patron" : (this.loyaltyPoints > 200 ? "Silver Reader" : "Standard");
    }

    public String getMembershipTier() {
        return membershipTier;
    }

    @Override
    public String getRoleDescription() {
        return "Registered Book Buyer & Reviewer [Tier: " + membershipTier + ", Points: " + loyaltyPoints + "]";
    }
}
