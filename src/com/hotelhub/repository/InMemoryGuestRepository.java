package com.hotelhub.repository;

import com.hotelhub.model.guest.Guest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryGuestRepository implements GuestRepository {
    private final Map<Integer, Guest> guestsById = new LinkedHashMap<>();
    private final AtomicInteger sequenceGenerator = new AtomicInteger(1);

    @Override
    public int nextId() {
        return sequenceGenerator.getAndIncrement();
    }

    @Override
    public void save(Guest guest) {
        guestsById.put(guest.getGuestId(), guest);
    }

    @Override
    public Optional<Guest> findById(int guestId) {
        return Optional.ofNullable(guestsById.get(guestId));
    }

    @Override
    public List<Guest> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(guestsById.values()));
    }
}
