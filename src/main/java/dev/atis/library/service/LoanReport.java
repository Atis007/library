package dev.atis.library.service;

import dev.atis.library.model.Loan;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class LoanReport {
    private LoanReport() {}

    public static String format(List<Loan> loans, LocalDate today) {
        Objects.requireNonNull(loans, "loans must not be null");
        Objects.requireNonNull(today, "today must not be null");

        StringBuilder report = new StringBuilder();
        report.append("Loans on ").append(today)
                .append(" (").append(loans.size()).append(")");

        int number = 1;
        for (Loan loan : loans) {
            report.append("\n")
                    .append(number).append(". ")
                    .append(loan.member().name()).append(" | ")
                    .append(loan.book().title()).append(" | due ")
                    .append(loan.dueOn()).append(" | ")
                    .append(loan.status(today));
            number++;
        }

        return report.toString();
    }
}