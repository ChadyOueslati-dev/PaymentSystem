package com.paymentapp;

import com.paymentapp.model.*;
import com.paymentapp.service.PaymentProcessor;
import com.paymentapp.ui.ConsoleMenu;
import com.paymentapp.util.FileLogger;
import com.paymentapp.util.TransactionIdGenerator;


public class Main {

    public static void main(String[] args) {
        PaymentProcessor processor = new PaymentProcessor();
        FileLogger logger = new FileLogger("payment_log.txt");

        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            runDemo(processor, logger);
        } else {
            ConsoleMenu menu = new ConsoleMenu(processor, logger);
            menu.start();
        }
    }


    private static void runDemo(PaymentProcessor processor, FileLogger logger) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  Payment Processing System — DEMO MODE       ║");
        System.out.println("║  B202 Advanced Programming | Gisma University ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // ─── 1. CREATE PAYMENTS (Constructors, Encapsulation) ─────────────────
        System.out.println("=== Step 1: Creating Payments ===");

        CreditCardPayment cc = new CreditCardPayment(
                TransactionIdGenerator.generate(),
                150.00, "EUR",
                "Alice Müller", "4111111111111234", "VISA");

        PayPalPayment pp = new PayPalPayment(
                TransactionIdGenerator.generate(),
                75.50, "EUR",
                "bob@example.com", true);

        BankTransferPayment bt = new BankTransferPayment(
                TransactionIdGenerator.generate(),
                500.00, "EUR",
                "DE89370400440532013000",
                "DE75512108001245126199",
                "Invoice #INV-2026-042");

        // Payment with invalid amount — to trigger custom exception
        CreditCardPayment badPayment = new CreditCardPayment(
                TransactionIdGenerator.generate(),
                -20.00, "EUR",
                "Charlie Brown", "5500005555555559", "Mastercard");

        // ─── 2. ADD TO PROCESSOR (ArrayList + HashMap) ────────────────────────
        System.out.println("\n=== Step 2: Adding Payments to Processor ===");
        processor.addPayment(cc);
        processor.addPayment(pp);
        processor.addPayment(bt);
        processor.addPayment(badPayment);

        // ─── 3. PROCESS ALL (Polymorphism, Exception Handling) ────────────────
        System.out.println("\n=== Step 3: Processing All Pending Payments ===");
        System.out.println("(Polymorphic loop — each payment type handles itself differently)\n");
        processor.processAllPending();

        // ─── 4. VIEW SUMMARY (Collections, toString) ──────────────────────────
        processor.printSummary();

        // ─── 5. REFUND (instanceof + downcast, Refundable interface) ──────────
        System.out.println("=== Step 5: Refunding PayPal Payment ===");
        processor.refundPayment(pp.getTransactionId(), "Customer changed mind");

        System.out.println("\n=== Step 5b: Attempting refund on Bank Transfer (not Refundable) ===");
        processor.refundPayment(bt.getTransactionId(), "Should fail gracefully");

        // ─── 6. FILTER BY STATUS (ArrayList, getByStatus) ─────────────────────
        System.out.println("\n=== Step 6: Filter — COMPLETED payments ===");
        processor.getByStatus(PaymentStatus.COMPLETED).forEach(p ->
                System.out.println("  ✔ " + p.getTransactionId() + " | " + p.getClass().getSimpleName()));

        System.out.println("\n=== Step 6b: Filter — FAILED payments ===");
        processor.getByStatus(PaymentStatus.FAILED).forEach(p ->
                System.out.println("  ✘ " + p.getTransactionId() + " | " + p.getClass().getSimpleName()));

        // ─── 7. AUDIT LOG (Loggable interface) ────────────────────────────────
        processor.printAuditLog();

        // ─── 8. FILE I/O (BufferedWriter) ───────────────────────
        System.out.println("=== Step 8: Writing log to file (File I/O) ===");
        logger.writeLog(processor.getPaymentHistory());

        System.out.println("\n✅ Demo complete. All OOP concepts demonstrated.");
        System.out.println("   Check 'payment_log.txt' for the persisted log.\n");
    }
}
