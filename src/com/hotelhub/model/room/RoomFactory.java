package com.hotelhub.model.room;

public abstract class RoomFactory {
    public abstract String supportedRoomType();

    public abstract Room createRoom(int roomNumber, RoomStatus initialStatus);
}
