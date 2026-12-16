package dev.atis.library.exception;

import java.util.Objects;

// Thrown when a book is asked for while it is out
public class BookNotAvailableException extends Exception {
    private final String isbn;

    public BookNotAvailableException(String isbn) {
        Objects.requireNonNull(isbn, "isbn must not be null");

        super("Book with ISBN " + isbn + " is not available");
        this.isbn = isbn;
    }

    public String isbn() {
        return isbn;
    }
}
