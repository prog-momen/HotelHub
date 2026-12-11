package com.hotelhub.ui;

import com.hotelhub.command.CancelBookingCommand;
import com.hotelhub.command.CheckInCommand;
import com.hotelhub.command.CheckOutCommand;
import com.hotelhub.command.CommandHistory;
import com.hotelhub.command.CreateBookingCommand;
import com.hotelhub.command.ReceptionistCommand;
import com.hotelhub.exception.HotelHubException;
import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.guest.Guest;
import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.value.DateRange;
import com.hotelhub.service.BookingService;
import com.hotelhub.service.GuestService;
import com.hotelhub.service.HousekeepingService;
import com.hotelhub.service.RoomService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ReceptionistMenu {
    private final ConsoleReader consoleReader;
    private final RoomService roomService;
    private final GuestService guestService;
    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final CommandHistory commandHistory;

    public ReceptionistMenu(
            ConsoleReader consoleReader,
            RoomService roomService,
            GuestService guestService,
            BookingService bookingService,
            HousekeepingService housekeepingService,
            CommandHistory commandHistory) {
        this.consoleReader = Objects.requireNonNull(consoleReader);
        this.roomService = Objects.requireNonNull(roomService);
        this.guestService = Objects.requireNonNull(guestService);
        this.bookingService = Objects.requireNonNull(bookingService);
        this.housekeepingService = Objects.requireNonNull(housekeepingService);
        this.commandHistory = Objects.requireNonNull(commandHistory);
    }

    public void display() {
        boolean stayInMenu = true;
        while (stayInMenu) {
            System.out.println();
            System.out.println("--- Receptionist Menu ---");
            System.out.println("1. List all rooms");
            System.out.println("2. Check room availability for dates");
            System.out.println("3. Register guest");
            System.out.println("4. List all guests");
            System.out.println("5. Create booking");
            System.out.println("6. Pay for booking");
            System.out.println("7. Check in guest");
            System.out.println("8. Check out guest");
            System.out.println("9. Cancel booking");
            System.out.println("10. Mark booking as NO_SHOW");
            System.out.println("11. List all bookings");
            System.out.println("12. Undo last action");
            System.out.println("13. Redo last undone action");
            System.out.println("14. View undo/redo stacks");
            System.out.println("0. Back to main menu");

            int selectedOption = consoleReader.readInt("Choose option: ");
            try {
                switch (selectedOption) {
                    case 1 -> listAllRooms();
                    case 2 -> checkRoomAvailability();
                    case 3 -> registerGuest();
                    case 4 -> listAllGuests();
                    case 5 -> createBooking();
                    case 6 -> payForBooking();
                    case 7 -> checkInBooking();
                    case 8 -> checkOutBooking();
                    case 9 -> cancelBooking();
                    case 10 -> markNoShow();
                    case 11 -> listAllBookings();
                    case 12 -> undoLastAction();
                    case 13 -> redoLastAction();
                    case 14 -> showCommandStacks();
                    case 0 -> stayInMenu = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (HotelHubException | IllegalArgumentException operationError) {
                System.out.println("Operation failed: " + operationError.getMessage());
            }
        }
    }

    private void listAllRooms() {
        for (Room currentRoom : roomService.listAllRooms()) {
            System.out.println(currentRoom + " | Rate: " + currentRoom.getPricingSummary());
        }
    }

    private void checkRoomAvailability() {
        LocalDate checkInDate = consoleReader.readDate("Check-in date");
        LocalDate checkOutDate = consoleReader.readDate("Check-out date");
        DateRange requestedPeriod = DateRange.of(checkInDate, checkOutDate);
        List<Room> availableRooms = roomService.findAvailableRooms(requestedPeriod);
        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available for " + requestedPeriod + ".");
            return;
        }
        System.out.println("Available rooms for " + requestedPeriod + ":");
        for (Room availableRoom : availableRooms) {
            System.out.println(" - " + availableRoom + " (" + availableRoom.getPricingSummary() + ")");
        }
    }

    private void registerGuest() {
        String fullName = consoleReader.readRequiredText("Guest full name: ");
        String emailAddress = consoleReader.readRequiredText("Guest email: ");
        String phoneNumber = consoleReader.readOptionalText("Phone number (optional, press Enter to skip): ");
        System.out.println("Membership levels: 1=REGULAR, 2=SILVER, 3=GOLD");
        int tierChoice = consoleReader.readInt("Select membership level: ");
        MembershipLevel membershipLevel = switch (tierChoice) {
            case 2 -> MembershipLevel.SILVER;
            case 3 -> MembershipLevel.GOLD;
            default -> MembershipLevel.REGULAR;
        };
        Guest registeredGuest = guestService.registerGuest(fullName, emailAddress, phoneNumber, membershipLevel);
        System.out.println("Registered: " + registeredGuest);
    }

    private void listAllGuests() {
        List<Guest> guests = guestService.listAllGuests();
        if (guests.isEmpty()) {
            System.out.println("No guests registered yet.");
            return;
        }
        for (Guest currentGuest : guests) {
            System.out.println(currentGuest);
        }
    }

    private void createBooking() {
        int guestId = consoleReader.readInt("Guest ID: ");
        int roomNumber = consoleReader.readInt("Room number: ");
        LocalDate checkInDate = consoleReader.readDate("Check-in date");
        LocalDate checkOutDate = consoleReader.readDate("Check-out date");
        boolean extraBed = consoleReader.readYesNo("Include extra bed (+15/night)?");
        boolean airportPickup = consoleReader.readYesNo("Include airport pickup (+20)?");
        boolean lateCheckout = consoleReader.readYesNo("Include late checkout (+25)?");
        String specialRequests = consoleReader.readOptionalText("Special requests (optional): ");

        CreateBookingCommand createCommand = new CreateBookingCommand(
                bookingService,
                guestId,
                roomNumber,
                checkInDate,
                checkOutDate,
                extraBed,
                airportPickup,
                lateCheckout,
                specialRequests);
        commandHistory.executeCommand(createCommand);
        System.out.println("Created: " + createCommand.getCreatedBooking());
    }

    private void payForBooking() {
        int bookingId = consoleReader.readInt("Booking ID to pay: ");
        Booking paidBooking = bookingService.payBooking(bookingId);
        System.out.println("Payment successful: " + paidBooking);
    }

    private void checkInBooking() {
        int bookingId = consoleReader.readInt("Booking ID to check in: ");
        CheckInCommand checkInCommand = new CheckInCommand(bookingService, bookingId);
        commandHistory.executeCommand(checkInCommand);
        System.out.println("Checked in: " + bookingService.getBookingById(bookingId));
    }

    private void checkOutBooking() {
        int bookingId = consoleReader.readInt("Booking ID to check out: ");
        CheckOutCommand checkOutCommand = new CheckOutCommand(bookingService, housekeepingService, bookingId);
        commandHistory.executeCommand(checkOutCommand);
        System.out.println("Checked out: " + bookingService.getBookingById(bookingId));
    }

    private void cancelBooking() {
        int bookingId = consoleReader.readInt("Booking ID to cancel: ");
        CancelBookingCommand cancelCommand = new CancelBookingCommand(bookingService, bookingId);
        commandHistory.executeCommand(cancelCommand);
        System.out.println("Cancelled booking #" + bookingId + ". Refund issued: " + cancelCommand.getIssuedRefund());
    }

    private void markNoShow() {
        int bookingId = consoleReader.readInt("Booking ID to mark NO_SHOW: ");
        Booking updatedBooking = bookingService.markNoShow(bookingId);
        System.out.println("Updated: " + updatedBooking);
    }

    private void listAllBookings() {
        List<Booking> bookings = bookingService.listAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings exist yet.");
            return;
        }
        for (Booking currentBooking : bookings) {
            System.out.println(currentBooking + " | Extras: " + currentBooking.getBookingExtras());
        }
    }

    private void undoLastAction() {
        ReceptionistCommand undoneCommand = commandHistory.undoLastCommand();
        System.out.println("Undone: " + undoneCommand.describeCommand());
    }

    private void redoLastAction() {
        ReceptionistCommand redoneCommand = commandHistory.redoLastCommand();
        System.out.println("Redone: " + redoneCommand.describeCommand());
    }

    private void showCommandStacks() {
        System.out.println("Undo stack: " + commandHistory.listUndoStackDescriptions());
        System.out.println("Redo stack: " + commandHistory.listRedoStackDescriptions());
    }
}
