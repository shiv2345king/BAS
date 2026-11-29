package com.bas.model;

/**
 * Base User Entity demonstrating ENCAPSULATION and INHERITANCE root.
 * Base class for CustomerUser, ShopkeeperUser, ShopOwnerUser, and VendorUser.
 */
public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String role; // SHOP_OWNER, SHOPKEEPER, CUSTOMER, VENDOR
    private String email;
    private String phone;
    private String createdAt;

    public User() {}

    public User(int id, String username, String password, String fullName, String role, String email, String phone, String createdAt) {
        this.id = id;
        setUsername(username);
        setPassword(password);
        setFullName(fullName);
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    // === Encapsulated Getters & Setters with Business Rules ===

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        this.username = username.trim();
    }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.password = password;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    /**
     * Polymorphic role description.
     */
    public String getRoleDescription() {
        return "Base User System Account (" + role + ")";
    }

    @Override
    public String toString() {
        return fullName + " [" + role + "]";
    }
}
