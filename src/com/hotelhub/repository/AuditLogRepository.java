package com.hotelhub.repository;

import com.hotelhub.notification.AuditLogEntry;
import java.util.List;

public interface AuditLogRepository {
    int nextId();

    void save(AuditLogEntry entry);

    List<AuditLogEntry> findAll();
}
