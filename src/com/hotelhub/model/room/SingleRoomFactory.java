package com.hotelhub.model.room;

public class SingleRoomFactory extends RoomFactory {
    @Override
    public String supportedRoomType() {
        return "SINGLE";
    }

    @Override
    public Room createRoom(int roomNumber, RoomStatus initialStatus) {
        return new SingleRoom(roomNumber, initialStatus);
    }
}
