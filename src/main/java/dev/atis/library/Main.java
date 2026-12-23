package dev.atis.library;

import dev.atis.library.model.AdultMember;
import dev.atis.library.model.Book;
import dev.atis.library.model.Genre;
import dev.atis.library.model.Member;
import dev.atis.library.model.SeniorMember;
import dev.atis.library.model.StudentMember;
import dev.atis.library.exception.NotFoundException;
import dev.atis.library.repository.InMemoryRepository;
import dev.atis.library.repository.Repository;
import dev.atis.library.exception.BookNotAvailableException;
import dev.atis.library.exception.LoanLimitExceededException;
import dev.atis.library.model.Loan;
import dev.atis.library.service.*;

import java.time.LocalDate;

import dev.atis.library.util.CatalogService;
import dev.atis.library.util.CollectionUtils;

import java.util.ArrayList;

import dev.atis.library.util.IsbnValidator;
import dev.atis.library.util.NameFormatter;

import java.util.List;
import java.util.Map;

import static dev.atis.library.util.BookFilters.*;

public class Main {

    public static void main(String[] args) throws LoanLimitExceededException, BookNotAvailableException {
        List<Book> books = sampleBooks();
        Member sam = new StudentMember("Sam", "sam@uni.edu");
        Member anna = new AdultMember("Anna", "anna@example.com");
        Member sid = new SeniorMember("Sid", "sid@example.com");
        Member tom = new AdultMember("Tom", "tom@example.com");

        checkIdentifiable(books, sam);
        checkRepository(books);
        checkLoanService(books, sam);
        checkCollectionUtils(books);
        checkIsbnValidator();
        checkBookBuilder();
        checkMemberAndGenre();
        checkNameFormatter();
        List<Loan> loans = loanFixture(books, sam, anna, sid);
        checkLoanReport(loans);
        checkCatalogIndex(books);
        checkWaitList(sam, anna);
        checkRecentSearches();
        checkBookFilters(books);
        checkCatalogService(books);
        checkLoanAnalytics(loans, sam, anna, sid, tom);
    }

    private static void checkLoanAnalytics(List<Loan> loans, Member sam, Member anna, Member sid, Member tom) {
        System.out.println("=== LoanAnalytics ===");
        LocalDate today = LocalDate.of(2026, 3, 1);

        Map<Boolean, List<Loan>> split = LoanAnalytics.splitOverdue(loans, today);
        check("splitOverdue true titles",
                split.get(true).stream().map(loan -> loan.book().title()).toList(), "[Cosmos]");
        check("splitOverdue false size", split.get(false).size(), 5);

        check("anyOverdue(loans, today)", LoanAnalytics.anyOverdue(loans, today), true);
        check("totalLateFeeCents(loans)", LoanAnalytics.totalLateFeeInCents(loans), 600);
        check("topBorrowed(loans, 2)", LoanAnalytics.topBorrowed(loans, 2), "[Effective Java, Clean Code]");
        check("topBorrowed(loans, 0)", LoanAnalytics.topBorrowed(loans, 0), "[]");

        try {
            LoanAnalytics.topBorrowed(loans, -1);
            check("topBorrowed(loans, -1)", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("topBorrowed(loans, -1)", e.getClass().getSimpleName(), "IllegalArgumentException");
        }

        check("membersWithoutLoans names",
                LoanAnalytics.membersWithoutLoans(List.of(sam, anna, sid, tom), loans).stream()
                        .map(Member::name).toList(),
                "[Tom]");
    }

    private static void checkCatalogService(List<Book> books) {
        System.out.println("=== CatalogService ===");
        CatalogService catalog = new CatalogService(repositoryOf(books));

        check("find(genre(TECHNOLOGY).and(after(2010)))",
                titles(catalog.find(genre(Genre.TECHNOLOGY).and(after(2010)))),
                "[Clean Architecture, Effective Java]");
        check("find(genre(SCIENCE).or(genre(FICTION)))",
                titles(catalog.find(genre(Genre.SCIENCE).or(genre(Genre.FICTION)))),
                "[A Brief History of Time, Cosmos, The Hobbit]");
        check("find(genre(TECHNOLOGY).negate().and(after(1950)))",
                titles(catalog.find(genre(Genre.TECHNOLOGY).negate().and(after(1950)))),
                "[A Brief History of Time, Cosmos]");

        check("search(\"CLEAN\")", titles(catalog.search("CLEAN")), "[Clean Architecture, Clean Code]");
        check("search(\"martin\")", titles(catalog.search("martin")), "[Clean Architecture, Clean Code]");
        check("search(\"sagan\")", titles(catalog.search("sagan")), "[Cosmos]");
        check("search(\"zzz\")", titles(catalog.search("zzz")), "[]");

        try {
            catalog.search("  ");
            check("search(\"  \")", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("search(\"  \")", e.getClass().getSimpleName(), "IllegalArgumentException");
        }

        check("countByGenre()", catalog.countByGenre(), "{Fiction=1, Science=2, Technology=4}");
        check("titlesByAuthor()", catalog.titlesByAuthor(),
                "{Carl Sagan=[Cosmos], Erich Gamma=[Design Patterns], J. R. R. Tolkien=[The Hobbit], "
                        + "Joshua Bloch=[Effective Java], Robert C. Martin=[Clean Architecture, Clean Code], "
                        + "Stephen Hawking=[A Brief History of Time]}");
        check("latestYearByAuthor()", catalog.latestYearByAuthor(),
                "{Carl Sagan=1980, Erich Gamma=1994, J. R. R. Tolkien=1937, Joshua Bloch=2018, "
                        + "Robert C. Martin=2017, Stephen Hawking=1988}");
        check("oldest() title", catalog.oldest().map(Book::title), "Optional[The Hobbit]");
        check("titleList(SCIENCE)", catalog.titleList(Genre.SCIENCE), "[A Brief History of Time, Cosmos]");
        check("titleList(CHILDREN)", catalog.titleList(Genre.CHILDREN), "[]");
    }

    private static void checkBookFilters(List<Book> books) {
        System.out.println("=== BookFilters ===");
        Book effectiveJava = books.get(0);
        check("genre(TECHNOLOGY) on Effective Java", genre(Genre.TECHNOLOGY).test(effectiveJava), true);
        check("genre(SCIENCE) on Effective Java", genre(Genre.SCIENCE).test(effectiveJava), false);
        check("after(2017) on Effective Java", after(2017).test(effectiveJava), true);
        check("after(2018) on Effective Java", after(2018).test(effectiveJava), false);
        check("titleContains(\"  EFFECTIVE \") on Effective Java", titleContains("  EFFECTIVE ").test(effectiveJava), true);
        check("titleContains(\"\") on Effective Java", titleContains("").test(effectiveJava), true);
        check("authorContains(\"bloch\") on Effective Java", authorContains("bloch").test(effectiveJava), true);
    }

    private static void checkRecord(RecentSearches searches, String text, String expected) {
        searches.record(text);
        check("record(\"" + text + "\")", searches.asList(), expected);
    }

    private static void checkRecentSearches() {
        System.out.println("=== RecentSearches ===");
        RecentSearches searches = new RecentSearches(3);
        checkRecord(searches, "java", "[java]");
        checkRecord(searches, "clean", "[clean, java]");
        checkRecord(searches, "java", "[java, clean]");
        checkRecord(searches, "a", "[a, java, clean]");
        checkRecord(searches, "b", "[b, a, java]");
    }

    private static void checkWaitList(Member sam, Member anna) {
        System.out.println("=== WaitList ===");
        String ej = "9780134685991";
        String hobbit = "9780547928227";
        WaitList waitList = new WaitList();

        check("join(EJ, sam)", waitList.join(ej, sam), 1);
        check("join(EJ, anna)", waitList.join(ej, anna), 2);

        try {
            waitList.join(ej, sam);
            check("join(EJ, sam) again", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("join(EJ, sam) again", e.getClass().getSimpleName(), "IllegalArgumentException");
        }

        check("join(HOBBIT, sam)", waitList.join(hobbit, sam), 1);
        check("size(EJ)", waitList.size(ej), 2);
        check("next(EJ)", waitList.next(ej), "Optional[StudentMember #1 Sam <sam@uni.edu>]");
        check("next(EJ)", waitList.next(ej), "Optional[AdultMember #2 Anna <anna@example.com>]");
        check("next(EJ)", waitList.next(ej), "Optional.empty");
    }

    private static List<String> titles(List<Book> books) {
        List<String> titles = new ArrayList<>();
        for (Book book : books) {
            titles.add(book.title());
        }
        return titles;
    }

    private static void checkCatalogIndex(List<Book> books) {
        System.out.println("=== CatalogIndex ===");
        CatalogIndex index = new CatalogIndex(books);
        check("authors()", index.authors(),
                "[Carl Sagan, Erich Gamma, J. R. R. Tolkien, Joshua Bloch, Robert C. Martin, Stephen Hawking]");
        check("booksBy(\"Robert C. Martin\") titles", titles(index.booksByAuthor("Robert C. Martin")),
                "[Clean Code, Clean Architecture]");
        check("booksBy(\"Nobody\")", index.booksByAuthor("Nobody"), "[]");
        check("removeOlderThan(1990)", index.removeOlderThanYear(1990), 3);
        check("authors() after removeOlderThan", index.authors(), "[Erich Gamma, Joshua Bloch, Robert C. Martin]");
        check("size() after removeOlderThan", index.size(), 4);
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

    private static Repository<Book, String> repositoryOf(List<Book> books) {
        Repository<Book, String> repository = new InMemoryRepository<>();
        for (Book book : books) {
            repository.add(book);
        }
        return repository;
    }

    private static void checkRepository(List<Book> books) {
        System.out.println("=== InMemoryRepository ===");
        Repository<Book, String> repository = repositoryOf(books);
        check("count()", repository.count(), 7);

        try {
            repository.add(books.get(0));
            check("add(Effective Java) again", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("add(Effective Java) again", e.getClass().getSimpleName(), "IllegalArgumentException");
        }

        check("findByKey(9780547928227)", repository.findByKey("9780547928227"),
                "Optional[\"The Hobbit\" by J. R. R. Tolkien (1937)]");
        check("findByKey(0000000000000)", repository.findByKey("0000000000000"), "Optional.empty");

        try {
            repository.requireByKey("0000000000000");
            check("requireByKey(0000000000000)", "no exception", "NotFoundException");
        } catch (NotFoundException e) {
            check("requireByKey(0000000000000)", e.getClass().getSimpleName(), "NotFoundException");
        }

        List<Book> snapshot = repository.findAll();
        check("findAll() first title", snapshot.get(0).title(), "Effective Java");

        try {
            snapshot.clear();
            check("findAll().clear()", "no exception", "UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            check("findAll().clear()", e.getClass().getSimpleName(), "UnsupportedOperationException");
        }

        check("remove(9780547928227)", repository.remove("9780547928227"), true);
        check("remove(9780547928227) again", repository.remove("9780547928227"), false);
        check("count() after remove", repository.count(), 6);
        check("earlier findAll() size", snapshot.size(), 7);
    }

    private static void checkLoanService(List<Book> books, Member sam)
            throws BookNotAvailableException, LoanLimitExceededException {
        System.out.println("=== LoanService ===");
        LoanService loanService = new LoanService(repositoryOf(books));
        Loan loan = loanService.checkout(sam, "9780134685991", LocalDate.of(2026, 2, 1));
        check("checkout(Sam, Effective Java) due", loan.dueOn(), "2026-02-22");

        try {
            loanService.checkout(sam, "0000000000000", LocalDate.of(2026, 2, 1));
            check("checkout(Sam, 0000000000000)", "no exception", "NotFoundException");
        } catch (NotFoundException e) {
            check("checkout(Sam, 0000000000000)", e.getClass().getSimpleName(), "NotFoundException");
        }
    }

    private static void checkCollectionUtils(List<Book> books) {
        System.out.println("=== CollectionUtils ===");
        check("maxOf(List.of(3, 9, 4))", CollectionUtils.maxOf(List.of(3, 9, 4)), "Optional[9]");
        check("maxOf(List.of(\"pear\", \"apple\"))", CollectionUtils.maxOf(List.of("pear", "apple")), "Optional[pear]");
        check("maxOf(List.of())", CollectionUtils.maxOf(List.of()), "Optional.empty");
        check("maxOf(sample books)", CollectionUtils.maxOf(books),
                "Optional[\"A Brief History of Time\" by Stephen Hawking (1988)]");

        List<Object> objects = new ArrayList<>();
        CollectionUtils.copyInto(objects, List.of("a", "b"));
        check("copyInto(List<Object>, List<String>)", objects, "[a, b]");

        // copyInto(List<String>, List<Object>);
        // List<String> strings = new ArrayList<>();
        // CollectionUtils.copyInto(strings, objects);
    }

    private static void checkIsValid(String isbn, boolean expected) {
        String label = isbn == null ? "isValid(null)" : "isValid(\"" + isbn + "\")";
        check(label, IsbnValidator.isValid(isbn), expected);
    }

    private static void checkIsbnValidator() {
        System.out.println("=== IsbnValidator ===");
        checkIsValid("9780134685991", true);
        checkIsValid("978-0-13-468599-1", true);
        checkIsValid("978 0 13 468599 1", true);
        checkIsValid("978-0-13-468599-2", false);
        checkIsValid("97801346859911", false);
        checkIsValid("978--0134685991", false);
        checkIsValid("978-0 13-468599 1", false);
        checkIsValid(" 9780134685991", false);
        checkIsValid("", false);
        checkIsValid(null, false);

        check("normalize(\"978-0-13-468599-1\")", IsbnValidator.normalize("978-0-13-468599-1"), "9780134685991");
        check("normalize(\" 978 0 13 468599 1 \")", IsbnValidator.normalize(" 978 0 13 468599 1 "), "9780134685991");

        try {
            IsbnValidator.normalize("978-0-13-468599-2");
            check("normalize(\"978-0-13-468599-2\")", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("normalize(\"978-0-13-468599-2\")", e.getClass().getSimpleName(), "IllegalArgumentException");
        }
    }

    private static void checkBookBuilder() {
        System.out.println("=== Book.Builder ISBN ===");
        Book book = book("978-0-13-468599-1", "Effective Java", "Joshua Bloch", 2018, Genre.TECHNOLOGY);
        check("isbn(\"978-0-13-468599-1\") stored as", book.key(), "9780134685991");

        try {
            new Book.Builder().isbn("978-0-13-468599-2");
            check("isbn(\"978-0-13-468599-2\")", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("isbn(\"978-0-13-468599-2\")", e.getClass().getSimpleName(), "IllegalArgumentException");
        }

        try {
            new Book.Builder().isbn(null);
            check("isbn(null)", "no exception", "NullPointerException");
        } catch (NullPointerException e) {
            check("isbn(null)", e.getClass().getSimpleName(), "NullPointerException");
        }
    }

    private static void checkEmail(Member member, String email, String expected) {
        String actual;
        try {
            member.changeEmail(email);
            actual = "valid";
        } catch (IllegalArgumentException e) {
            actual = "invalid";
        }
        check("email \"" + email + "\"", actual, expected);
    }

    private static void checkMemberAndGenre() {
        System.out.println("=== Member and Genre ===");
        Member probe = new AdultMember("  Probe  ", "probe@example.com");
        check("name() of \"  Probe  \"", probe.name(), "Probe");

        try {
            new AdultMember("   ", "blank@example.com");
            check("name \"   \"", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("name \"   \"", e.getClass().getSimpleName(), "IllegalArgumentException");
        }

        try {
            new AdultMember("Bad", "alice@");
            check("constructor with e-mail \"alice@\"", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("constructor with e-mail \"alice@\"", e.getClass().getSimpleName(), "IllegalArgumentException");
        }

        checkEmail(probe, "alice@example.com", "valid");
        checkEmail(probe, "a.b+c@mail.example.org", "valid");
        checkEmail(probe, "a@b.c", "valid");
        checkEmail(probe, "alice@", "invalid");
        checkEmail(probe, "@example.com", "invalid");
        checkEmail(probe, "alice@example", "invalid");
        checkEmail(probe, "alice example@x.com", "invalid");

        check("fromDisplayName(\" science \")", Genre.fromDisplayName(" science "), "Science");
        check("fromDisplayName(\"SCIENCE\")", Genre.fromDisplayName("SCIENCE"), "Science");

        try {
            Genre.fromDisplayName("Poetry");
            check("fromDisplayName(\"Poetry\")", "no exception", "IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            check("fromDisplayName(\"Poetry\")", e.getClass().getSimpleName(), "IllegalArgumentException");
        }
    }

    private static void checkDisplayName(String input, String expected) {
        check("toDisplayName(\"" + input + "\")", NameFormatter.toDisplayName(input), expected);
    }

    private static void checkNameFormatter() {
        System.out.println("=== NameFormatter ===");
        checkDisplayName("Doe, John", "John Doe");
        checkDisplayName("  Doe,   John ", "John Doe");
        checkDisplayName("Doe,John", "John Doe");
        checkDisplayName("Doe , John", "John Doe");
        checkDisplayName("Tóth, Attila", "Attila Tóth");
        checkDisplayName("Madonna", "Madonna");
        checkDisplayName("Smith, John Paul", "Smith, John Paul");
        checkDisplayName("O'Brien, Pat", "O'Brien, Pat");
    }

    private static List<Loan> loanFixture(List<Book> books, Member sam, Member anna, Member sid) {
        Book effectiveJava = books.get(0);
        Book cleanCode = books.get(1);
        Book hobbit = books.get(4);
        Book cosmos = books.get(6);

        Loan loan1 = new Loan(sam, effectiveJava, LocalDate.of(2026, 2, 1));
        loan1.markReturned(LocalDate.of(2026, 2, 27));
        Loan loan2 = new Loan(sam, cleanCode, LocalDate.of(2026, 2, 1));
        loan2.markReturned(LocalDate.of(2026, 3, 1));
        Loan loan3 = new Loan(anna, hobbit, LocalDate.of(2026, 2, 20));
        Loan loan4 = new Loan(anna, effectiveJava, LocalDate.of(2026, 3, 1));
        Loan loan5 = new Loan(sid, cosmos, LocalDate.of(2026, 1, 10));
        Loan loan6 = new Loan(sid, effectiveJava, LocalDate.of(2026, 1, 5));
        loan6.markReturned(LocalDate.of(2026, 1, 30));

        return List.of(loan1, loan2, loan3, loan4, loan5, loan6);
    }

    private static void checkLoanReport(List<Loan> loans) {
        System.out.println("=== LoanReport ===");
        LocalDate today = LocalDate.of(2026, 3, 1);

        String report = LoanReport.format(List.of(loans.get(2), loans.get(4)), today);
        check("format(loans 3 and 5)", report.replace("\n", "\\n"),
                "Loans on 2026-03-01 (2)\\n1. Anna | The Hobbit | due 2026-03-06 | ACTIVE\\n2. Sid | Cosmos | due 2026-02-07 | OVERDUE");
        check("format(empty list)", LoanReport.format(List.of(), today), "Loans on 2026-03-01 (0)");
    }
}