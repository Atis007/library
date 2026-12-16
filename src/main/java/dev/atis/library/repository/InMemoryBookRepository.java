package dev.atis.library.repository;

import dev.atis.library.model.Book;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

public class InMemoryBookRepository implements Iterable<Book>, BookRepository {

    private Book[] books = new Book[4];
    private int sizeUsed = 0;

    @Override
    public void addBook(Book book) {
        Objects.requireNonNull(book, "book must not be null");

        for (int i = 0; i < sizeUsed; i++) {
            if (Objects.equals(book.isbn(), books[i].isbn())) {
                throw new IllegalArgumentException("Book already exists");
            }
        }

        if (sizeUsed == books.length) {
            Book[] bigger = new Book[sizeUsed * 2];
            System.arraycopy(books, 0, bigger, 0, sizeUsed);
            books = bigger;
        }

        books[sizeUsed++] = book;
    }

    public void addBooks(Book... newBooks) {
        Objects.requireNonNull(newBooks, "books must not be null");
        for (Book book : newBooks) {
            addBook(book);
        }
    }

    @Override
    public int size() {
        return sizeUsed;
    }

    public Book get(int index) {
        if (index < 0 || index >= sizeUsed) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        return books[index];
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        Objects.requireNonNull(isbn, "isbn must not be null");

        for (Book book : this) {
            if (Objects.equals(book.isbn(), isbn)) {
                return Optional.of(book);
            }
        }
        return Optional.empty();
    }

    public Book[] toArray() {
        Book[] newBooks = new Book[sizeUsed];
        System.arraycopy(books, 0, newBooks, 0, sizeUsed);
        return newBooks;
    }

    @Override
    public Iterator<Book> iterator() {
        return new BookIterator();
    }

    private class BookIterator implements Iterator<Book> {
        private int index = 0;

        @Override
        public boolean hasNext() {
            return index < sizeUsed;
        }

        @Override
        public Book next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return books[index++];
        }
    }
}