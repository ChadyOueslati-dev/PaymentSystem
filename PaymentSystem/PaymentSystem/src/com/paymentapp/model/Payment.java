package com.paymentapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class for all payment types.
 * Holds the fields and behaviour shared across CreditCard, PayPal, and BankTransfer.
 * Subclasses must implement processPayment() and getPaymentDetails().
 */
public abstract class Payment {

    // Private fields — only accessible through getters/setters
    private String transactionId;
    private double amount;
    private String currency;
    private LocalDateTime timestamp;
    private PaymentStatus status;

    /**
     * Sets up a new payment with PENDING status.
     */
    public Payment(String transactionId, double amount, String currency) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.currency = currency;
        this.timestamp = LocalDateTime.now();
        this.status = PaymentStatus.PENDING;
    }

    // ---------------------------------------------------------------
    // Each subclass processes payments differently, so this must be overridden
    // ---------------------------------------------------------------
    public abstract void processPayment() throws com.paymentapp.exception.PaymentException;

    // Abstract method for subclass-specific receipt details
    public abstract String getPaymentDetails();


    public void logTransaction() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println("=== Transaction Log ===");
        System.out.println("  ID       : " + transactionId);
        System.out.println("  Amount   : " + currency + " " + String.format("%.2f", amount));
        System.out.println("  Status   : " + status);
        System.out.println("  Time     : " + timestamp.format(fmt));
        System.out.println("=======================");
    }

    // ---------------------------------------------------------------
    // // Getters and setters
    // ---------------------------------------------------------------
    public String getTransactionId() { return transactionId; }
    public double getAmount()        { return amount; }
    public String getCurrency()      { return currency; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public PaymentStatus getStatus() { return status; }

    public void setStatus(PaymentStatus status) { this.status = status; }

    // ---------------------------------------------------------------
    // // Returns a readable string instead of a memory address
    // ---------------------------------------------------------------
    @Override
    public String toString() {
        return "Payment[id=" + transactionId
                + ", amount=" + currency + amount
                + ", status=" + status + "]";
    }
}
