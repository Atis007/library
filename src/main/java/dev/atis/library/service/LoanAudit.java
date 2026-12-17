package dev.atis.library.service;

import java.util.Objects;

public class LoanAudit implements AutoCloseable {
    private final String name;
    private final boolean failOnClose;

    public LoanAudit(String name, boolean failOnClose) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.failOnClose = failOnClose;

        System.out.println("audit " + name + " opened");
    }

    public void record(String message) {
        Objects.requireNonNull(message, "message must not be null");
        System.out.println(name + ": " + message);
    }

    @Override
    public void close() {
        System.out.println("audit " + name + " closed");
        if (failOnClose) {
            throw new IllegalStateException("close failed: " + name);
        }
    }
}