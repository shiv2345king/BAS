package com.bas.service.payment;

/**
 * Factory class providing polymorphic PaymentProcessor instances.
 */
public class PaymentFactory {

    public static PaymentProcessor getProcessor(String paymentMode, double amount, String extraParam) {
        if (paymentMode == null) {
            return new CashPayment(amount);
        }
        switch (paymentMode.toUpperCase()) {
            case "CARD":
                return new CardPayment(extraParam != null ? extraParam : "4111111111114242", "VISA");
            case "UPI":
                return new UpiPayment(extraParam != null ? extraParam : "customer@upi");
            case "CASH":
            default:
                return new CashPayment(amount);
        }
    }
}
