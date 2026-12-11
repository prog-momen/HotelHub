package com.hotelhub.service;

import com.hotelhub.notification.AuditLogEntry;
import com.hotelhub.repository.AuditLogRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class AuditLogService {
    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    public AuditLogService(AuditLogRepository auditLogRepository, Clock clock) {
        this.auditLogRepository = Objects.requireNonNull(auditLogRepository, "Audit log repository is required.");
        this.clock = Objects.requireNonNull(clock, "Clock is required.");
    }

    public void recordEntry(String category, String description) {
        int entryId = auditLogRepository.nextId();
        AuditLogEntry createdEntry = new AuditLogEntry(
                entryId,
                LocalDateTime.now(clock),
                category,
                description);
        auditLogRepository.save(createdEntry);
    }

    public List<AuditLogEntry> listAllEntries() {
        return auditLogRepository.findAll();
    }
}
