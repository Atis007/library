package dev.atis.library.service;

import dev.atis.library.model.Book;
import dev.atis.library.model.Genre;
import dev.atis.library.repository.Repository;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static dev.atis.library.util.BookFilters.authorContains;
import static dev.atis.library.util.BookFilters.titleContains;

public class CatalogService {

    private final Repository<Book, String> books;
    public CatalogService(Repository<Book, String> books) {
        this.books = books;
    }

    public List<Book> find(Predicate<Book> filter) {
        return books.findAll().stream()
                .filter(filter)
                .sorted(Comparator.comparing(Book::title))
                .toList();
    }

    public List<Book> search(String text) {
        String stripped = text.strip();
        if(stripped.isEmpty()) throw new IllegalArgumentException();

        return find(titleContains(stripped).or(authorContains(stripped)));
    }

    public Map<Genre, Long> countByGenre() {
        return books.findAll().stream()
                .collect(Collectors.groupingBy(Book::genre, TreeMap::new, Collectors.counting()));
    }

    public Map<String, List<String>> titlesByAuthor() {
        return books.findAll().stream()
                .sorted(Comparator.comparing(Book::title))
                .collect(Collectors.groupingBy(Book::author, TreeMap::new,
                        Collectors.mapping(Book::title, Collectors.toList()
                        )));
    }

    public Map<String, Integer> latestYearByAuthor() {
        return books.findAll().stream()
                .collect(Collectors.toMap(Book::author, Book::year, Integer::max, TreeMap::new));
    }

    public Optional<Book> oldest() {
        return books.findAll().stream()
                .min(Comparator.comparing(Book::year).thenComparing(Book::title));
    }

    public String titleList(Genre genre) {
        return books.findAll().stream()
                .filter(book -> book.genre() == genre)
                .map(Book::title)
                .sorted()
                .collect(Collectors.joining(", ", "[", "]"));
    }
}