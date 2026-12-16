package dev.atis.library.model;

@FunctionalInterface
public interface LateFeeRule {
    long feeInCents(long daysLate);
}
