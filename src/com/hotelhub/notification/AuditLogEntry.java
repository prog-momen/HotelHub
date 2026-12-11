package com.hotelhub.notification;

import java.time.LocalDateTime;
import java.util.Objects;

public final class AuditLogEntry {
    private final int entryId;
    private final LocalDateTime timestamp;
    private final String category;
    private final String description;

    public AuditLogEntry(int entryId, LocalDateTime timestamp, String category, String description) {
        if (entryId <= 0) {
            throw new IllegalArgumentException("Audit log entry ID must be positive.");
        }
        this.entryId = entryId;
        this.timestamp = Objects.requireNonNull(timestamp, "Timestamp is required.");
        this.category = Objects.requireNonNull(category, "Category is required.");
        this.description = Objects.requireNonNull(description, "Description is required.");
    }

    public int getEntryId() {
        return entryId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] #" + entryId + " [" + category + "] " + description;
    }
}
