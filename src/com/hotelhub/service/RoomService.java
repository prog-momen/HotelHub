package com.hotelhub.service;

import com.hotelhub.exception.ResourceNotFoundException;
import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.RoomRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class RoomService {
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public RoomService(RoomRepository roomRepository, BookingRepository bookingRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository, "Room repository is required.");
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "Booking repository is required.");
    }

    public List<Room> listAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomByNumber(int roomNumber) {
        return roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Room " + roomNumber + " was not found."));
    }

    public List<Room> findAvailableRooms(DateRange requestedPeriod) {
        Objects.requireNonNull(requestedPeriod, "Requested date range is required.");
        List<Room> availableRooms = new ArrayList<>();
        for (Room candidateRoom : roomRepository.findAll()) {
            if (isRoomAvailableForDates(candidateRoom, requestedPeriod)) {
                availableRooms.add(candidateRoom);
            }
        }
        return Collections.unmodifiableList(availableRooms);
    }

    public boolean isRoomAvailableForDates(Room candidateRoom, DateRange requestedPeriod) {
        if (!candidateRoom.canAcceptFutureBooking()) {
            return false;
        }
        List<Booking> existingBookings = bookingRepository.findByRoomNumber(candidateRoom.getRoomNumber());
        for (Booking existingBooking : existingBookings) {
            if (existingBooking.occupiesSchedule()
                    && existingBooking.getStayPeriod().overlaps(requestedPeriod)) {
                return false;
            }
        }
        return true;
    }
}
