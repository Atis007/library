package dev.atis.library.model;

public enum StandardLateFee implements LateFeeRule {
    NONE(_ -> 0),
    FLAT_PER_DAY(daysLate -> 50 * daysLate),
    CAPPED(daysLate -> Math.min(50 * daysLate, 1000));

    private final LateFeeRule rule;

    StandardLateFee(LateFeeRule rule) {
        this.rule = rule;
    }

    @Override
    public long feeInCents(long daysLate) {
        return rule.feeInCents(daysLate);
    }
}