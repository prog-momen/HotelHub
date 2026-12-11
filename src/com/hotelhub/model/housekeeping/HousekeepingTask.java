package com.hotelhub.model.housekeeping;

import java.time.LocalDateTime;
import java.util.Objects;

public class HousekeepingTask {
    private final int taskId;
    private final int roomNumber;
    private final int sourceBookingId;
    private final LocalDateTime createdAt;
    private HousekeepingTaskStatus taskStatus;
    private LocalDateTime completedAt;

    public HousekeepingTask(int taskId, int roomNumber, int sourceBookingId, LocalDateTime createdAt) {
        if (taskId <= 0) {
            throw new IllegalArgumentException("Task ID must be positive.");
        }
        this.taskId = taskId;
        this.roomNumber = roomNumber;
        this.sourceBookingId = sourceBookingId;
        this.createdAt = Objects.requireNonNull(createdAt, "Creation timestamp is required.");
        this.taskStatus = HousekeepingTaskStatus.PENDING;
    }

    public int getTaskId() {
        return taskId;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public int getSourceBookingId() {
        return sourceBookingId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public HousekeepingTaskStatus getTaskStatus() {
        return taskStatus;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public boolean isPending() {
        return taskStatus == HousekeepingTaskStatus.PENDING;
    }

    public void markCompleted(LocalDateTime completionTimestamp) {
        this.taskStatus = HousekeepingTaskStatus.COMPLETED;
        this.completedAt = Objects.requireNonNull(completionTimestamp, "Completion timestamp is required.");
    }

    @Override
    public String toString() {
        return "Task #" + taskId + " | Room " + roomNumber + " | Booking #" + sourceBookingId
                + " | Status: " + taskStatus;
    }
}
