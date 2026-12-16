package dev.atis.library;

import dev.atis.library.model.Book;
import dev.atis.library.model.Genre;
import dev.atis.library.model.LoanStatus;

public class Main {

    public static void main(String[] args) {
        System.out.println("--- Genre: constants ---");
        for (Genre genre : Genre.values()) {
            System.out.println(genre + " -> " + genre.getDisplayName());
        }

        System.out.println();
        System.out.println("--- Genre: round trip ---");
        for (Genre genre : Genre.values()) {
            Genre found = Genre.fromDisplayName(genre.getDisplayName());
            System.out.println(genre.getDisplayName() + " found: " + (found == genre));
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
    }

    private static void lookup(String name) {
        try {
            System.out.println("\"" + name + "\" -> " + Genre.fromDisplayName(name));
        } catch (IllegalArgumentException | NullPointerException e) {
            System.out.println("\"" + name + "\" -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

}