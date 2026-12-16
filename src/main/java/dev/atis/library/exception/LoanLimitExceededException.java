package dev.atis.library.exception;

// Thrown when a member who already has the maximum number of open loans asks for one more
public class LoanLimitExceededException extends Exception {
    private final int limit;

    public LoanLimitExceededException(int limit) {
        super("Loan limit exceeded: " + limit);
        this.limit = limit;
    }

    public int limit() {
        return limit;
    }
}
