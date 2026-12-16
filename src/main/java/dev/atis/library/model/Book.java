package dev.atis.library.model;

import java.util.Objects;

public final class Book {
    private final String isbn;
    private final String title;
    private final String author;
    private final int year;
    private final Genre genre;

    private Book(String isbn, String title, String author, int year, Genre genre) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
    }

    public String isbn() {
        return isbn;
    }

    public String title() {
        return title;
    }

    public String author() {
        return author;
    }

    public int year() {
        return year;
    }

    public Genre genre() {
        return genre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book other)) {
            return false;
        }
        return isbn.equals(other.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return "\"" + title + "\" by " + author + " (" + year + ")";
    }

    public static class Builder {
        private String isbn;
        private String title;
        private String author;
        private int year;
        private Genre genre;

        public Builder isbn(String isbn) {
            this.isbn = Objects.requireNonNull(isbn, "isbn must not be null");
            return this;
        }

        public Builder title(String title) {
            this.title = Objects.requireNonNull(title, "title must not be null");
            return this;
        }

        public Builder author(String author) {
            this.author = Objects.requireNonNull(author, "author must not be null");
            return this;
        }

        public Builder year(int year) {
            if (year < 1450 || year > 2100) {
                throw new IllegalArgumentException("year must be between 1450 and 2100: " + year);
            }
            this.year = year;
            return this;
        }

        public Builder genre(Genre genre) {
            this.genre = Objects.requireNonNull(genre, "genre must not be null");
            return this;
        }

        public Book build() {
            if (isbn == null || title == null || author == null || year == 0 || genre == null) {
                throw new IllegalStateException("isbn, title, author, year and genre must be set");
            }
            return new Book(isbn, title, author, year, genre);
        }
    }
}