package com.hotelhub.model.room;

public class DoubleRoomFactory extends RoomFactory {
    @Override
    public String supportedRoomType() {
        return "DOUBLE";
    }

    @Override
    public Room createRoom(int roomNumber, RoomStatus initialStatus) {
        return new DoubleRoom(roomNumber, initialStatus);
    }
}
