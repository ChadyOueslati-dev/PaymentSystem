package com.paymentapp.model;

import com.paymentapp.exception.PaymentException;

/**
 * Interface for payment types that support refunds.
 * Not all payment types implement this — BankTransfer does not.
 */
public interface Refundable {

    /**
     * Processes a refund for this payment.
     * @param reason A short description of why the refund was requested.
     */
    void processRefund(String reason) throws PaymentException;

    /**
     * Returns true if this payment is eligible for a refund.
     */
    boolean isRefundEligible();
}
