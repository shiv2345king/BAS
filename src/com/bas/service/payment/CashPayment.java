package com.bas.service.payment;

/**
 * Concrete Cash Payment Processor demonstrating POLYMORPHISM.
 */
public class CashPayment implements PaymentProcessor {

    private double tenderedAmount;

    public CashPayment(double tenderedAmount) {
        this.tenderedAmount = tenderedAmount;
    }

    @Override
    public boolean processPayment(double amount, String paymentRef) {
        return tenderedAmount >= amount;
    }

    @Override
    public double calculateProcessingFee(double amount) {
        return 0.0; // No transaction fee for cash payment
    }

    @Override
    public String getPaymentMethodName() {
        return "CASH";
    }

    @Override
    public String generatePaymentReceiptSummary(double amount) {
        double change = Math.max(0.0, tenderedAmount - amount);
        return String.format("Paid via CASH: Tendered ₹%.2f | Change Returned: ₹%.2f", tenderedAmount, change);
    }
}
