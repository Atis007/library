package dev.atis.library.model;

public final class StudentMember extends Member {
    public StudentMember(String name, String email) {
        super(name, email);
    }

    @Override
    public int maxActiveLoans() {
        return 3;
    }

    @Override
    public int loanPeriodDays() {
        return 21;
    }

    @Override
    public LateFeeRule lateFeeRule() {
        return StandardLateFee.CAPPED;
    }
}
