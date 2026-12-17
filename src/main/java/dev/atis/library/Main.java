package dev.atis.library;

import dev.atis.library.exception.BookNotAvailableException;
import dev.atis.library.exception.LoanLimitExceededException;
import dev.atis.library.exception.NotFoundException;
import dev.atis.library.model.AdultMember;
import dev.atis.library.model.Book;
import dev.atis.library.model.Genre;
import dev.atis.library.model.LateFeeRule;
import dev.atis.library.model.Loan;
import dev.atis.library.model.Member;
import dev.atis.library.model.SeniorMember;
import dev.atis.library.model.StudentMember;
import dev.atis.library.repository.InMemoryBookRepository;
import dev.atis.library.service.LoanAudit;
import dev.atis.library.service.LoanService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

public class Main {

    public static void main(String[] args) throws BookNotAvailableException, LoanLimitExceededException {
        InMemoryBookRepository books = new InMemoryBookRepository();
        books.addBooks(
                book("9780134685991", "Effective Java", "Joshua Bloch", 2018, Genre.TECHNOLOGY),
                book("9780132350884", "Clean Code", "Robert C. Martin", 2008, Genre.TECHNOLOGY),
                book("9780134494166", "Clean Architecture", "Robert C. Martin", 2017, Genre.TECHNOLOGY),
                book("9780201633610", "Design Patterns", "Erich Gamma", 1994, Genre.TECHNOLOGY),
                book("9780547928227", "The Hobbit", "J. R. R. Tolkien", 1937, Genre.FICTION),
                book("9780553380163", "A Brief History of Time", "Stephen Hawking", 1988, Genre.SCIENCE),
                book("9780345539434", "Cosmos", "Carl Sagan", 1980, Genre.SCIENCE)
        );
        LoanService loans = new LoanService(books);

        Member sam = new StudentMember("Sam", "sam@uni.edu");
        Member anna = new AdultMember("Anna", "anna@example.com");
        Member sid = new SeniorMember("Sid", "sid@example.com");
        LocalDate checkoutDay = LocalDate.of(2026, 2, 1);

        System.out.println("=== Members ===");
        for (Member member : new Member[] {sam, anna, sid}) {
            System.out.println(member.name() + ": max " + member.maxActiveLoans() + " loans, "
                    + member.loanPeriodDays() + " days");
        }

        System.out.println("=== Checkout ===");
        Loan effectiveJavaLoan = loans.checkout(sam, "9780134685991", checkoutDay);
        System.out.println(sam.name() + " borrowed " + effectiveJavaLoan.book() + ", due " + effectiveJavaLoan.dueOn());

        try {
            loans.checkout(anna, "9780134685991", checkoutDay);
        } catch (BookNotAvailableException e) {
            System.out.println("Not available: " + e.isbn());
        }

        try {
            loans.checkout(anna, "0000000000000", checkoutDay);
        } catch (NotFoundException e) {
            System.out.println("Not found: " + e.getClass().getSimpleName());
        }

        loans.checkout(sam, "9780132350884", checkoutDay);
        loans.checkout(sam, "9780134494166", checkoutDay);
        System.out.println("Sam active loans: " + loans.activeLoans(sam));

        try {
            loans.checkout(sam, "9780201633610", checkoutDay);
        } catch (LoanLimitExceededException e) {
            System.out.println("Limit exceeded: Sam may borrow " + e.limit());
        }

        System.out.println("=== Return ===");
        Loan returned = loans.returnBook("9780134685991", LocalDate.of(2026, 2, 27));
        System.out.println("Late fee: " + returned.lateFeeInCents()
                + " (returned: " + returned.returnedOn().isPresent() + ")");

        Loan returnedLate = loans.returnBook("9780132350884", LocalDate.of(2026, 4, 1));
        System.out.println("Late fee: " + returnedLate.lateFeeInCents());

        try {
            loans.returnBook("9780547928227", LocalDate.of(2026, 4, 1));
        } catch (IllegalStateException e) {
            System.out.println("Return rejected: " + e.getClass().getSimpleName());
        }

        LateFeeRule doubled = new LateFeeRule() {
            @Override
            public long feeInCents(long daysLate) {
                return daysLate * 100;
            }
        };
        System.out.println("Custom rule, 3 days: " + doubled.feeInCents(3));

        System.out.println("=== Lookup and order ===");
        for (String isbn : new String[] {"0000000000000", "9780547928227"}) {
            Optional<Book> found = books.findByIsbn(isbn);
            System.out.println(found.isPresent() ? found.get().title() : "not found");
        }

        Book[] sorted = books.toArray();
        Arrays.sort(sorted);
        String titles = "";
        for (int i = 0; i < sorted.length; i++) {
            if (i > 0) {
                titles += " | ";
            }
            titles += sorted[i].title();
        }
        System.out.println(titles);

        Arrays.sort(sorted, Book.BY_YEAR_THEN_TITLE);
        System.out.println("Oldest: " + sorted[0].title() + ", newest: " + sorted[sorted.length - 1].title());

        System.out.println("=== Audit ===");
        try (LoanAudit a = new LoanAudit("A", false); LoanAudit b = new LoanAudit("B", true)) {
            a.record("checked");
            throw new IllegalStateException("body failed");
        } catch (IllegalStateException e) {
            System.out.println("Primary: " + e.getMessage());
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.println("Suppressed: " + suppressed.getMessage());
            }
        }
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