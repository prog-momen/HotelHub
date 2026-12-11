package com.hotelhub.model.guest;

import com.hotelhub.model.value.Email;
import java.util.Objects;
import java.util.Optional;

public final class Guest {
    private final int guestId;
    private final String fullName;
    private final Email emailAddress;
    private final String phoneNumber;
    private final MembershipLevel membershipLevel;

    public Guest(int guestId, String fullName, Email emailAddress, String phoneNumber, MembershipLevel membershipLevel) {
        if (guestId <= 0) {
            throw new IllegalArgumentException("Guest ID must be positive.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Guest name must not be blank.");
        }
        this.guestId = guestId;
        this.fullName = fullName.trim();
        this.emailAddress = Objects.requireNonNull(emailAddress, "Email address is required.");
        this.phoneNumber = (phoneNumber == null || phoneNumber.isBlank()) ? null : phoneNumber.trim();
        this.membershipLevel = Objects.requireNonNull(membershipLevel, "Membership level is required.");
    }

    public int getGuestId() {
        return guestId;
    }

    public String getFullName() {
        return fullName;
    }

    public Email getEmailAddress() {
        return emailAddress;
    }

    public Optional<String> getPhoneNumber() {
        return Optional.ofNullable(phoneNumber);
    }

    public MembershipLevel getMembershipLevel() {
        return membershipLevel;
    }

    @Override
    public String toString() {
        String contactPhone = phoneNumber != null ? phoneNumber : "none";
        return "Guest #" + guestId + " (" + fullName + ", " + emailAddress + ", phone: "
                + contactPhone + ", " + membershipLevel + ")";
    }
}
