package dev.atis.library.repository;


import dev.atis.library.exception.NotFoundException;
import dev.atis.library.model.Book;

import java.util.Optional;

public interface BookRepository {
    void addBook(Book book);
    Optional<Book> findByIsbn(String isbn);
    int size();
    default Book requireByIsbn(String isbn) {
        Optional<Book> book = findByIsbn(isbn);

        if(book.isEmpty()) {
            throw new NotFoundException("No book with ISBN " + isbn);
        }

        return book.get();
    }
}
