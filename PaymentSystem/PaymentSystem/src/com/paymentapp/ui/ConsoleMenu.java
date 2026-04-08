package com.paymentapp.ui;

import com.paymentapp.exception.PaymentException;
import com.paymentapp.model.*;
import com.paymentapp.service.PaymentProcessor;
import com.paymentapp.util.FileLogger;
import com.paymentapp.util.TransactionIdGenerator;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based user interface for the Payment Processing System.
 *
 * Demonstrates:
 *  - Scanner for user input
 *  - while loop with menu dispatch
 *  - try-catch for input validation
 *  - Polymorphism via PaymentProcessor
 */
public class ConsoleMenu {

    private final PaymentProcessor processor;
    private final FileLogger logger;
    private final Scanner scanner;

    public ConsoleMenu(PaymentProcessor processor, FileLogger logger) {
        this.processor = processor;
        this.logger = logger;
        this.scanner = new Scanner(System.in);
    }

    /** Starts the main interactive menu loop. */
    public void start() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   Payment Processing System v1.0     ║");
        System.out.println("║   B202 Advanced Programming — Gisma  ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> addCreditCardPayment();
                case 2 -> addPayPalPayment();
                case 3 -> addBankTransferPayment();
                case 4 -> processAllPending();
                case 5 -> processSinglePayment();
                case 6 -> refundPayment();
                case 7 -> processor.printSummary();
                case 8 -> processor.printAuditLog();
                case 9 -> viewByStatus();
                case 10 -> saveLog();
                case 0 -> {
                    System.out.println("Saving final log and exiting...");
                    logger.writeLog(processor.getPaymentHistory());
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
        scanner.close();
    }

    // ------------------------------------------------------------------
    // Menu display
    // ------------------------------------------------------------------
    private void printMenu() {
        System.out.println("\n─────────────────────────────────────");
        System.out.println("  ADD PAYMENTS");
        System.out.println("  1. Add Credit Card Payment");
        System.out.println("  2. Add PayPal Payment");
        System.out.println("  3. Add Bank Transfer Payment");
        System.out.println("  PROCESS & MANAGE");
        System.out.println("  4. Process All Pending Payments");
        System.out.println("  5. Process Single Payment by ID");
        System.out.println("  6. Refund a Payment");
        System.out.println("  VIEW");
        System.out.println("  7. View Payment Summary");
        System.out.println("  8. View Audit Log");
        System.out.println("  9. Filter Payments by Status");
        System.out.println("  10. Save Log to File");
        System.out.println("  0. Exit");
        System.out.println("─────────────────────────────────────");
    }

    // ------------------------------------------------------------------
    // Add Credit Card Payment
    // ------------------------------------------------------------------
    private void addCreditCardPayment() {
        System.out.println("\n-- Add Credit Card Payment --");
        String id = TransactionIdGenerator.generate();
        double amount = readDouble("Amount (EUR): ");
        String name = readString("Card Holder Name: ");
        String cardNumber = readString("Card Number (last 4 digits shown): ");
        String cardType = readString("Card Type (VISA/Mastercard/Amex): ");

        CreditCardPayment payment = new CreditCardPayment(
                id, amount, "EUR", name, cardNumber, cardType);
        processor.addPayment(payment);
        System.out.println("✔ Credit card payment added. ID: " + id);
    }

    // ------------------------------------------------------------------
    // Add PayPal Payment
    // ------------------------------------------------------------------
    private void addPayPalPayment() {
        System.out.println("\n-- Add PayPal Payment --");
        String id = TransactionIdGenerator.generate();
        double amount = readDouble("Amount (EUR): ");
        String email = readString("PayPal Email: ");
        String bpInput = readString("Buyer Protection? (yes/no): ");
        boolean bp = bpInput.equalsIgnoreCase("yes");

        PayPalPayment payment = new PayPalPayment(id, amount, "EUR", email, bp);
        processor.addPayment(payment);
        System.out.println("✔ PayPal payment added. ID: " + id);
    }

    // ------------------------------------------------------------------
    // Add Bank Transfer Payment
    // ------------------------------------------------------------------
    private void addBankTransferPayment() {
        System.out.println("\n-- Add Bank Transfer Payment --");
        String id = TransactionIdGenerator.generate();
        double amount = readDouble("Amount (EUR): ");
        String senderIBAN = readString("Sender IBAN: ");
        String receiverIBAN = readString("Receiver IBAN: ");
        String ref = readString("Reference: ");

        BankTransferPayment payment = new BankTransferPayment(
                id, amount, "EUR", senderIBAN, receiverIBAN, ref);
        processor.addPayment(payment);
        System.out.println("✔ Bank transfer added. ID: " + id);
    }

    // ------------------------------------------------------------------
    // Process all pending
    // ------------------------------------------------------------------
    private void processAllPending() {
        processor.processAllPending();
    }

    // ------------------------------------------------------------------
    // Process single payment by ID
    // ------------------------------------------------------------------
    private void processSinglePayment() {
        String id = readString("Enter Transaction ID: ");
        processor.processById(id);
    }

    // ------------------------------------------------------------------
    // Refund
    // ------------------------------------------------------------------
    private void refundPayment() {
        String id = readString("Enter Transaction ID to refund: ");
        String reason = readString("Reason for refund: ");
        processor.refundPayment(id, reason);
    }

    // ------------------------------------------------------------------
    // Filter by status
    // ------------------------------------------------------------------
    private void viewByStatus() {
        System.out.println("Status options: PENDING / COMPLETED / FAILED / REFUNDED");
        String input = readString("Enter status: ").toUpperCase();
        try {
            PaymentStatus status = PaymentStatus.valueOf(input);
            List<Payment> results = processor.getByStatus(status);
            System.out.println("\nPayments with status " + status + ":");
            if (results.isEmpty()) {
                System.out.println("  (none)");
            } else {
                for (Payment p : results) {
                    System.out.println("  " + p.getTransactionId()
                            + " | " + p.getCurrency() + String.format("%.2f", p.getAmount())
                            + " | " + p.getClass().getSimpleName());
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status value.");
        }
    }

    // ------------------------------------------------------------------
    // Save log to file
    // ------------------------------------------------------------------
    private void saveLog() {
        logger.writeLog(processor.getPaymentHistory());
    }

    // ------------------------------------------------------------------
    // Input helpers — Scanner usage
    // ------------------------------------------------------------------
    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
