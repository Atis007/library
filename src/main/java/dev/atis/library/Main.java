package dev.atis.library;

import dev.atis.library.model.*;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {
        System.out.println("--- Genre: constants ---");
        for (Genre genre : Genre.values()) {
            System.out.println(genre + " -> " + genre.displayName());
        }

        System.out.println();
        System.out.println("--- Genre: round trip ---");
        for (Genre genre : Genre.values()) {
            Genre found = Genre.fromDisplayName(genre.displayName());
            System.out.println(genre + " found: " + (found == genre));
        }

        System.out.println();
        System.out.println("--- Genre: failing lookups ---");
        lookup("Science");
        lookup("science");
        lookup(" Science");
        lookup("Poetry");
        lookup("SCIENCE");
        lookup(null);

        System.out.println();
        System.out.println("--- LoanStatus ---");
        for (LoanStatus status : LoanStatus.values()) {
            System.out.println(status + " open: " + status.isOpen());
        }

        System.out.println();
        System.out.println("--- Book ---");
        Book effectiveJava = new Book.Builder()
                .isbn("9780134685991")
                .title("Effective Java")
                .author("Joshua Bloch")
                .year(2018)
                .genre(Genre.TECHNOLOGY)
                .build();
        System.out.println(effectiveJava);

        System.out.println();
        System.out.println("--- Member: creation ---");
        Member anna = new Member("Anna", "anna@example.com");
        Member bela = new Member("Bela");
        Member cili = new Member("Cili", "   ");
        System.out.println(anna);
        System.out.println(bela);
        System.out.println(cili);

        System.out.println();
        System.out.println("--- Member: failing creation ---");
        createMember(null, "x@example.com");
        createMember("   ", "x@example.com");
        createMember("Erik", null);

        System.out.println();
        System.out.println("--- Member: id not used up by failed creation ---");
        Member dani = new Member("Dani");
        System.out.println(dani);

        System.out.println();
        System.out.println("--- Member: changeEmail ---");
        anna.changeEmail("");
        System.out.println(anna);
        anna.changeEmail("anna.new@example.com");
        System.out.println(anna);

        System.out.println();
        System.out.println("--- Member: equals ---");
        System.out.println("anna equals anna: " + anna.equals(anna));
        System.out.println("anna equals bela: " + anna.equals(bela));

        System.out.println();
        System.out.println("--- Loan: dates ---");
        Loan loan = new Loan(anna, effectiveJava, LocalDate.of(2026, 12, 1));
        System.out.println("loanedOn: " + loan.loanedOn());
        System.out.println("dueOn: " + loan.dueOn());
        System.out.println("returnedOn: " + loan.returnedOn());

        System.out.println();
        System.out.println("--- Loan: status while out ---");
        printStatus(loan, LocalDate.of(2026, 12, 10));
        printStatus(loan, LocalDate.of(2026, 12, 15));
        printStatus(loan, LocalDate.of(2026, 12, 16));

        System.out.println();
        System.out.println("--- Loan: failing markReturned ---");
        markReturned(loan, LocalDate.of(2026, 11, 30));
        markReturned(loan, null);

        System.out.println();
        System.out.println("--- Loan: markReturned ---");
        markReturned(loan, LocalDate.of(2026, 12, 16));
        System.out.println("returnedOn: " + loan.returnedOn());
        printStatus(loan, LocalDate.of(2026, 12, 20));
        printStatus(loan, LocalDate.of(2026, 12, 5));
        markReturned(loan, LocalDate.of(2026, 12, 17));

        System.out.println();
        System.out.println("--- Loan: returned on the day of borrowing ---");
        Loan sameDay = new Loan(bela, effectiveJava, LocalDate.of(2026, 12, 1));
        markReturned(sameDay, LocalDate.of(2026, 12, 1));
        printStatus(sameDay, LocalDate.of(2026, 12, 1));
    }

    private static void createMember(String name, String email) {
        try {
            System.out.println(new Member(name, email));
        } catch (IllegalArgumentException | NullPointerException e) {
            System.out.println("\"" + name + "\", \"" + email + "\" -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static void lookup(String name) {
        try {
            System.out.println("\"" + name + "\" -> " + Genre.fromDisplayName(name));
        } catch (IllegalArgumentException | NullPointerException e) {
            System.out.println("\"" + name + "\" -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static void printStatus(Loan loan, LocalDate today) {
        System.out.println("status on " + today + ": " + loan.status(today));
    }

    private static void markReturned(Loan loan, LocalDate date) {
        try {
            loan.markReturned(date);
            System.out.println("markReturned(" + date + ") -> ok");
        } catch (IllegalArgumentException | IllegalStateException | NullPointerException e) {
            System.out.println("markReturned(" + date + ") -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

}