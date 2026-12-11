package com.hotelhub.service;

import com.hotelhub.model.value.Money;
import java.time.YearMonth;
import java.util.Objects;

public final class MonthlyReport {
    private final YearMonth reportMonth;
    private final int totalRooms;
    private final int daysInMonth;
    private final int bookedRoomNights;
    private final double occupancyPercentage;
    private final Money grossRevenue;
    private final Money totalRefunds;
    private final Money netRevenue;

    public MonthlyReport(
            YearMonth reportMonth,
            int totalRooms,
            int daysInMonth,
            int bookedRoomNights,
            double occupancyPercentage,
            Money grossRevenue,
            Money totalRefunds,
            Money netRevenue) {
        this.reportMonth = Objects.requireNonNull(reportMonth, "Report month is required.");
        this.totalRooms = totalRooms;
        this.daysInMonth = daysInMonth;
        this.bookedRoomNights = bookedRoomNights;
        this.occupancyPercentage = occupancyPercentage;
        this.grossRevenue = Objects.requireNonNull(grossRevenue, "Gross revenue is required.");
        this.totalRefunds = Objects.requireNonNull(totalRefunds, "Total refunds is required.");
        this.netRevenue = Objects.requireNonNull(netRevenue, "Net revenue is required.");
    }

    public YearMonth getReportMonth() {
        return reportMonth;
    }

    public int getTotalRooms() {
        return totalRooms;
    }

    public int getDaysInMonth() {
        return daysInMonth;
    }

    public int getBookedRoomNights() {
        return bookedRoomNights;
    }

    public double getOccupancyPercentage() {
        return occupancyPercentage;
    }

    public Money getGrossRevenue() {
        return grossRevenue;
    }

    public Money getTotalRefunds() {
        return totalRefunds;
    }

    public Money getNetRevenue() {
        return netRevenue;
    }

    public String formatAsText() {
        int availableRoomNights = totalRooms * daysInMonth;
        return String.join(
                System.lineSeparator(),
                "==========================================",
                "HOTELHUB MONTHLY REPORT - " + reportMonth,
                "==========================================",
                "Total Rooms          : " + totalRooms,
                "Days in Month        : " + daysInMonth,
                "Available Room-Nights: " + availableRoomNights,
                "Booked Room-Nights   : " + bookedRoomNights,
                String.format("Occupancy Rate       : %.2f%%", occupancyPercentage),
                "Gross Paid Revenue   : " + grossRevenue,
                "Total Refunds Issued : " + totalRefunds,
                "Net Revenue          : " + netRevenue,
                "==========================================");
    }
}
