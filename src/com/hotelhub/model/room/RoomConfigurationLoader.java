package com.hotelhub.model.room;

import com.hotelhub.exception.InvalidRoomConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class RoomConfigurationLoader {
    private static final String FIELD_DELIMITER = ";";
    private static final String COMMENT_PREFIX = "#";

    private final RoomFactoryRegistry roomFactoryRegistry;

    public RoomConfigurationLoader(RoomFactoryRegistry roomFactoryRegistry) {
        this.roomFactoryRegistry = Objects.requireNonNull(roomFactoryRegistry, "Factory registry is required.");
    }

    public List<Room> loadFromFile(Path configurationPath) {
        List<String> rawLines;
        try {
            rawLines = Files.readAllLines(configurationPath);
        } catch (IOException readFailure) {
            throw new InvalidRoomConfigurationException(
                    "Unable to read room configuration file: " + configurationPath, readFailure);
        }

        List<Room> loadedRooms = new ArrayList<>();
        for (int lineIndex = 0; lineIndex < rawLines.size(); lineIndex++) {
            String trimmedLine = rawLines.get(lineIndex).trim();
            if (trimmedLine.isEmpty() || trimmedLine.startsWith(COMMENT_PREFIX)) {
                continue;
            }
            loadedRooms.add(parseRoomLine(trimmedLine, lineIndex + 1));
        }
        return Collections.unmodifiableList(loadedRooms);
    }

    private Room parseRoomLine(String configurationLine, int lineNumber) {
        String[] fields = configurationLine.split(FIELD_DELIMITER);
        if (fields.length < 2 || fields.length > 3) {
            throw new InvalidRoomConfigurationException(
                    "Invalid room format at line " + lineNumber + ": " + configurationLine);
        }

        String roomType = fields[0].trim();
        int roomNumber;
        try {
            roomNumber = Integer.parseInt(fields[1].trim());
        } catch (NumberFormatException numberError) {
            throw new InvalidRoomConfigurationException(
                    "Invalid room number at line " + lineNumber + ": " + fields[1], numberError);
        }

        RoomStatus initialStatus = RoomStatus.AVAILABLE;
        if (fields.length == 3) {
            String rawStatus = fields[2].trim().toUpperCase(Locale.ROOT);
            try {
                initialStatus = RoomStatus.valueOf(rawStatus);
            } catch (IllegalArgumentException statusError) {
                throw new InvalidRoomConfigurationException(
                        "Invalid room status at line " + lineNumber + ": " + fields[2], statusError);
            }
        }

        return roomFactoryRegistry.createRoom(roomType, roomNumber, initialStatus);
    }
}
