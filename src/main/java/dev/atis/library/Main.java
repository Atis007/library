package dev.atis.library;

import dev.atis.library.model.Genre;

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
    }

    private static void lookup(String name) {
        try {
            System.out.println("\"" + name + "\" -> " + Genre.fromDisplayName(name));
        } catch (IllegalArgumentException | NullPointerException e) {
            System.out.println("\"" + name + "\" -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}