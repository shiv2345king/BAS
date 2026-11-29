package com.bas.service.payment;

/**
 * Concrete UPI Instant Digital Payment Processor demonstrating POLYMORPHISM.
 */
public class UpiPayment implements PaymentProcessor {

    private String upiVpa;

    public UpiPayment(String upiVpa) {
        this.upiVpa = (upiVpa != null && !upiVpa.trim().isEmpty()) ? upiVpa.trim() : "customer@upi";
    }

    @Override
    public boolean processPayment(double amount, String paymentRef) {
        return upiVpa.contains("@");
    }

    @Override
    public double calculateProcessingFee(double amount) {
        return 0.0; // UPI is 0% processing surcharge
    }

    @Override
    public String getPaymentMethodName() {
        return "UPI";
    }

    @Override
    public String generatePaymentReceiptSummary(double amount) {
        return String.format("Paid via UPI: VPA %s | NPCI Ref: UPI-%s", upiVpa, Long.toHexString(System.currentTimeMillis()).toUpperCase());
    }
}
