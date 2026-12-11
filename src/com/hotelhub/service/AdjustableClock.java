package com.hotelhub.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

public class AdjustableClock extends Clock {
    private Instant currentInstant;
    private final ZoneId zoneId;

    public AdjustableClock(LocalDate initialDate, ZoneId zoneId) {
        this.zoneId = Objects.requireNonNull(zoneId, "Zone ID is required.");
        this.currentInstant = Objects.requireNonNull(initialDate, "Initial date is required.")
                .atTime(12, 0)
                .atZone(zoneId)
                .toInstant();
    }

    private AdjustableClock(Instant currentInstant, ZoneId zoneId) {
        this.currentInstant = currentInstant;
        this.zoneId = zoneId;
    }

    public void setDate(LocalDate targetDate) {
        Objects.requireNonNull(targetDate, "Target date is required.");
        this.currentInstant = targetDate.atTime(12, 0).atZone(zoneId).toInstant();
    }

    public void setDateTime(LocalDateTime targetDateTime) {
        Objects.requireNonNull(targetDateTime, "Target date-time is required.");
        this.currentInstant = targetDateTime.atZone(zoneId).toInstant();
    }

    public LocalDate currentDate() {
        return LocalDate.now(this);
    }

    @Override
    public ZoneId getZone() {
        return zoneId;
    }

    @Override
    public Clock withZone(ZoneId targetZone) {
        return new AdjustableClock(currentInstant, targetZone);
    }

    @Override
    public Instant instant() {
        return currentInstant;
    }
}
