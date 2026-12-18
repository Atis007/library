package dev.atis.library.util;

import dev.atis.library.model.Book;
import dev.atis.library.model.Genre;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;

public final class BookFilters {

    private BookFilters() {}

    public static Predicate<Book> genre(Genre genre) {
        Objects.requireNonNull(genre);
        return book -> book.genre() == genre;
    }

    public static Predicate<Book> after(int year) {
        return book -> book.year() > year;
    }

    public static Predicate<Book> titleContains(String text) {
        Objects.requireNonNull(text);
        String stripped = text.strip();
        String lowerCased = stripped.toLowerCase(Locale.ROOT);
        return book -> book.title().toLowerCase(Locale.ROOT).contains(lowerCased);
    }

    public static Predicate<Book> authorContains(String text) {
        Objects.requireNonNull(text);
        String stripped = text.strip();
        String lowerCased = stripped.toLowerCase(Locale.ROOT);
        return book -> book.author().toLowerCase(Locale.ROOT).contains(lowerCased);
    }
}