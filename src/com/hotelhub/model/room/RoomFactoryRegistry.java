package com.hotelhub.model.room;

import com.hotelhub.exception.InvalidRoomConfigurationException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RoomFactoryRegistry {
    private final Map<String, RoomFactory> factoriesByType = new HashMap<>();

    public RoomFactoryRegistry(List<RoomFactory> availableFactories) {
        for (RoomFactory candidateFactory : availableFactories) {
            registerFactory(candidateFactory);
        }
    }

    public void registerFactory(RoomFactory roomFactory) {
        String normalizedType = roomFactory.supportedRoomType().trim().toUpperCase(Locale.ROOT);
        factoriesByType.put(normalizedType, roomFactory);
    }

    public Room createRoom(String roomType, int roomNumber, RoomStatus initialStatus) {
        String normalizedType = roomType.trim().toUpperCase(Locale.ROOT);
        RoomFactory matchingFactory = factoriesByType.get(normalizedType);
        if (matchingFactory == null) {
            throw new InvalidRoomConfigurationException("Unsupported room type in configuration: " + roomType);
        }
        return matchingFactory.createRoom(roomNumber, initialStatus);
    }
}
