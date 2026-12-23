package dev.atis.library.service;

import dev.atis.library.model.Book;
import dev.atis.library.model.Loan;
import dev.atis.library.model.LoanStatus;
import dev.atis.library.model.Member;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public final class LoanAnalytics {

    private LoanAnalytics() {
    }

    public static Map<Boolean, List<Loan>> splitOverdue(Collection<Loan> loans, LocalDate today) {
        return loans.stream()
                .collect(Collectors.partitioningBy(loan -> loan.status(today) == LoanStatus.OVERDUE));
    }

    public static boolean anyOverdue(Collection<Loan> loans, LocalDate today) {
        return loans.stream()
                .anyMatch(loan -> loan.status(today) == LoanStatus.OVERDUE);
    }

    public static long totalLateFeeInCents(Collection<Loan> loans) {
        return loans.stream()
                .filter(loan -> loan.returnedOn().isPresent())
                .mapToLong(Loan::lateFeeInCents)
                .sum();
    }

    public static List<String> topBorrowed(Collection<Loan> loans, int n) {
        if (n < 0) {
            throw new IllegalArgumentException();
        }

        if (n == 0) {
            return List.of();
        }

        Map<String, Long> counts = loans.stream()
                .collect(Collectors.groupingBy(loan -> loan.book().title(), TreeMap::new, Collectors.counting()));

        return counts.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(n)
                .map(Map.Entry::getKey)
                .toList();
    }

    public static List<Member> membersWithoutLoans(Collection<Member> members, Collection<Loan> loans) {
        return members.stream()
                .filter(member -> loans.stream().noneMatch(loan -> loan.member().equals(member)))
                .toList();
    }
}