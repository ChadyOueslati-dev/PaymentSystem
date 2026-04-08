package com.paymentapp.model;

/**
 * Implemented by all payment types so the FileLogger can write a consistent log.
 */
public interface Loggable {

    /**
     * Returns a formatted string suitable for writing to a log file or console.
     */
    String toLogEntry();
}
