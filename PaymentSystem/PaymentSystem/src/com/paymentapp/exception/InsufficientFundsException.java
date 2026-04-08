package com.paymentapp.exception;

/**
 * Exception thrown when an account balance is too low to cover a payment.
 * Stores how much extra was needed..
 */
public class InsufficientFundsException extends Exception {

    private final double shortfall;

    public InsufficientFundsException(String message, double shortfall) {
        super(message);
        this.shortfall = shortfall;
    }

    public double getShortfall() {
        return shortfall;
    }

    @Override
    public String toString() {
        return "InsufficientFundsException: " + getMessage()
                + " (shortfall: " + String.format("%.2f", shortfall) + ")";
    }
}
