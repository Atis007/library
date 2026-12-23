package dev.atis.library.model;

import java.util.Arrays;
import java.util.Objects;

public enum Genre {
    FICTION("Fiction"), SCIENCE("Science"), HISTORY("History"),
    TECHNOLOGY("Technology"), CHILDREN("Children");

    private final String displayName;

    Genre(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static Genre fromDisplayName(String displayName) {
        Objects.requireNonNull(displayName, "displayName must not be null");

        String stripped = displayName.strip();

        return Arrays.stream(Genre.values())
                .filter(genre -> genre.displayName().equalsIgnoreCase(stripped))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown genre: " + displayName));
    }
}