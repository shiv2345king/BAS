package com.bas.model;

/**
 * Shopkeeper User Subclass demonstrating INHERITANCE and POLYMORPHISM.
 */
public class ShopkeeperUser extends User {

    private String posTerminalId;

    public ShopkeeperUser(int id, String username, String password, String fullName, String email, String phone, String posTerminalId) {
        super(id, username, password, fullName, "SHOPKEEPER", email, phone, null);
        this.posTerminalId = posTerminalId;
    }

    public String getPosTerminalId() {
        return posTerminalId;
    }

    public void setPosTerminalId(String posTerminalId) {
        this.posTerminalId = posTerminalId;
    }

    @Override
    public String getRoleDescription() {
        return "Store Operator & POS Counter Attendant [Terminal: " + posTerminalId + "]";
    }
}
