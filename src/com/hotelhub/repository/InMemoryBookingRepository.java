package com.hotelhub.repository;

import com.hotelhub.model.booking.Booking;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<Integer, Booking> bookingsById = new LinkedHashMap<>();
    private final AtomicInteger sequenceGenerator = new AtomicInteger(1);

    @Override
    public int nextId() {
        return sequenceGenerator.getAndIncrement();
    }

    @Override
    public void save(Booking booking) {
        bookingsById.put(booking.getBookingId(), booking);
    }

    @Override
    public void remove(int bookingId) {
        bookingsById.remove(bookingId);
    }

    @Override
    public Optional<Booking> findById(int bookingId) {
        return Optional.ofNullable(bookingsById.get(bookingId));
    }

    @Override
    public List<Booking> findByRoomNumber(int roomNumber) {
        List<Booking> matchingBookings = new ArrayList<>();
        for (Booking candidateBooking : bookingsById.values()) {
            if (candidateBooking.getRoom().getRoomNumber() == roomNumber) {
                matchingBookings.add(candidateBooking);
            }
        }
        return Collections.unmodifiableList(matchingBookings);
    }

    @Override
    public List<Booking> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(bookingsById.values()));
    }
}
