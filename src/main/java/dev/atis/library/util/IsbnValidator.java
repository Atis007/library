package dev.atis.library.util;

import java.util.stream.IntStream;

public final class IsbnValidator {
    private IsbnValidator() {
    }

    public static boolean isValid(String isbn) {
        if (isbn == null) {
            return false;
        }

        // 13 digits, optionally separated by single hyphens or single spaces, never mixed
        if(!isbn.matches("\\d(-?\\d){12}|\\d( ?\\d){12}")) {
            return false;
        }

        return hasValidChecksum(isbn);
    }

    public static String normalize(String isbn) {
        String stripped = isbn.strip();

        if (!isValid(stripped)) {
            throw new IllegalArgumentException("Invalid ISBN: " + isbn);
        }

        return stripped.replace("-", "").replace(" ", "");
    }

    private static boolean hasValidChecksum(String isbn) {
        String digits = isbn.replace("-", "").replace(" ", "");

        int sum = IntStream.range(0, 12)
                .map(i -> Character.getNumericValue(digits.charAt(i)) * (i % 2 == 0 ? 1 : 3))
                .sum();

        return (sum + Character.getNumericValue(digits.charAt(12))) % 10 == 0;
    }
}
