package com.hotelhub.repository;

import com.hotelhub.model.room.Room;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> roomsByNumber = new LinkedHashMap<>();

    @Override
    public void save(Room room) {
        roomsByNumber.put(room.getRoomNumber(), room);
    }

    @Override
    public Optional<Room> findByRoomNumber(int roomNumber) {
        return Optional.ofNullable(roomsByNumber.get(roomNumber));
    }

    @Override
    public List<Room> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(roomsByNumber.values()));
    }
}
