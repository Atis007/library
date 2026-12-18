package dev.atis.library.model;

import java.util.Objects;
import java.util.regex.Pattern;

public abstract sealed class Member implements Identifiable<Integer>
        permits StudentMember, AdultMember, SeniorMember {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)++$");

    private static int nextId = 1;
    private final int id;
    private final String name;
    private String email;

    protected Member(String name, String email) {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(email, "email must not be null");

        String strippedName = name.strip();
        if (strippedName.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }

        this.name = strippedName;
        this.email = validateEmail(email);
        id = nextId++;
    }

    @Override
    public Integer key() {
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
        this.email = validateEmail(newEmail);
    }

    public abstract int maxActiveLoans();

    public abstract int loanPeriodDays();

    public abstract LateFeeRule lateFeeRule();

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Member other)) {
            return false;
        }
        return id == other.id;
    }

    @Override
    public final int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                " #" + id +
                " " + name +
                " <" + email + ">";
    }

    private static String validateEmail(String email) {
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        return email;
    }
}
