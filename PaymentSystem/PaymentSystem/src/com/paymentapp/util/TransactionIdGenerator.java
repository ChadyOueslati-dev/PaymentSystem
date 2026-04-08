package com.paymentapp.util;

import java.util.UUID;

/**
 * Utility class to generate unique transaction IDs.
 * Uses java.util.UUID (internet resource / Java standard library).
 *
 * Demonstrates: Static methods and utility classes.
 */
public class TransactionIdGenerator {

    private TransactionIdGenerator() {
        // Utility class — prevent instantiation
    }

    /**
     * Generates a short, unique transaction ID in the format TXN-XXXXXXXX.
     */
    public static String generate() {
        String uuid = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return "TXN-" + uuid.substring(0, 8);
    }
}
