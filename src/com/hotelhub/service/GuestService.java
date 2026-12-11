package com.hotelhub.service;

import com.hotelhub.exception.ResourceNotFoundException;
import com.hotelhub.model.guest.Guest;
import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.value.Email;
import com.hotelhub.repository.GuestRepository;
import java.util.List;
import java.util.Objects;

public class GuestService {
    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = Objects.requireNonNull(guestRepository, "Guest repository is required.");
    }

    public Guest registerGuest(
            String fullName,
            String rawEmailAddress,
            String phoneNumber,
            MembershipLevel membershipLevel) {
        Email validatedEmail = Email.of(rawEmailAddress);
        int generatedGuestId = guestRepository.nextId();
        Guest registeredGuest = new Guest(
                generatedGuestId,
                fullName,
                validatedEmail,
                phoneNumber,
                membershipLevel);
        guestRepository.save(registeredGuest);
        return registeredGuest;
    }

    public Guest getGuestById(int guestId) {
        return guestRepository.findById(guestId)
                .orElseThrow(() -> new ResourceNotFoundException("Guest #" + guestId + " was not found."));
    }

    public List<Guest> listAllGuests() {
        return guestRepository.findAll();
    }
}
