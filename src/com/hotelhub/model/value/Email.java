package com.hotelhub.model.value;

import com.hotelhub.exception.InvalidEmailException;
import java.util.Objects;
import java.util.regex.Pattern;

public final class Email {
    private static final Pattern VALID_EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String normalizedAddress;

    private Email(String rawAddress) {
        if (rawAddress == null || rawAddress.isBlank()) {
            throw new InvalidEmailException("Email address must not be blank.");
        }
        String trimmedAddress = rawAddress.trim();
        if (!VALID_EMAIL_PATTERN.matcher(trimmedAddress).matches()) {
            throw new InvalidEmailException("Invalid email format: " + trimmedAddress);
        }
        this.normalizedAddress = trimmedAddress;
    }

    public static Email of(String rawAddress) {
        return new Email(rawAddress);
    }

    public String getValue() {
        return normalizedAddress;
    }

    @Override
    public boolean equals(Object candidateObject) {
        if (this == candidateObject) {
            return true;
        }
        if (candidateObject == null || getClass() != candidateObject.getClass()) {
            return false;
        }
        Email otherEmail = (Email) candidateObject;
        return normalizedAddress.equalsIgnoreCase(otherEmail.normalizedAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizedAddress.toLowerCase());
    }

    @Override
    public String toString() {
        return normalizedAddress;
    }
}
