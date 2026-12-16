package dev.atis.library.model;

public final class AdultMember extends Member {
    public AdultMember(String name, String email) {
        super(name, email);
    }

    @Override
    public int maxActiveLoans() {
        return 5;
    }

    @Override
    public int loanPeriodDays() {
        return 14;
    }

    @Override
    public LateFeeRule lateFeeRule() {
        return StandardLateFee.FLAT_PER_DAY;
    }
}
