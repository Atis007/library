package dev.atis.library.service;

import dev.atis.library.model.Loan;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class LoanReport {
    private LoanReport() {}

    public static String format(List<Loan> loans, LocalDate today) {
        Objects.requireNonNull(loans, "loans must not be null");
        Objects.requireNonNull(today, "today must not be null");
        
        return "Loans on " + today + " (" + loans.size() + ")"
                + IntStream.range(0, loans.size())
                .mapToObj(i -> "\n" + (i + 1) + ". "
                        + loans.get(i).member().name() + " | "
                        + loans.get(i).book().title() + " | due "
                        + loans.get(i).dueOn() + " | "
                        + loans.get(i).status(today))
                .collect(Collectors.joining());
    }
}