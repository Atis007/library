# Library

A library management system written in plain Java SE. It starts as a handful of classes and grows layer by layer, following the topics of the EPAM Java Campus learning journey: core language, object-oriented design, generics, collections, lambdas and streams, testing, file I/O, layered architecture, JDBC and HTTP.

The project is deliberately cumulative. Every version adds one group of concepts, and every version is a tagged commit that builds and runs on its own. The git history is meant to be read as a learning log: what was introduced, why, and what had to be rewritten once a new language feature became available.

The project uses no framework. Spring is out of scope here; this repository is about the Java platform itself.

## Contents

- [Status](#status)
- [Requirements](#requirements)
- [Build and run](#build-and-run)
- [Domain](#domain)
- [Versions](#versions)
- [Roadmap](#roadmap)
- [Project structure](#project-structure)
- [Design rules](#design-rules)
- [Sample data](#sample-data)
- [Versioning and commits](#versioning-and-commits)

## Status

| Version | Topic | Status |
|---------|-------|--------|
| v0.1 | Core model | done |
| v0.2 | Contracts and failures | done |
| v0.3 | Generics, text, collections | done |
| v0.4 | Lambdas and streams | in progress |
| v0.5 | Testing and logging | planned |
| v0.6 | Files and serialization | planned |
| v0.7 | Layered architecture and design patterns | planned |
| v0.8 | Database access with JDBC | planned |
| v0.9 | HTTP | planned |

This table is updated together with each version tag.

## Requirements

- JDK 25
- Maven 3.9 or newer (the one bundled with IntelliJ IDEA works)

Until v0.5 the project has no dependencies other than the JDK.

## Build and run

```
mvn compile
java -cp target/classes dev.atis.library.Main
```

From v0.5 on, the test suite runs with:

```
mvn test
```

## Domain

The system manages a small public library.

- **Book**: an immutable catalogue entry identified by its ISBN-13, with a title, an author, a publication year and a genre.
- **Member**: a person who can borrow books. Later versions distinguish member kinds (student, adult, senior) with different borrowing limits and late fee rules.
- **Loan**: a member borrows a book on a given day. The due date depends on the member kind (a fixed 14 days in v0.1). A loan is either open or returned, and a returned loan carries its return date.
- **Late fee**: a loan returned after its due date can be charged a fee. How the fee is computed depends on the rule attached to the member kind.
- **Catalogue and loans**: a repository holds the books, `LoanService` holds the loans and applies the borrowing rules.

Time is always passed in as a parameter. No class in the domain reads the system clock. This keeps every example reproducible and, from v0.5, every test deterministic.

## Versions

Each version below lists what is added and which Java topics it practises.

### v0.1 Core model

The smallest complete model, written with the language basics only.

- `Genre` and `LoanStatus` enums, with lookup by display name and `switch` expressions.
- `Book` as a final, immutable class built through a static nested `Builder`. A missing field makes `build()` throw `IllegalStateException`. The publication year must be between 1450 and 2100.
- `Member` with a static id counter and constructor chaining through `this(...)`.
- `Loan` with a nullable return date and a 14-day due period.
- `Library` implementing `Iterable<Book>` over a plain array, with its own inner iterator class and a varargs method for adding books.
- Sorting with an anonymous `Comparator`.
- Small experiments on reference aliasing, pass-by-value, `String` comparison with `==` versus `equals`, and the `Integer` cache.

Constraints: arrays only, no collections, no lambdas, no streams.

### v0.2 Contracts and failures

The model gets contracts, a type hierarchy and proper error handling.

- `Member` becomes a sealed abstract class with student, adult and senior subclasses.
- Late fees behind a `LateFeeRule` functional interface, with a `StandardLateFee` enum that has constant-specific bodies.
- `Book` implements `Comparable`, and a shared `Comparator` replaces the anonymous one from v0.1.
- Checked exceptions for domain failures (a book that is not available, a loan limit that is exceeded) and an unchecked exception for lookups that find nothing.
- A `BookRepository` interface with a default method, and `Optional` return values instead of `null`.
- `LoanService` for the borrowing and returning rules.
- A `LoanAudit` that implements `AutoCloseable`, used with try-with-resources, including suppressed exceptions.

### v0.3 Generics, text and collections

- Generic building blocks: `Identifiable<K>`, `Repository<T extends Identifiable<K>, K>`, an in-memory repository backed by a `LinkedHashMap`, and utility methods that practise the get-and-put rule for wildcards.
- Text handling: ISBN validation with a regular expression and the checksum, e-mail validation, name formatting with Unicode-aware patterns and capture groups, and a loan report assembled with `StringBuilder`.
- Collections: a sorted catalogue index on a `TreeMap` with safe removal through `Iterator`, a wait list per book built on `ArrayDeque`, and a bounded list of recent searches on a `Deque`.

Constraints: no lambdas and no streams yet.

### v0.4 Lambdas and streams

- Composable book filters with `Predicate`.
- A catalogue service built on stream pipelines.
- Loan analytics: partitioning, grouping with merge functions, summing, and a top-borrowed ranking.
- A rewrite of selected v0.3 code with streams and `removeIf`, only where v0.3 had to avoid them.

Constraints: no parallel streams, no stream reuse, no mutation of outside state from inside a pipeline.

### v0.5 Testing and logging

- JUnit Jupiter tests for everything built so far, with parameterized tests for validation. The tests become part of the specification.
- Mockito for the repository boundary.
- SLF4J with Logback, with MDC context for loans.
- Lombok where it removes real boilerplate.

## Roadmap

The layers below are tentative and follow the course order.

| Version | Course topic | What is planned |
|---------|--------------|-----------------|
| v0.6 | Files | Reading and writing the catalogue and the loans as files, configuration through properties and YAML, JSON with Jackson. |
| v0.7 | Architecture | Separation into layers, the Builder and Strategy patterns applied to the existing code, clear package boundaries. |
| v0.8 | JDBC | Replacing the in-memory repositories with a relational database through plain JDBC. |
| v0.9 | HTTP | Exposing the library over HTTP with the servlet API. |

## Project structure

The structure grows with each version.

```
library/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/
            └── dev/atis/library/
                ├── Main.java
                ├── exception/    domain exceptions
                ├── model/        books, members, loans, fee rules
                ├── repository/   generic repository and its in-memory implementation
                ├── service/      loans, reports, catalogue queries
                └── util/         validation, formatting, predicates
```

From v0.5 a `src/test/java` tree mirrors the main packages.

## Design rules

These rules apply to every version.

1. **One layer of concepts per version.** A version uses what has been learned so far and nothing more. If a later feature would have made earlier code simpler, the earlier code stays as it was and is rewritten in the later version.
2. **No hidden state.** Time is passed in as a parameter. There are no static mutable fields apart from the deliberate id counter of `Member`.
3. **Immutable where possible.** `Book` is immutable from the first version on.
4. **Fail loudly and early.** Invalid input is rejected at construction time with a clear exception.
5. **No `null` as a normal return value.** From v0.2 on, absence is expressed with `Optional`.
6. **No external dependencies before the testing layer.**
7. **Every version builds and runs.** The `Main` class of each tag prints a short demonstration of everything the version added.

## Sample data

All versions share the same small catalogue, so outputs can be compared across versions.

| ISBN | Title | Author | Year | Genre |
|------|-------|--------|------|-------|
| 9780134685991 | Effective Java | Joshua Bloch | 2018 | Technology |
| 9780132350884 | Clean Code | Robert C. Martin | 2008 | Technology |
| 9780134494166 | Clean Architecture | Robert C. Martin | 2017 | Technology |
| 9780201633610 | Design Patterns | Erich Gamma | 1994 | Technology |
| 9780547928227 | The Hobbit | J. R. R. Tolkien | 1937 | Fiction |
| 9780553380163 | A Brief History of Time | Stephen Hawking | 1988 | Science |
| 9780345539434 | Cosmos | Carl Sagan | 1980 | Science |

All ISBNs are valid ISBN-13 numbers.

## Versioning and commits

- One commit series per version, ending in an annotated tag: `v0.1`, `v0.2`, and so on.
- Commit messages are short, imperative and describe one change, for example `Add Book with Builder`.
- To see the project as it was at any stage, check out the tag:

```
git checkout v0.1
```