package dev.atis.library.util;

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
        int sum = 0;
        int digit = 1;

        for (int i = 0; i < isbn.length(); i++) {
            char c = isbn.charAt(i);

            if (Character.isDigit(c)) {
                int value = Character.getNumericValue(c);
                value = digit % 2 == 0 ? value * 3 : value;
                sum += value;
                digit++;
            }
        }

        return sum % 10 == 0;
    }
}
