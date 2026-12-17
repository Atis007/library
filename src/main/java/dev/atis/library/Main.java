package dev.atis.library;

import dev.atis.library.model.AdultMember;
import dev.atis.library.model.Book;
import dev.atis.library.model.Genre;
import dev.atis.library.model.Member;
import dev.atis.library.model.SeniorMember;
import dev.atis.library.model.StudentMember;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<Book> books = sampleBooks();
        Member sam = new StudentMember("Sam", "sam@uni.edu");
        Member anna = new AdultMember("Anna", "anna@example.com");
        Member sid = new SeniorMember("Sid", "sid@example.com");
        Member tom = new AdultMember("Tom", "tom@example.com");

        checkIdentifiable(books, sam);
    }

    private static void check(String label, Object actual, Object expected) {
        System.out.println(label + " = " + actual + " (expected: " + expected + ")");
    }

    private static Book book(String isbn, String title, String author, int year, Genre genre) {
        return new Book.Builder()
                .isbn(isbn)
                .title(title)
                .author(author)
                .year(year)
                .genre(genre)
                .build();
    }

    private static List<Book> sampleBooks() {
        return List.of(
                book("9780134685991", "Effective Java", "Joshua Bloch", 2018, Genre.TECHNOLOGY),
                book("9780132350884", "Clean Code", "Robert C. Martin", 2008, Genre.TECHNOLOGY),
                book("9780134494166", "Clean Architecture", "Robert C. Martin", 2017, Genre.TECHNOLOGY),
                book("9780201633610", "Design Patterns", "Erich Gamma", 1994, Genre.TECHNOLOGY),
                book("9780547928227", "The Hobbit", "J. R. R. Tolkien", 1937, Genre.FICTION),
                book("9780553380163", "A Brief History of Time", "Stephen Hawking", 1988, Genre.SCIENCE),
                book("9780345539434", "Cosmos", "Carl Sagan", 1980, Genre.SCIENCE)
        );
    }

    private static void checkIdentifiable(List<Book> books, Member sam) {
        System.out.println("=== Identifiable ===");
        check("Effective Java key()", books.get(0).key(), "9780134685991");
        check("Sam key()", sam.key(), 1);
    }
}