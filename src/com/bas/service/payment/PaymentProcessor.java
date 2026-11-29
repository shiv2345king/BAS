package com.bas.service.payment;

/**
 * Payment Processing Contract demonstrating ABSTRACTION and POLYMORPHISM.
 * Satisfies PCC-CS-503 Requirement 4:
 * "Abstraction (e.g. abstract methods for payment processing) &
 *  Polymorphism (e.g. calculating and processing transactions differently for different payment types)."
 */
public interface PaymentProcessor {

    /**
     * Executes the payment polymorphically.
     */
    boolean processPayment(double amount, String paymentRef);

    /**
     * Calculates payment-method-specific gateway/surcharge fees.
     */
    double calculateProcessingFee(double amount);

    /**
     * Returns user-friendly payment method identifier.
     */
    String getPaymentMethodName();

    /**
     * Generates itemized payment verification note for official bills.
     */
    String generatePaymentReceiptSummary(double amount);
}
