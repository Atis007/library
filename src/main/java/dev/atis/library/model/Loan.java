package dev.atis.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

public class Loan {

    private final Member member;
    private final Book book;
    private final LocalDate loanDate;
    private LocalDate returnedOn;

    public Loan(Member member, Book book, LocalDate loanDate) {
        Objects.requireNonNull(member, "member must not be null");
        Objects.requireNonNull(book, "book must not be null");
        Objects.requireNonNull(loanDate, "loanDate must not be null");

        this.member = member;
        this.book = book;
        this.loanDate = loanDate;
    }

    public Member member() {
        return member;
    }

    public Book book() {
        return book;
    }

    public LocalDate loanedOn() {
        return loanDate;
    }

    public LocalDate dueOn() {
        return loanDate.plusDays(member.loanPeriodDays());
    }

    public Optional<LocalDate> returnedOn() {
        return Optional.ofNullable(returnedOn);
    }

    public void markReturned(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        if (returnedOn != null) {
            throw new IllegalStateException("Loan is already returned");
        }

        if (date.isBefore(loanDate)) {
            throw new IllegalArgumentException("Return date must not be before loan date");
        }

        returnedOn = date;
    }

    public LoanStatus status(LocalDate today) {
        Objects.requireNonNull(today, "today's date must not be null");

        if (returnedOn != null) {
            return LoanStatus.RETURNED;
        }

        if (today.isAfter(dueOn())) {
            return LoanStatus.OVERDUE;
        }

        return LoanStatus.ACTIVE;
    }

    public long lateFeeInCents() {
        if (returnedOn == null) {
            throw new IllegalStateException("Loan is not returned yet");
        }
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueOn(), returnedOn));
        return member.lateFeeRule().feeInCents(daysLate);
    }
}