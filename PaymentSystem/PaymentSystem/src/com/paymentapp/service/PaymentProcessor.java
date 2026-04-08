package com.paymentapp.service;

import com.paymentapp.exception.PaymentException;
import com.paymentapp.model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages all payments — adding, processing, refunding, and querying.
 * Uses ArrayList for ordered history and HashMap for fast lookup by transaction ID.
 */
public class PaymentProcessor {

    // Ordered list of all payments
    private List<Payment> paymentHistory = new ArrayList<>();

    // Fast lookup by transaction ID
    private Map<String, Payment> paymentIndex = new HashMap<>();

    // Running total of successful transactions
    private double totalProcessed = 0.0;

    // ------------------------------------------------------------------
    // Add a payment to the system (without processing it yet)
    // ------------------------------------------------------------------
    public void addPayment(Payment payment) {
        paymentHistory.add(payment);
        paymentIndex.put(payment.getTransactionId(), payment);
        System.out.println("Payment added: " + payment.getTransactionId());
    }

    // ------------------------------------------------------------------
    // Process a single payment by transaction ID
    //
    // ------------------------------------------------------------------
    public void processById(String transactionId) {
        Payment payment = paymentIndex.get(transactionId);
        if (payment == null) {
            System.out.println("✘ No payment found with ID: " + transactionId);
            return;
        }
        try {
            payment.processPayment();
            totalProcessed += payment.getAmount();
            payment.logTransaction();
        } catch (PaymentException e) {
            payment.setStatus(PaymentStatus.FAILED);
            System.out.println("✘ Payment failed [" + e.getTransactionId() + "]: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Process ALL pending payments in a loop
    // ------------------------------------------------------------------
    public void processAllPending() {
        System.out.println("\n--- Processing all PENDING payments ---");
        int processed = 0;
        for (Payment payment : paymentHistory) {
            if (payment.getStatus() == PaymentStatus.PENDING) {
                try {
                    payment.processPayment();              // Runtime polymorphism
                    totalProcessed += payment.getAmount();
                    processed++;
                } catch (PaymentException e) {
                    payment.setStatus(PaymentStatus.FAILED);
                    System.out.println("✘ Failed [" + payment.getTransactionId() + "]: " + e.getMessage());
                }
            }
        }
        System.out.println("--- Done: " + processed + " payment(s) processed ---\n");
    }

    // ------------------------------------------------------------------
    // Process refund — uses instanceof + downcast
    // ------------------------------------------------------------------
    public void refundPayment(String transactionId, String reason) {
        Payment payment = paymentIndex.get(transactionId);
        if (payment == null) {
            System.out.println("✘ Payment not found: " + transactionId);
            return;
        }


        if (payment instanceof Refundable) {
            Refundable refundable = (Refundable) payment;
            try {
                refundable.processRefund(reason);
            } catch (PaymentException e) {
                System.out.println("✘ Refund failed: " + e.getMessage());
            }
        } else {
            System.out.println("✘ Payment type does not support refunds: "
                    + payment.getClass().getSimpleName());
        }
    }

    // ------------------------------------------------------------------
    // Display all transaction log entries — uses Loggable interface
    // ------------------------------------------------------------------
    public void printAuditLog() {
        System.out.println("\n========= AUDIT LOG =========");
        for (Payment payment : paymentHistory) {
            if (payment instanceof Loggable) {
                System.out.println(((Loggable) payment).toLogEntry());
            }
        }
        System.out.println("=============================\n");
    }

    // ------------------------------------------------------------------
    // Display a summary of all payments in the history
    // ------------------------------------------------------------------
    public void printSummary() {
        System.out.println("\n========= PAYMENT SUMMARY =========");
        System.out.printf("%-15s %-12s %-10s %-20s%n", "ID", "Amount", "Status", "Type");
        System.out.println("---------------------------------------------------");
        for (Payment p : paymentHistory) {
            System.out.printf("%-15s %-12s %-10s %-20s%n",
                    p.getTransactionId(),
                    p.getCurrency() + String.format("%.2f", p.getAmount()),
                    p.getStatus(),
                    p.getClass().getSimpleName());
        }
        System.out.printf("%nTotal successfully processed: EUR %.2f%n", totalProcessed);
        System.out.println("====================================\n");
    }

    // ------------------------------------------------------------------
    // Lookup a payment by ID (HashMap.get)
    // ------------------------------------------------------------------
    public Payment findById(String transactionId) {
        return paymentIndex.get(transactionId);
    }

    // ------------------------------------------------------------------
    // Filter payments by status — ArrayList iteration + Collections
    // ------------------------------------------------------------------
    public List<Payment> getByStatus(PaymentStatus status) {
        List<Payment> result = new ArrayList<>();
        for (Payment p : paymentHistory) {
            if (p.getStatus() == status) {
                result.add(p);
            }
        }
        return result;
    }

    public double getTotalProcessed() { return totalProcessed; }
    public List<Payment> getPaymentHistory() { return paymentHistory; }
}
