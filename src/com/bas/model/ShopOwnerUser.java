package com.bas.model;

/**
 * Shop Owner User Subclass demonstrating INHERITANCE and POLYMORPHISM.
 */
public class ShopOwnerUser extends User {

    private String executiveBranch;

    public ShopOwnerUser(int id, String username, String password, String fullName, String email, String phone, String executiveBranch) {
        super(id, username, password, fullName, "SHOP_OWNER", email, phone, null);
        this.executiveBranch = executiveBranch;
    }

    public String getExecutiveBranch() {
        return executiveBranch;
    }

    public void setExecutiveBranch(String executiveBranch) {
        this.executiveBranch = executiveBranch;
    }

    @Override
    public String getRoleDescription() {
        return "Executive Store Owner & Period Sales Analyst [Branch: " + executiveBranch + "]";
    }
}
