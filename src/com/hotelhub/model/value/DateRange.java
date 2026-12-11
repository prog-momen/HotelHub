package com.hotelhub.model.value;

import com.hotelhub.exception.InvalidDateRangeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class DateRange {
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;

    private DateRange(LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            throw new InvalidDateRangeException("Check-in and check-out dates are required.");
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            throw new InvalidDateRangeException(
                    "Check-out date (" + checkOutDate + ") must be strictly after check-in date (" + checkInDate + ").");
        }
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public static DateRange of(LocalDate checkInDate, LocalDate checkOutDate) {
        return new DateRange(checkInDate, checkOutDate);
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public int numberOfNights() {
        return (int) ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public boolean overlaps(DateRange candidateRange) {
        Objects.requireNonNull(candidateRange, "Candidate date range must not be null.");
        return checkInDate.isBefore(candidateRange.checkOutDate)
                && candidateRange.checkInDate.isBefore(checkOutDate);
    }

    public int nightsWithinMonth(YearMonth targetMonth) {
        Objects.requireNonNull(targetMonth, "Target month must not be null.");
        LocalDate monthStart = targetMonth.atDay(1);
        LocalDate nextMonthStart = targetMonth.plusMonths(1).atDay(1);
        LocalDate overlapStart = checkInDate.isAfter(monthStart) ? checkInDate : monthStart;
        LocalDate overlapEnd = checkOutDate.isBefore(nextMonthStart) ? checkOutDate : nextMonthStart;
        if (!overlapEnd.isAfter(overlapStart)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(overlapStart, overlapEnd);
    }

    @Override
    public boolean equals(Object candidateObject) {
        if (this == candidateObject) {
            return true;
        }
        if (candidateObject == null || getClass() != candidateObject.getClass()) {
            return false;
        }
        DateRange otherRange = (DateRange) candidateObject;
        return checkInDate.equals(otherRange.checkInDate) && checkOutDate.equals(otherRange.checkOutDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkInDate, checkOutDate);
    }

    @Override
    public String toString() {
        return checkInDate + " -> " + checkOutDate + " (" + numberOfNights() + " nights)";
    }
}
