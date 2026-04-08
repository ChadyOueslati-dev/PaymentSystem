package com.paymentapp.model;

import com.paymentapp.exception.PaymentException;

/**
 * Handles credit card payments.
 * Extends Payment and implements both Refundable and Loggable.
 */
public class CreditCardPayment extends Payment implements Refundable, Loggable {

    private String cardHolderName;
    private String maskedCardNumber;  // e.g. "**** **** **** 1234"
    private String cardType;          // VISA, Mastercard, etc.

    public CreditCardPayment(String transactionId,
                              double amount,
                              String currency,
                              String cardHolderName,
                              String cardNumber,
                              String cardType) {
        super(transactionId, amount, currency);
        this.cardHolderName = cardHolderName;
        this.maskedCardNumber = maskCard(cardNumber);
        this.cardType = cardType;
    }


    @Override
    public void processPayment() throws PaymentException {
        if (getAmount() <= 0) {
            throw new PaymentException("Credit card payment amount must be positive.", getTransactionId());
        }
        System.out.println("Processing " + cardType + " credit card payment of "
                + getCurrency() + String.format("%.2f", getAmount())
                + " for " + cardHolderName + " (" + maskedCardNumber + ")...");
        setStatus(PaymentStatus.COMPLETED);
        System.out.println("✔ Credit card payment completed. Transaction ID: " + getTransactionId());
    }

    @Override
    public String getPaymentDetails() {
        return "Credit Card | " + cardType + " | Holder: " + cardHolderName
                + " | Card: " + maskedCardNumber;
    }


    @Override
    public void processRefund(String reason) throws PaymentException {
        if (!isRefundEligible()) {
            throw new PaymentException("Refund not eligible for this payment.", getTransactionId());
        }
        setStatus(PaymentStatus.REFUNDED);
        System.out.println("↩ Refund processed for credit card transaction " + getTransactionId()
                + ". Reason: " + reason);
    }

    @Override
    public boolean isRefundEligible() {
        return getStatus() == PaymentStatus.COMPLETED;
    }

    // Hides all but the last 4 digits of the card number
    @Override
    public String toLogEntry() {
        return "[CREDIT_CARD] ID=" + getTransactionId()
                + " | Amount=" + getCurrency() + String.format("%.2f", getAmount())
                + " | Card=" + maskedCardNumber
                + " | Holder=" + cardHolderName
                + " | Status=" + getStatus();
    }

    // ------------------------------------------------------------------
    // Private helper — masks card number for security
    // ------------------------------------------------------------------
    private String maskCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    // Getters
    public String getCardHolderName()  { return cardHolderName; }
    public String getMaskedCardNumber(){ return maskedCardNumber; }
    public String getCardType()        { return cardType; }
}
