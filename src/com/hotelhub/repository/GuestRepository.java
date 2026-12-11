package com.hotelhub.repository;

import com.hotelhub.model.guest.Guest;
import java.util.List;
import java.util.Optional;

public interface GuestRepository {
    int nextId();

    void save(Guest guest);

    Optional<Guest> findById(int guestId);

    List<Guest> findAll();
}
