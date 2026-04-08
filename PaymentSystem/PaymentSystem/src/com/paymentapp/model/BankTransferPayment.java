package com.paymentapp.model;

import com.paymentapp.exception.PaymentException;

/**
 * Concrete subclass for bank transfer payments.
 *
 * Demonstrates:
 * Handles bank transfer payments between two IBAN accounts.
 * Does not support refunds — reversing a bank transfer requires a separate transaction.
 */
public class BankTransferPayment extends Payment implements Loggable {

    private String senderIBAN;
    private String receiverIBAN;
    private String bankReference;

    public BankTransferPayment(String transactionId,
                                double amount,
                                String currency,
                                String senderIBAN,
                                String receiverIBAN,
                                String bankReference) {
        super(transactionId, amount, currency);
        this.senderIBAN = senderIBAN;
        this.receiverIBAN = receiverIBAN;
        this.bankReference = bankReference;
    }

    // ------------------------------------------------------------------
    // Abstract method implementation — Runtime Polymorphism
    // ------------------------------------------------------------------
    @Override
    public void processPayment() throws PaymentException {
        if (senderIBAN == null || senderIBAN.isBlank()) {
            throw new PaymentException("Sender IBAN cannot be empty.", getTransactionId());
        }
        if (receiverIBAN == null || receiverIBAN.isBlank()) {
            throw new PaymentException("Receiver IBAN cannot be empty.", getTransactionId());
        }
        if (getAmount() < 1.0) {
            throw new PaymentException("Minimum bank transfer amount is 1.00.", getTransactionId());
        }
        System.out.println("Processing bank transfer of "
                + getCurrency() + String.format("%.2f", getAmount())
                + " | From: " + senderIBAN
                + " → To: " + receiverIBAN
                + " | Ref: " + bankReference + "...");
        setStatus(PaymentStatus.COMPLETED);
        System.out.println("✔ Bank transfer completed. Transaction ID: " + getTransactionId());
    }

    @Override
    public String getPaymentDetails() {
        return "Bank Transfer | From: " + senderIBAN
                + " | To: " + receiverIBAN
                + " | Ref: " + bankReference;
    }

    // ------------------------------------------------------------------
    // Loggable interface
    // ------------------------------------------------------------------
    @Override
    public String toLogEntry() {
        return "[BANK_TRANSFER] ID=" + getTransactionId()
                + " | Amount=" + getCurrency() + String.format("%.2f", getAmount())
                + " | From=" + senderIBAN
                + " | To=" + receiverIBAN
                + " | Ref=" + bankReference
                + " | Status=" + getStatus();
    }

    // Getters
    public String getSenderIBAN()   { return senderIBAN; }
    public String getReceiverIBAN() { return receiverIBAN; }
    public String getBankReference(){ return bankReference; }
}
