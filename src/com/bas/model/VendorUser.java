package com.bas.model;

/**
 * Vendor / Supplier User Subclass demonstrating INHERITANCE and POLYMORPHISM.
 */
public class VendorUser extends User {

    private String distributionCompany;
    private String gstin;

    public VendorUser(int id, String username, String password, String fullName, String email, String phone, String distributionCompany, String gstin) {
        super(id, username, password, fullName, "VENDOR", email, phone, null);
        this.distributionCompany = distributionCompany;
        this.gstin = gstin;
    }

    public String getDistributionCompany() {
        return distributionCompany;
    }

    public void setDistributionCompany(String distributionCompany) {
        this.distributionCompany = distributionCompany;
    }

    public String getGstin() {
        return gstin;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }

    @Override
    public String getRoleDescription() {
        return "Book Distributor & Wholesaler [Firm: " + distributionCompany + ", GSTIN: " + gstin + "]";
    }
}
