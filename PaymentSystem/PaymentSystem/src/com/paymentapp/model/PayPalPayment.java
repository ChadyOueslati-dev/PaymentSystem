package com.paymentapp.model;

import com.paymentapp.exception.PaymentException;

/**
 * Concrete subclass for PayPal payments.
 *
 * Demonstrates:
 *  - Inheritance
 *  - Interfaces
 *  - HAS-A relationship
 */
public class PayPalPayment extends Payment implements Refundable, Loggable {

    private String paypalEmail;
    private boolean buyerProtection;

    public PayPalPayment(String transactionId,
                         double amount,
                         String currency,
                         String paypalEmail,
                         boolean buyerProtection) {
        super(transactionId, amount, currency);
        this.paypalEmail = paypalEmail;
        this.buyerProtection = buyerProtection;
    }

    // ------------------------------------------------------------------
    // Abstract method implementation — Runtime Polymorphism
    // ------------------------------------------------------------------
    @Override
    public void processPayment() throws PaymentException {
        if (paypalEmail == null || !paypalEmail.contains("@")) {
            throw new PaymentException("Invalid PayPal email address.", getTransactionId());
        }
        if (getAmount() <= 0) {
            throw new PaymentException("PayPal payment amount must be positive.", getTransactionId());
        }
        System.out.println("Processing PayPal payment of "
                + getCurrency() + String.format("%.2f", getAmount())
                + " to account: " + paypalEmail + "...");
        setStatus(PaymentStatus.COMPLETED);
        System.out.println("✔ PayPal payment completed. Transaction ID: " + getTransactionId());
    }

    @Override
    public String getPaymentDetails() {
        return "PayPal | Email: " + paypalEmail
                + " | Buyer Protection: " + (buyerProtection ? "YES" : "NO");
    }

    // ------------------------------------------------------------------
    // Refundable interface
    // ------------------------------------------------------------------
    @Override
    public void processRefund(String reason) throws PaymentException {
        if (!isRefundEligible()) {
            throw new PaymentException("PayPal refund not eligible.", getTransactionId());
        }
        setStatus(PaymentStatus.REFUNDED);
        System.out.println("↩ PayPal refund processed for " + getTransactionId()
                + ". Reason: " + reason);
    }

    @Override
    public boolean isRefundEligible() {
        return getStatus() == PaymentStatus.COMPLETED;
    }

    // ------------------------------------------------------------------
    // Loggable interface
    // ------------------------------------------------------------------
    @Override
    public String toLogEntry() {
        return "[PAYPAL] ID=" + getTransactionId()
                + " | Amount=" + getCurrency() + String.format("%.2f", getAmount())
                + " | Email=" + paypalEmail
                + " | BuyerProtection=" + buyerProtection
                + " | Status=" + getStatus();
    }

    // Getters
    public String getPaypalEmail()   { return paypalEmail; }
    public boolean isBuyerProtection(){ return buyerProtection; }
}
