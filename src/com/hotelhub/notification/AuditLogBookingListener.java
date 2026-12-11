package com.hotelhub.notification;

import com.hotelhub.service.AuditLogService;
import java.util.Objects;

public class AuditLogBookingListener implements BookingLifecycleListener {
    private final AuditLogService auditLogService;

    public AuditLogBookingListener(AuditLogService auditLogService) {
        this.auditLogService = Objects.requireNonNull(auditLogService, "Audit log service is required.");
    }

    @Override
    public void onBookingStateChanged(BookingStateChangedEvent lifecycleEvent) {
        String transitionLabel = lifecycleEvent.getPreviousStatus() == null
                ? "CREATED -> " + lifecycleEvent.getCurrentStatus()
                : lifecycleEvent.getPreviousStatus() + " -> " + lifecycleEvent.getCurrentStatus();
        String entryDescription = "Booking #" + lifecycleEvent.getTargetBooking().getBookingId()
                + " [" + transitionLabel + "] " + lifecycleEvent.getEventDetails();
        auditLogService.recordEntry("BOOKING_LIFECYCLE", entryDescription);
    }
}
