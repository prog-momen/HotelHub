package com.hotelhub.repository;

import com.hotelhub.model.booking.Booking;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    int nextId();

    void save(Booking booking);

    void remove(int bookingId);

    Optional<Booking> findById(int bookingId);

    List<Booking> findByRoomNumber(int roomNumber);

    List<Booking> findAll();
}
