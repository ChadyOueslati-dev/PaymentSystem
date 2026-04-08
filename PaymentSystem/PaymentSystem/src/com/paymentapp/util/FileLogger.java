package com.paymentapp.util;

import com.paymentapp.model.Loggable;
import com.paymentapp.model.Payment;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utility class for writing payment logs to a file.
 *
 * Demonstrates: File I/O
 * Also demonstrates:
 *  - try-catch-finally for resource management
 *  - IOException handling
 */
public class FileLogger {

    private final String logFilePath;

    public FileLogger(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    /**
     * Writes all payment log entries to a text file.
     * @param payments List of all payments (any that implement Loggable are written)
     */
    public void writeLog(List<Payment> payments) {
        // BufferedWriter with FileWriter
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(logFilePath, true))) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            bw.write("=== Payment System Log — " + LocalDateTime.now().format(fmt) + " ===");
            bw.newLine();

            for (Payment payment : payments) {
                if (payment instanceof Loggable) {
                    bw.write(((Loggable) payment).toLogEntry());
                    bw.newLine();
                }
            }

            bw.write("=== End of log ===");
            bw.newLine();
            bw.newLine();

            System.out.println("✔ Log written to: " + logFilePath);

        } catch (IOException e) {
            // IOException handling
            System.out.println("✘ Error writing log file: " + e.getMessage());
        }
    }

    /**
     * Appends a single line to the log file.
     */
    public void appendLine(String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(logFilePath, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("✘ Error appending to log: " + e.getMessage());
        }
    }

    public String getLogFilePath() {
        return logFilePath;
    }
}
