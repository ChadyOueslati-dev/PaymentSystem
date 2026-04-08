package com.paymentapp.exception;

/**
 * Custom exception for payment-related errors.
 * Stores the transaction ID alongside the error message so we know which payment failed.
 */
public class PaymentException extends Exception {

    private final String transactionId;  //

    public PaymentException(String message, String transactionId) {
        super(message);
        this.transactionId = transactionId;
    }

    /** Returns the transaction ID associated with the failed payment. */
    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public String toString() {
        return "PaymentException[txId=" + transactionId + "]: " + getMessage();
    }
}
