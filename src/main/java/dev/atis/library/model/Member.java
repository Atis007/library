package dev.atis.library.model;

import java.util.Objects;

public class Member {
    private static final String DEFAULT_EMAIL = "unknown@library.local";

    private static int nextId = 1;
    private final int id;
    private final String name;
    private String email;

    public Member(String name, String email) {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(email, "email must not be null");

        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }

        this.name = name;
        this.email = normalizeEmail(email);
        id = nextId++;
    }

    public Member(String name) {
        this(name, DEFAULT_EMAIL);
    }

    public int id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public void changeEmail(String newEmail) {
        Objects.requireNonNull(newEmail, "email must not be null");
        if (email.equals(newEmail)) {
            return;
        }
        this.email = normalizeEmail(newEmail);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Member other)) {
            return false;
        }
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return "Member " +
                "#" + id +
                ' ' + name + ' ' +
                "<" + email + '>';
    }

    private static String normalizeEmail(String email) {
        return email.isBlank() ? DEFAULT_EMAIL : email;
    }
}
