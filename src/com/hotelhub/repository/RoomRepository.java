package com.hotelhub.repository;

import com.hotelhub.model.room.Room;
import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);

    Optional<Room> findByRoomNumber(int roomNumber);

    List<Room> findAll();
}
