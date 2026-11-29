package com.bas.service.payment;

/**
 * Concrete Credit/Debit Card Payment Processor demonstrating POLYMORPHISM.
 */
public class CardPayment implements PaymentProcessor {

    private String maskedCardNumber;
    private String cardNetwork; // VISA, MASTERCARD, RUPAY

    public CardPayment(String cardNumber, String cardNetwork) {
        this.cardNetwork = cardNetwork != null ? cardNetwork.toUpperCase() : "CARD";
        if (cardNumber != null && cardNumber.length() >= 4) {
            this.maskedCardNumber = "XXXX-XXXX-XXXX-" + cardNumber.substring(cardNumber.length() - 4);
        } else {
            this.maskedCardNumber = "XXXX-XXXX-XXXX-4242";
        }
    }

    @Override
    public boolean processPayment(double amount, String paymentRef) {
        // Simulates card authorization check
        return amount > 0;
    }

    @Override
    public double calculateProcessingFee(double amount) {
        // RuPay 0% fee, Visa/Mastercard 1.2% merchant processing fee
        return "RUPAY".equalsIgnoreCase(cardNetwork) ? 0.0 : (amount * 0.012);
    }

    @Override
    public String getPaymentMethodName() {
        return "CARD (" + cardNetwork + ")";
    }

    @Override
    public String generatePaymentReceiptSummary(double amount) {
        return String.format("Paid via CARD: %s [%s] | Auth Code: AUTH-%s", cardNetwork, maskedCardNumber, Integer.toHexString(maskedCardNumber.hashCode()).toUpperCase());
    }
}
