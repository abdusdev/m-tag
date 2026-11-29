package com.aio.plate.pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Singleton pattern: written by hand, one instance for the whole application.
public final class AuditLogger {

    private static final AuditLogger INSTANCE = new AuditLogger();

    private final Logger log = LoggerFactory.getLogger("AUDIT");

    private AuditLogger() {}

    public static AuditLogger getInstance() {
        return INSTANCE;
    }

    public void record(String actor, String action) {
        log.info("actor={} action={}", clean(actor), clean(action));
    }

    // Line breaks in user input must not be able to fake extra log entries.
    private String clean(String value) {
        return String.valueOf(value).replaceAll("[\\r\\n]", " ");
    }
}
