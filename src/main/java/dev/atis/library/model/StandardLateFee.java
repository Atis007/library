package dev.atis.library.model;

public enum StandardLateFee implements LateFeeRule {
    NONE {
        @Override
        public long feeInCents(long daysLate) {
            return 0;
        }
    },
    FLAT_PER_DAY {
        @Override
        public long feeInCents(long daysLate) {
            return 50 * daysLate;
        }
    },
    CAPPED {
        @Override
        public long feeInCents(long daysLate) {
            long fee = 50 * daysLate;
            return fee > 1000 ? 1000 : fee;
        }
    };
}
