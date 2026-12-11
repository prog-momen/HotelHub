package com.hotelhub.ui;

import com.hotelhub.command.CancelBookingCommand;
import com.hotelhub.command.CheckInCommand;
import com.hotelhub.command.CheckOutCommand;
import com.hotelhub.command.CreateBookingCommand;
import com.hotelhub.exception.InvalidEmailException;
import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.booking.BookingStatus;
import com.hotelhub.model.guest.Guest;
import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.housekeeping.HousekeepingTask;
import com.hotelhub.model.housekeeping.HousekeepingTaskStatus;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.room.RoomStatus;
import com.hotelhub.model.value.Money;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class AcceptanceScenarioRunner {
    private final HotelEnvironmentFactory environmentFactory;

    public AcceptanceScenarioRunner(HotelEnvironmentFactory environmentFactory) {
        this.environmentFactory = Objects.requireNonNull(environmentFactory, "Environment factory is required.");
    }

    public int runAllScenarios() {
        System.out.println();
        System.out.println("=========================================================================");
        System.out.println("               HOTELHUB ACCEPTANCE SCENARIOS (APPENDIX A)                ");
        System.out.println("=========================================================================");

        int pricingPasses = executePricingScenarios();
        int paymentPasses = executePaymentScenarios();
        int refundPasses = executeRefundScenarios();
        int lifecycleAndUndoPasses = executeLifecycleAndUndoScenarios();

        int passedCount = pricingPasses + paymentPasses + refundPasses + lifecycleAndUndoPasses;
        int totalCount = 24;

        System.out.println("=========================================================================");
        System.out.println("SUMMARY: " + passedCount + " / " + totalCount + " scenarios passed.");
        System.out.println("=========================================================================");
        return passedCount;
    }

    private int executePricingScenarios() {
        int passed = 0;
        HotelEnvironment env = environmentFactory.createEnvironment(false);
        Guest regularGuest = env.getGuestService().registerGuest("Regular Guest", "reg@mail.com", "0599000001", MembershipLevel.REGULAR);
        Guest silverGuest = env.getGuestService().registerGuest("Silver Guest", "sil@mail.com", "0599000002", MembershipLevel.SILVER);
        Guest goldGuest = env.getGuestService().registerGuest("Gold Guest", "gold@mail.com", "0599000003", MembershipLevel.GOLD);

        Booking p1Booking = env.getBookingService().createBooking(
                regularGuest.getGuestId(), 101,
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13),
                false, false, false, "");
        if (reportResult("P1", "174.00", p1Booking.getTotalPrice().toString(),
                p1Booking.getTotalPrice().equals(Money.of("174.00")))) {
            passed++;
        }

        Booking p2Booking = env.getBookingService().createBooking(
                silverGuest.getGuestId(), 201,
                LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 7),
                true, false, false, "");
        if (reportResult("P2", "231.42", p2Booking.getTotalPrice().toString(),
                p2Booking.getTotalPrice().equals(Money.of("231.42")))) {
            passed++;
        }

        Booking p3Booking = env.getBookingService().createBooking(
                goldGuest.getGuestId(), 301,
                LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 9),
                false, true, true, "");
        if (reportResult("P3", "1702.56", p3Booking.getTotalPrice().toString(),
                p3Booking.getTotalPrice().equals(Money.of("1702.56")))) {
            passed++;
        }

        env.getBookingService().setActivePricingPolicy(env.getRamadanPricingPolicy());
        Booking p4Booking = env.getBookingService().createBooking(
                regularGuest.getGuestId(), 202,
                LocalDate.of(2026, 2, 15), LocalDate.of(2026, 2, 18),
                false, false, false, "");
        if (reportResult("P4", "266.22", p4Booking.getTotalPrice().toString(),
                p4Booking.getTotalPrice().equals(Money.of("266.22")))) {
            passed++;
        }

        Money p2AfterSwitch = env.getBookingService().getBookingById(p2Booking.getBookingId()).getTotalPrice();
        if (reportResult("P5", "231.42 (unchanged)", p2AfterSwitch.toString(),
                p2AfterSwitch.equals(Money.of("231.42")))) {
            passed++;
        }

        return passed;
    }

    private int executePaymentScenarios() {
        int passed = 0;
        HotelEnvironment env = environmentFactory.createEnvironment(false);
        Guest regularGuest = env.getGuestService().registerGuest("Ahmad", "ahmad@mail.com", "0599111111", MembershipLevel.REGULAR);

        env.getSwitchablePaymentGateway().switchActiveGateway(env.getPayFastGateway());
        Booking p1Booking = env.getBookingService().createBooking(
                regularGuest.getGuestId(), 101,
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13),
                false, false, false, "");
        env.getBookingService().payBooking(p1Booking.getBookingId());
        if (reportResult("Y1", "CONFIRMED", p1Booking.getStatus().toString(),
                p1Booking.getStatus() == BookingStatus.CONFIRMED)) {
            passed++;
        }

        env.getSwitchablePaymentGateway().switchActiveGateway(env.getGlobalPayGateway());
        Booking y2Booking = env.getBookingService().createBooking(
                regularGuest.getGuestId(), 301,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 21),
                false, false, false, "");
        String y2Outcome;
        try {
            env.getBookingService().payBooking(y2Booking.getBookingId());
            y2Outcome = "Accepted unexpectedly";
        } catch (PaymentDeclinedException declined) {
            y2Outcome = "Declined (" + declined.getMessage() + "); status=" + y2Booking.getStatus();
        }
        if (reportResult("Y2", "Declined; total=3784.50; status=PENDING",
                y2Outcome + "; total=" + y2Booking.getTotalPrice(),
                y2Booking.getTotalPrice().equals(Money.of("3784.50"))
                        && y2Booking.getStatus() == BookingStatus.PENDING)) {
            passed++;
        }

        env.getSwitchablePaymentGateway().switchActiveGateway(env.getPayFastGateway());
        env.getBookingService().payBooking(y2Booking.getBookingId());
        if (reportResult("Y3", "CONFIRMED", y2Booking.getStatus().toString(),
                y2Booking.getStatus() == BookingStatus.CONFIRMED)) {
            passed++;
        }

        return passed;
    }

    private int executeRefundScenarios() {
        int passed = 0;

        Money r1Refund = runSingleCancellation(LocalDate.of(2026, 3, 1), MembershipLevel.REGULAR,
                101, LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13), false, false, true);
        if (reportResult("R1", "174.00", r1Refund.toString(), r1Refund.equals(Money.of("174.00")))) {
            passed++;
        }

        Money r2Refund = runSingleCancellation(LocalDate.of(2026, 3, 6), MembershipLevel.REGULAR,
                101, LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13), false, false, true);
        if (reportResult("R2", "87.00", r2Refund.toString(), r2Refund.equals(Money.of("87.00")))) {
            passed++;
        }

        Money r3Refund = runSingleCancellation(LocalDate.of(2026, 3, 9), MembershipLevel.REGULAR,
                101, LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13), false, false, true);
        if (reportResult("R3", "0.00", r3Refund.toString(), r3Refund.equals(Money.of("0.00")))) {
            passed++;
        }

        Money r4Refund = runSingleCancellation(LocalDate.of(2026, 6, 30), MembershipLevel.GOLD,
                301, LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 9), true, true, true);
        if (reportResult("R4", "1702.56", r4Refund.toString(), r4Refund.equals(Money.of("1702.56")))) {
            passed++;
        }

        HotelEnvironment r5Env = environmentFactory.createEnvironment(false);
        Guest pendingGuest = r5Env.getGuestService().registerGuest("Sara", "sara@mail.com", "", MembershipLevel.REGULAR);
        Booking pendingBooking = r5Env.getBookingService().createBooking(
                pendingGuest.getGuestId(), 102,
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 3),
                false, false, false, "");
        Money r5Refund = r5Env.getBookingService().cancelBooking(pendingBooking.getBookingId());
        if (reportResult("R5", "CANCELLED, refund=0.00",
                pendingBooking.getStatus() + ", refund=" + r5Refund,
                pendingBooking.getStatus() == BookingStatus.CANCELLED && r5Refund.isZero())) {
            passed++;
        }

        return passed;
    }

    private Money runSingleCancellation(
            LocalDate cancellationDate,
            MembershipLevel membershipLevel,
            int roomNumber,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            boolean airportPickup,
            boolean lateCheckout,
            boolean payBeforeCancel) {
        HotelEnvironment env = environmentFactory.createEnvironment(false);
        Guest guest = env.getGuestService().registerGuest("Guest", "guest@mail.com", "0599123456", membershipLevel);
        Booking booking = env.getBookingService().createBooking(
                guest.getGuestId(), roomNumber, checkInDate, checkOutDate,
                false, airportPickup, lateCheckout, "");
        if (payBeforeCancel) {
            env.getBookingService().payBooking(booking.getBookingId());
        }
        env.getClock().setDate(cancellationDate);
        return env.getBookingService().cancelBooking(booking.getBookingId());
    }

    private int executeLifecycleAndUndoScenarios() {
        int passed = 0;
        HotelEnvironment env = environmentFactory.createEnvironment(false);
        Guest guestWithPhone = env.getGuestService().registerGuest("Lina", "lina@mail.com", "0599222222", MembershipLevel.REGULAR);

        env.getBookingService().createBooking(
                guestWithPhone.getGuestId(), 201,
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13),
                false, false, false, "");
        boolean l1Rejected = false;
        String l1Actual;
        try {
            env.getBookingService().createBooking(
                    guestWithPhone.getGuestId(), 201,
                    LocalDate.of(2026, 3, 12), LocalDate.of(2026, 3, 14),
                    false, false, false, "");
            l1Actual = "Accepted unexpectedly";
        } catch (RoomNotAvailableException unavailable) {
            l1Rejected = true;
            l1Actual = "Rejected: " + unavailable.getMessage();
        }
        if (reportResult("L1", "Rejected: room not available", l1Actual, l1Rejected)) {
            passed++;
        }

        Booking l2Booking = env.getBookingService().createBooking(
                guestWithPhone.getGuestId(), 201,
                LocalDate.of(2026, 3, 13), LocalDate.of(2026, 3, 15),
                false, false, false, "");
        if (reportResult("L2", "Accepted (PENDING)", l2Booking.getStatus().toString(),
                l2Booking.getStatus() == BookingStatus.PENDING)) {
            passed++;
        }

        boolean l3Rejected = false;
        String l3Actual;
        try {
            env.getBookingService().createBooking(
                    guestWithPhone.getGuestId(), 302,
                    LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 12),
                    false, false, false, "");
            l3Actual = "Accepted unexpectedly";
        } catch (RoomNotAvailableException maintenanceError) {
            l3Rejected = true;
            l3Actual = "Rejected: " + maintenanceError.getMessage();
        }
        if (reportResult("L3", "Rejected (MAINTENANCE)", l3Actual, l3Rejected)) {
            passed++;
        }

        boolean l4Rejected = false;
        String l4Actual;
        try {
            env.getBookingService().checkIn(l2Booking.getBookingId());
            l4Actual = "Checked in unexpectedly";
        } catch (InvalidStateTransitionException transitionError) {
            l4Rejected = true;
            l4Actual = "Rejected: " + transitionError.getMessage();
        }
        if (reportResult("L4", "Rejected: invalid state transition", l4Actual, l4Rejected)) {
            passed++;
        }

        HotelEnvironment l5Env = environmentFactory.createEnvironment(false);
        Guest flowGuest = l5Env.getGuestService().registerGuest("Omar", "omar@mail.com", "0599333333", MembershipLevel.REGULAR);
        l5Env.getClock().setDate(LocalDate.of(2026, 5, 1));
        CreateBookingCommand createCmd = new CreateBookingCommand(
                l5Env.getBookingService(), flowGuest.getGuestId(), 101,
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 3),
                false, false, false, "");
        l5Env.getCommandHistory().executeCommand(createCmd);
        Booking flowBooking = createCmd.getCreatedBooking();
        l5Env.getBookingService().payBooking(flowBooking.getBookingId());
        l5Env.getCommandHistory().executeCommand(new CheckInCommand(l5Env.getBookingService(), flowBooking.getBookingId()));
        l5Env.getClock().setDate(LocalDate.of(2026, 5, 3));
        l5Env.getCommandHistory().executeCommand(new CheckOutCommand(
                l5Env.getBookingService(), l5Env.getHousekeepingService(), flowBooking.getBookingId()));

        Room room101 = l5Env.getRoomService().getRoomByNumber(101);
        List<HousekeepingTask> pendingAfterCheckout = l5Env.getHousekeepingService().listPendingTasks();
        int emailCountAfterL5 = l5Env.getNotificationTracker().getSentEmails().size();
        int smsCountAfterL5 = l5Env.getNotificationTracker().getSentSmsMessages().size();
        int auditCountAfterL5 = l5Env.getAuditLogService().listAllEntries().size();
        boolean l5Ok = flowBooking.getStatus() == BookingStatus.CHECKED_OUT
                && room101.getCurrentStatus() == RoomStatus.DIRTY
                && pendingAfterCheckout.size() == 1
                && emailCountAfterL5 == 4
                && smsCountAfterL5 == 4
                && auditCountAfterL5 >= 4;
        if (reportResult("L5",
                "CHECKED_OUT, DIRTY, 1 task, 4 emails, 4 SMS, audit>=4",
                flowBooking.getStatus() + ", " + room101.getCurrentStatus()
                        + ", tasks=" + pendingAfterCheckout.size()
                        + ", emails=" + emailCountAfterL5
                        + ", sms=" + smsCountAfterL5
                        + ", audit=" + auditCountAfterL5,
                l5Ok)) {
            passed++;
        }

        l5Env.getCommandHistory().undoLastCommand();
        boolean u1Ok = flowBooking.getStatus() == BookingStatus.CHECKED_IN
                && room101.getCurrentStatus() == RoomStatus.OCCUPIED
                && l5Env.getHousekeepingService().listPendingTasks().isEmpty();
        if (reportResult("U1",
                "CHECKED_IN, OCCUPIED, 0 tasks",
                flowBooking.getStatus() + ", " + room101.getCurrentStatus()
                        + ", tasks=" + l5Env.getHousekeepingService().listPendingTasks().size(),
                u1Ok)) {
            passed++;
        }

        l5Env.getCommandHistory().redoLastCommand();
        List<HousekeepingTask> tasksAfterU2 = l5Env.getHousekeepingService().listPendingTasks();
        boolean u2Ok = flowBooking.getStatus() == BookingStatus.CHECKED_OUT
                && room101.getCurrentStatus() == RoomStatus.DIRTY
                && tasksAfterU2.size() == 1;
        if (reportResult("U2",
                "CHECKED_OUT, DIRTY, 1 task",
                flowBooking.getStatus() + ", " + room101.getCurrentStatus()
                        + ", tasks=" + tasksAfterU2.size(),
                u2Ok)) {
            passed++;
        }

        HousekeepingTask completedTask = l5Env.getHousekeepingService()
                .completeTaskAndCleanRoom(tasksAfterU2.get(0).getTaskId());
        boolean l6Ok = room101.getCurrentStatus() == RoomStatus.AVAILABLE
                && completedTask.getTaskStatus() == HousekeepingTaskStatus.COMPLETED;
        if (reportResult("L6",
                "AVAILABLE, COMPLETED",
                room101.getCurrentStatus() + ", " + completedTask.getTaskStatus(),
                l6Ok)) {
            passed++;
        }

        HotelEnvironment l7Env = environmentFactory.createEnvironment(false);
        Guest noPhoneGuest = l7Env.getGuestService().registerGuest("Noor", "noor@mail.com", "", MembershipLevel.REGULAR);
        Booking l7Booking = l7Env.getBookingService().createBooking(
                noPhoneGuest.getGuestId(), 102,
                LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 3),
                false, false, false, "");
        l7Env.getNotificationTracker().resetCounts();
        l7Env.getBookingService().payBooking(l7Booking.getBookingId());
        int l7Emails = l7Env.getNotificationTracker().getSentEmails().size();
        int l7Sms = l7Env.getNotificationTracker().getSentSmsMessages().size();
        if (reportResult("L7", "emails=1, sms=0", "emails=" + l7Emails + ", sms=" + l7Sms,
                l7Emails == 1 && l7Sms == 0)) {
            passed++;
        }

        boolean l8Rejected = false;
        String l8Actual;
        try {
            l7Env.getGuestService().registerGuest("Ahmad", "ahmad.mail.com", "", MembershipLevel.REGULAR);
            l8Actual = "Accepted unexpectedly";
        } catch (InvalidEmailException emailError) {
            l8Rejected = true;
            l8Actual = "Rejected: " + emailError.getMessage();
        }
        if (reportResult("L8", "Rejected: invalid email", l8Actual, l8Rejected)) {
            passed++;
        }

        HotelEnvironment u3Env = environmentFactory.createEnvironment(false);
        Guest u3Guest = u3Env.getGuestService().registerGuest("Ahmad", "ahmad@mail.com", "", MembershipLevel.REGULAR);
        Booking p1ForU3 = u3Env.getBookingService().createBooking(
                u3Guest.getGuestId(), 101,
                LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 13),
                false, false, false, "");
        u3Env.getBookingService().payBooking(p1ForU3.getBookingId());
        u3Env.getClock().setDate(LocalDate.of(2026, 3, 1));
        CancelBookingCommand cancelCmd = new CancelBookingCommand(u3Env.getBookingService(), p1ForU3.getBookingId());
        u3Env.getCommandHistory().executeCommand(cancelCmd);
        boolean u3Refused = false;
        String u3Actual;
        try {
            u3Env.getCommandHistory().undoLastCommand();
            u3Actual = "Undone unexpectedly";
        } catch (UndoNotAllowedException undoError) {
            u3Refused = true;
            u3Actual = "Refused: " + undoError.getMessage();
        }
        if (reportResult("U3", "Refused: refunded cancellation cannot be undone", u3Actual, u3Refused)) {
            passed++;
        }

        return passed;
    }

    private boolean reportResult(String scenarioCode, String expectedResult, String actualResult, boolean passed) {
        String statusLabel = passed ? "PASS" : "FAIL";
        System.out.printf("[%s] %-3s | Expected: %-45s | Actual: %s%n",
                statusLabel, scenarioCode, expectedResult, actualResult);
        return passed;
    }
}
