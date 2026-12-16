package dev.atis.library;

import dev.atis.library.model.Book;
import dev.atis.library.model.Genre;
import dev.atis.library.model.Loan;
import dev.atis.library.model.LoanStatus;
import dev.atis.library.model.Member;
import dev.atis.library.repository.InMemoryBookRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Library ===");
        Book effectiveJava = book("9780134685991", "Effective Java", "Joshua Bloch", 2018, Genre.TECHNOLOGY);
        InMemoryBookRepository inMemoryBookRepository = new InMemoryBookRepository();
        inMemoryBookRepository.addBooks(
                effectiveJava,
                book("9780132350884", "Clean Code", "Robert C. Martin", 2008, Genre.TECHNOLOGY),
                book("9780134494166", "Clean Architecture", "Robert C. Martin", 2017, Genre.TECHNOLOGY),
                book("9780201633610", "Design Patterns", "Erich Gamma", 1994, Genre.TECHNOLOGY),
                book("9780547928227", "The Hobbit", "J. R. R. Tolkien", 1937, Genre.FICTION),
                book("9780553380163", "A Brief History of Time", "Stephen Hawking", 1988, Genre.SCIENCE),
                book("9780345539434", "Cosmos", "Carl Sagan", 1980, Genre.SCIENCE)
        );
        System.out.println("Size: " + inMemoryBookRepository.size());

        try {
            inMemoryBookRepository.addBook(book("9780134685991", "Effective Java", "Joshua Bloch", 2018, Genre.TECHNOLOGY));
        } catch (IllegalArgumentException e) {
            System.out.println("Duplicate rejected: " + e.getClass().getSimpleName());
        }

        int n = 1;
        for (Book book : inMemoryBookRepository) {
            System.out.println(n + ". " + book);
            n++;
        }

        System.out.println("=== Sorted by year ===");
        Book[] sorted = inMemoryBookRepository.toArray();
        Arrays.sort(sorted, new Comparator<Book>() {
            @Override
            public int compare(Book a, Book b) {
                return Integer.compare(a.year(), b.year());
            }
        });
        String years = "";
        for (int i = 0; i < sorted.length; i++) {
            if (i > 0) {
                years += " ";
            }
            years += sorted[i].year();
        }
        System.out.println(years);

        System.out.println("=== References ===");
        Member alice = new Member("Alice", "alice@example.com");
        Member sameAlice = alice;
        sameAlice.changeEmail("alice@library.org");
        System.out.println(alice);

        replace(alice);
        System.out.println(alice.name());

        Member carol = new Member("Carol");
        System.out.println("Carol has id " + carol.id());

        String literalIsbn = "9780134685991";
        String newIsbn = new String("9780134685991");
        System.out.println(literalIsbn == newIsbn);
        System.out.println(literalIsbn.equals(newIsbn));

        Integer x = 127;
        Integer y = 127;
        System.out.println(x == y);
        Integer p = 128;
        Integer q = 128;
        System.out.println(p == q);

        System.out.println("=== Loan ===");
        Loan loan = new Loan(alice, effectiveJava, LocalDate.of(2026, 1, 5));
        System.out.println("Due: " + loan.dueOn());
        System.out.println(loan.status(LocalDate.of(2026, 1, 10)));
        System.out.println(loan.status(LocalDate.of(2026, 1, 25)));

        loan.markReturned(LocalDate.of(2026, 1, 20));
        System.out.println("Returned: " + loan.returnedOn());

        LoanStatus status = loan.status(LocalDate.of(2026, 1, 25));
        System.out.println(status + " open=" + status.isOpen());

        try {
            loan.markReturned(LocalDate.of(2026, 1, 21));
        } catch (IllegalStateException e) {
            System.out.println("Second return rejected: " + e.getClass().getSimpleName());
        }
    }

    static void replace(Member m) {
        m = new Member("Bob");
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
}