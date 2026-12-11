package com.hotelhub.repository;

import com.hotelhub.notification.AuditLogEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryAuditLogRepository implements AuditLogRepository {
    private final List<AuditLogEntry> storedEntries = new ArrayList<>();
    private final AtomicInteger sequenceGenerator = new AtomicInteger(1);

    @Override
    public int nextId() {
        return sequenceGenerator.getAndIncrement();
    }

    @Override
    public void save(AuditLogEntry entry) {
        storedEntries.add(entry);
    }

    @Override
    public List<AuditLogEntry> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storedEntries));
    }
}
