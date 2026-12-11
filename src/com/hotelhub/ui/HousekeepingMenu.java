package com.hotelhub.ui;

import com.hotelhub.exception.HotelHubException;
import com.hotelhub.model.housekeeping.HousekeepingTask;
import com.hotelhub.model.room.Room;
import com.hotelhub.service.HousekeepingService;
import com.hotelhub.service.RoomService;
import java.util.List;
import java.util.Objects;

public class HousekeepingMenu {
    private final ConsoleReader consoleReader;
    private final HousekeepingService housekeepingService;
    private final RoomService roomService;

    public HousekeepingMenu(
            ConsoleReader consoleReader,
            HousekeepingService housekeepingService,
            RoomService roomService) {
        this.consoleReader = Objects.requireNonNull(consoleReader);
        this.housekeepingService = Objects.requireNonNull(housekeepingService);
        this.roomService = Objects.requireNonNull(roomService);
    }

    public void display() {
        boolean stayInMenu = true;
        while (stayInMenu) {
            System.out.println();
            System.out.println("--- Housekeeping Menu ---");
            System.out.println("1. List pending cleaning tasks");
            System.out.println("2. List all cleaning tasks");
            System.out.println("3. Complete task by Task ID");
            System.out.println("4. Mark room cleaned by Room Number");
            System.out.println("5. List all rooms and statuses");
            System.out.println("0. Back to main menu");

            int selectedOption = consoleReader.readInt("Choose option: ");
            try {
                switch (selectedOption) {
                    case 1 -> listTasks(housekeepingService.listPendingTasks(), "No pending housekeeping tasks.");
                    case 2 -> listTasks(housekeepingService.listAllTasks(), "No housekeeping tasks recorded.");
                    case 3 -> completeTaskById();
                    case 4 -> markRoomCleaned();
                    case 5 -> listAllRooms();
                    case 0 -> stayInMenu = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (HotelHubException | IllegalArgumentException operationError) {
                System.out.println("Operation failed: " + operationError.getMessage());
            }
        }
    }

    private void listTasks(List<HousekeepingTask> tasks, String emptyMessage) {
        if (tasks.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (HousekeepingTask task : tasks) {
            System.out.println(task);
        }
    }

    private void completeTaskById() {
        int taskId = consoleReader.readInt("Task ID to complete: ");
        HousekeepingTask completedTask = housekeepingService.completeTaskAndCleanRoom(taskId);
        System.out.println("Completed: " + completedTask + " (room is now AVAILABLE).");
    }

    private void markRoomCleaned() {
        int roomNumber = consoleReader.readInt("Room number cleaned: ");
        Room cleanedRoom = housekeepingService.markRoomCleaned(roomNumber);
        System.out.println("Updated: " + cleanedRoom);
    }

    private void listAllRooms() {
        for (Room currentRoom : roomService.listAllRooms()) {
            System.out.println(currentRoom);
        }
    }
}
