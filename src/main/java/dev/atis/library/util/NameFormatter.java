package dev.atis.library.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NameFormatter {
    private static final Pattern SURNAME_GIVEN = Pattern.compile("(\\p{L}+)\\s*,\\s*(\\p{L}+)");

    private NameFormatter() {}

    public static String toDisplayName(String name) {
        String stripped = name.strip();
        Matcher matcher = SURNAME_GIVEN.matcher(stripped);

        if (matcher.matches()) {
            return matcher.replaceFirst("$2 $1");
        }

        return stripped;
    }
}