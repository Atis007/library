package dev.atis.library.model;

public enum LoanStatus {
    ACTIVE, RETURNED, OVERDUE;

    public boolean isOpen() {
        return switch (this) {
            case ACTIVE, OVERDUE -> true;
            case RETURNED -> false;
        };
    }
}
