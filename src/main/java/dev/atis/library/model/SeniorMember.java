package dev.atis.library.model;

public final class SeniorMember extends Member {
    public SeniorMember(String name, String email) {
        super(name, email);
    }

    @Override
    public int maxActiveLoans() {
        return 8;
    }

    @Override
    public int loanPeriodDays() {
        return 28;
    }

    @Override
    public LateFeeRule lateFeeRule() {
        return StandardLateFee.NONE;
    }
}
