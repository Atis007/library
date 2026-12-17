package dev.atis.library.service;

import dev.atis.library.exception.BookNotAvailableException;
import dev.atis.library.exception.LoanLimitExceededException;
import dev.atis.library.model.Book;
import dev.atis.library.model.Loan;
import dev.atis.library.model.Member;
import dev.atis.library.repository.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class LoanService {

    private final Repository<Book, String> books;
    private final List<Loan> loans = new ArrayList<>();

    public LoanService(Repository<Book, String> books) {
        this.books = Objects.requireNonNull(books, "books must not be null");
    }

    public Loan checkout(Member member, String isbn, LocalDate today) throws BookNotAvailableException, LoanLimitExceededException {
        Objects.requireNonNull(isbn, "ISBN must not be null");
        Objects.requireNonNull(member, "member must not be null");
        Objects.requireNonNull(today, "today must not be null");

        Book book = books.requireByKey(isbn);

        if (findOpenLoan(isbn).isPresent()) {
            throw new BookNotAvailableException(isbn);
        }

        if (activeLoans(member) >= member.maxActiveLoans()) {
            throw new LoanLimitExceededException(member.maxActiveLoans());
        }

        Loan loan = new Loan(member, book, today);
        loans.add(loan);
        return loan;
    }

    public int activeLoans(Member member) {
        Objects.requireNonNull(member, "member must not be null");

        int active = 0;
        for (Loan loan : loans) {
            if (loan.member().equals(member) && loan.returnedOn().isEmpty()) {
                active++;
            }
        }
        return active;
    }

    public Loan returnBook(String isbn, LocalDate today) {
        Objects.requireNonNull(isbn, "ISBN must not be null");
        Objects.requireNonNull(today, "today must not be null");

        Optional<Loan> openLoan = findOpenLoan(isbn);
        if (openLoan.isEmpty()) {
            throw new IllegalStateException("No open loan for ISBN " + isbn);
        }

        Loan loan = openLoan.get();
        loan.markReturned(today);
        return loan;
    }

    private Optional<Loan> findOpenLoan(String isbn) {
        for (Loan loan : loans) {
            if (isbn.equals(loan.book().key()) && loan.returnedOn().isEmpty()) {
                return Optional.of(loan);
            }
        }
        return Optional.empty();
    }
}
