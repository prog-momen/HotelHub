package com.hotelhub.model.room;

public class SuiteRoomFactory extends RoomFactory {
    @Override
    public String supportedRoomType() {
        return "SUITE";
    }

    @Override
    public Room createRoom(int roomNumber, RoomStatus initialStatus) {
        return new SuiteRoom(roomNumber, initialStatus);
    }
}
