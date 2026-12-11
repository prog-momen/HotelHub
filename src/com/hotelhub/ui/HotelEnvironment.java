package com.hotelhub.ui;

import com.hotelhub.command.CommandHistory;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.payment.SwitchablePaymentGateway;
import com.hotelhub.pricing.PricingPolicy;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.service.AdjustableClock;
import com.hotelhub.service.AuditLogService;
import com.hotelhub.service.BookingService;
import com.hotelhub.service.GuestService;
import com.hotelhub.service.HousekeepingService;
import com.hotelhub.service.ReportService;
import com.hotelhub.service.RoomService;
import java.util.Objects;

public final class HotelEnvironment {
    private final AdjustableClock clock;
    private final RoomService roomService;
    private final GuestService guestService;
    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final ReportService reportService;
    private final AuditLogService auditLogService;
    private final CommandHistory commandHistory;
    private final SwitchablePaymentGateway switchablePaymentGateway;
    private final PaymentGateway payFastGateway;
    private final PaymentGateway globalPayGateway;
    private final PricingPolicy standardPricingPolicy;
    private final PricingPolicy ramadanPricingPolicy;
    private final RefundPolicy standardRefundPolicy;
    private final RefundPolicy flexibleRefundPolicy;
    private final NotificationTracker notificationTracker;

    public HotelEnvironment(
            AdjustableClock clock,
            RoomService roomService,
            GuestService guestService,
            BookingService bookingService,
            HousekeepingService housekeepingService,
            ReportService reportService,
            AuditLogService auditLogService,
            CommandHistory commandHistory,
            SwitchablePaymentGateway switchablePaymentGateway,
            PaymentGateway payFastGateway,
            PaymentGateway globalPayGateway,
            PricingPolicy standardPricingPolicy,
            PricingPolicy ramadanPricingPolicy,
            RefundPolicy standardRefundPolicy,
            RefundPolicy flexibleRefundPolicy,
            NotificationTracker notificationTracker) {
        this.clock = Objects.requireNonNull(clock);
        this.roomService = Objects.requireNonNull(roomService);
        this.guestService = Objects.requireNonNull(guestService);
        this.bookingService = Objects.requireNonNull(bookingService);
        this.housekeepingService = Objects.requireNonNull(housekeepingService);
        this.reportService = Objects.requireNonNull(reportService);
        this.auditLogService = Objects.requireNonNull(auditLogService);
        this.commandHistory = Objects.requireNonNull(commandHistory);
        this.switchablePaymentGateway = Objects.requireNonNull(switchablePaymentGateway);
        this.payFastGateway = Objects.requireNonNull(payFastGateway);
        this.globalPayGateway = Objects.requireNonNull(globalPayGateway);
        this.standardPricingPolicy = Objects.requireNonNull(standardPricingPolicy);
        this.ramadanPricingPolicy = Objects.requireNonNull(ramadanPricingPolicy);
        this.standardRefundPolicy = Objects.requireNonNull(standardRefundPolicy);
        this.flexibleRefundPolicy = Objects.requireNonNull(flexibleRefundPolicy);
        this.notificationTracker = Objects.requireNonNull(notificationTracker);
    }

    public AdjustableClock getClock() {
        return clock;
    }

    public RoomService getRoomService() {
        return roomService;
    }

    public GuestService getGuestService() {
        return guestService;
    }

    public BookingService getBookingService() {
        return bookingService;
    }

    public HousekeepingService getHousekeepingService() {
        return housekeepingService;
    }

    public ReportService getReportService() {
        return reportService;
    }

    public AuditLogService getAuditLogService() {
        return auditLogService;
    }

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    public SwitchablePaymentGateway getSwitchablePaymentGateway() {
        return switchablePaymentGateway;
    }

    public PaymentGateway getPayFastGateway() {
        return payFastGateway;
    }

    public PaymentGateway getGlobalPayGateway() {
        return globalPayGateway;
    }

    public PricingPolicy getStandardPricingPolicy() {
        return standardPricingPolicy;
    }

    public PricingPolicy getRamadanPricingPolicy() {
        return ramadanPricingPolicy;
    }

    public RefundPolicy getStandardRefundPolicy() {
        return standardRefundPolicy;
    }

    public RefundPolicy getFlexibleRefundPolicy() {
        return flexibleRefundPolicy;
    }

    public NotificationTracker getNotificationTracker() {
        return notificationTracker;
    }
}
