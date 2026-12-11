package com.hotelhub.service;

import com.hotelhub.exception.ResourceNotFoundException;
import com.hotelhub.model.housekeeping.HousekeepingTask;
import com.hotelhub.model.room.Room;
import com.hotelhub.repository.HousekeepingTaskRepository;
import com.hotelhub.repository.RoomRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class HousekeepingService {
    private final HousekeepingTaskRepository taskRepository;
    private final RoomRepository roomRepository;
    private final Clock clock;

    public HousekeepingService(
            HousekeepingTaskRepository taskRepository,
            RoomRepository roomRepository,
            Clock clock) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "Task repository is required.");
        this.roomRepository = Objects.requireNonNull(roomRepository, "Room repository is required.");
        this.clock = Objects.requireNonNull(clock, "Clock is required.");
    }

    public HousekeepingTask createCleaningTask(int roomNumber, int sourceBookingId, LocalDateTime createdAt) {
        int taskId = taskRepository.nextId();
        HousekeepingTask createdTask = new HousekeepingTask(taskId, roomNumber, sourceBookingId, createdAt);
        taskRepository.save(createdTask);
        return createdTask;
    }

    public void removePendingTasksForBooking(int sourceBookingId) {
        taskRepository.removePendingByBookingId(sourceBookingId);
    }

    public List<HousekeepingTask> listPendingTasks() {
        return taskRepository.findPendingTasks();
    }

    public List<HousekeepingTask> listAllTasks() {
        return taskRepository.findAll();
    }

    public HousekeepingTask completeTaskAndCleanRoom(int taskId) {
        HousekeepingTask targetTask = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Housekeeping task #" + taskId + " was not found."));
        Room targetRoom = roomRepository.findByRoomNumber(targetTask.getRoomNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Room " + targetTask.getRoomNumber() + " was not found."));
        targetRoom.markCleaned();
        targetTask.markCompleted(LocalDateTime.now(clock));
        return targetTask;
    }

    public Room markRoomCleaned(int roomNumber) {
        Room targetRoom = roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Room " + roomNumber + " was not found."));
        targetRoom.markCleaned();
        LocalDateTime completionTimestamp = LocalDateTime.now(clock);
        for (HousekeepingTask pendingTask : taskRepository.findPendingTasks()) {
            if (pendingTask.getRoomNumber() == roomNumber) {
                pendingTask.markCompleted(completionTimestamp);
            }
        }
        return targetRoom;
    }
}
