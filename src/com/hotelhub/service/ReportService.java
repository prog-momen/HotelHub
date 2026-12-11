package com.hotelhub.service;

import com.hotelhub.model.booking.Booking;
import com.hotelhub.model.value.Money;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.RoomRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.Objects;

public class ReportService {
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public ReportService(RoomRepository roomRepository, BookingRepository bookingRepository) {
        this.roomRepository = Objects.requireNonNull(roomRepository, "Room repository is required.");
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "Booking repository is required.");
    }

    public MonthlyReport generateMonthlyReport(YearMonth targetMonth) {
        Objects.requireNonNull(targetMonth, "Target month is required.");
        int totalRooms = roomRepository.findAll().size();
        int daysInMonth = targetMonth.lengthOfMonth();
        int availableRoomNights = totalRooms * daysInMonth;

        int bookedRoomNights = 0;
        Money grossRevenue = Money.ZERO;
        Money totalRefunds = Money.ZERO;

        for (Booking candidateBooking : bookingRepository.findAll()) {
            if (candidateBooking.countsTowardMonthlyOccupancy()) {
                bookedRoomNights += candidateBooking.getStayPeriod().nightsWithinMonth(targetMonth);
            }
            YearMonth checkInMonth = YearMonth.from(candidateBooking.getStayPeriod().getCheckInDate());
            if (checkInMonth.equals(targetMonth)) {
                grossRevenue = grossRevenue.add(candidateBooking.getPaidAmount());
                totalRefunds = totalRefunds.add(candidateBooking.getRefundedAmount());
            }
        }

        double occupancyPercentage = availableRoomNights == 0
                ? 0.0
                : (bookedRoomNights * 100.0) / availableRoomNights;
        Money netRevenue = grossRevenue.subtract(totalRefunds);

        return new MonthlyReport(
                targetMonth,
                totalRooms,
                daysInMonth,
                bookedRoomNights,
                occupancyPercentage,
                grossRevenue,
                totalRefunds,
                netRevenue);
    }

    public Path exportMonthlyReport(MonthlyReport report, Path outputFilePath) throws IOException {
        Objects.requireNonNull(report, "Report is required.");
        Objects.requireNonNull(outputFilePath, "Output path is required.");
        Path parentDirectory = outputFilePath.getParent();
        if (parentDirectory != null) {
            Files.createDirectories(parentDirectory);
        }
        Files.writeString(outputFilePath, report.formatAsText() + System.lineSeparator(), StandardCharsets.UTF_8);
        return outputFilePath;
    }
}
