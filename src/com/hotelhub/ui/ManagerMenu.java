package com.hotelhub.ui;

import com.hotelhub.exception.HotelHubException;
import com.hotelhub.notification.AuditLogEntry;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.payment.SwitchablePaymentGateway;
import com.hotelhub.pricing.PricingPolicy;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.service.AdjustableClock;
import com.hotelhub.service.AuditLogService;
import com.hotelhub.service.BookingService;
import com.hotelhub.service.MonthlyReport;
import com.hotelhub.service.ReportService;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

public class ManagerMenu {
    private final ConsoleReader consoleReader;
    private final BookingService bookingService;
    private final ReportService reportService;
    private final AuditLogService auditLogService;
    private final SwitchablePaymentGateway switchablePaymentGateway;
    private final PaymentGateway payFastGateway;
    private final PaymentGateway globalPayGateway;
    private final PricingPolicy standardPricingPolicy;
    private final PricingPolicy ramadanPricingPolicy;
    private final RefundPolicy standardRefundPolicy;
    private final RefundPolicy flexibleRefundPolicy;
    private final AdjustableClock adjustableClock;

    public ManagerMenu(
            ConsoleReader consoleReader,
            BookingService bookingService,
            ReportService reportService,
            AuditLogService auditLogService,
            SwitchablePaymentGateway switchablePaymentGateway,
            PaymentGateway payFastGateway,
            PaymentGateway globalPayGateway,
            PricingPolicy standardPricingPolicy,
            PricingPolicy ramadanPricingPolicy,
            RefundPolicy standardRefundPolicy,
            RefundPolicy flexibleRefundPolicy,
            AdjustableClock adjustableClock) {
        this.consoleReader = Objects.requireNonNull(consoleReader);
        this.bookingService = Objects.requireNonNull(bookingService);
        this.reportService = Objects.requireNonNull(reportService);
        this.auditLogService = Objects.requireNonNull(auditLogService);
        this.switchablePaymentGateway = Objects.requireNonNull(switchablePaymentGateway);
        this.payFastGateway = Objects.requireNonNull(payFastGateway);
        this.globalPayGateway = Objects.requireNonNull(globalPayGateway);
        this.standardPricingPolicy = Objects.requireNonNull(standardPricingPolicy);
        this.ramadanPricingPolicy = Objects.requireNonNull(ramadanPricingPolicy);
        this.standardRefundPolicy = Objects.requireNonNull(standardRefundPolicy);
        this.flexibleRefundPolicy = Objects.requireNonNull(flexibleRefundPolicy);
        this.adjustableClock = Objects.requireNonNull(adjustableClock);
    }

    public void display() {
        boolean stayInMenu = true;
        while (stayInMenu) {
            System.out.println();
            System.out.println("--- Manager Menu ---");
            System.out.println("1. View active configuration");
            System.out.println("2. Switch pricing policy (Standard / Ramadan Offer)");
            System.out.println("3. Switch refund policy (Standard / Flexible)");
            System.out.println("4. Switch payment provider (PayFast / GlobalPay)");
            System.out.println("5. Set simulated system date");
            System.out.println("6. Generate and export monthly report");
            System.out.println("7. View audit log");
            System.out.println("0. Back to main menu");

            int selectedOption = consoleReader.readInt("Choose option: ");
            try {
                switch (selectedOption) {
                    case 1 -> showConfiguration();
                    case 2 -> switchPricingPolicy();
                    case 3 -> switchRefundPolicy();
                    case 4 -> switchPaymentProvider();
                    case 5 -> setSystemDate();
                    case 6 -> generateAndExportReport();
                    case 7 -> viewAuditLog();
                    case 0 -> stayInMenu = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (HotelHubException | IllegalArgumentException operationError) {
                System.out.println("Operation failed: " + operationError.getMessage());
            }
        }
    }

    private void showConfiguration() {
        System.out.println("Simulated Date   : " + adjustableClock.currentDate());
        System.out.println("Pricing Policy   : " + bookingService.getActivePricingPolicy().getPolicyName());
        System.out.println("Refund Policy    : " + bookingService.getActiveRefundPolicy().getPolicyName());
        System.out.println("Payment Provider : " + switchablePaymentGateway.getProviderName());
    }

    private void switchPricingPolicy() {
        System.out.println("1. Standard Pricing Policy");
        System.out.println("2. Ramadan Offer Pricing Policy");
        int choice = consoleReader.readInt("Select pricing policy: ");
        PricingPolicy chosenPolicy = choice == 2 ? ramadanPricingPolicy : standardPricingPolicy;
        bookingService.setActivePricingPolicy(chosenPolicy);
        auditLogService.recordEntry("CONFIG_CHANGE", "Pricing policy switched to " + chosenPolicy.getPolicyName());
        System.out.println("Active pricing policy set to: " + chosenPolicy.getPolicyName());
    }

    private void switchRefundPolicy() {
        System.out.println("1. Standard Refund Policy");
        System.out.println("2. Flexible Full Refund Policy");
        int choice = consoleReader.readInt("Select refund policy: ");
        RefundPolicy chosenPolicy = choice == 2 ? flexibleRefundPolicy : standardRefundPolicy;
        bookingService.setActiveRefundPolicy(chosenPolicy);
        auditLogService.recordEntry("CONFIG_CHANGE", "Refund policy switched to " + chosenPolicy.getPolicyName());
        System.out.println("Active refund policy set to: " + chosenPolicy.getPolicyName());
    }

    private void switchPaymentProvider() {
        System.out.println("1. PayFast (limit 5,000.00)");
        System.out.println("2. GlobalPay (limit 3,000.00)");
        int choice = consoleReader.readInt("Select payment provider: ");
        PaymentGateway chosenGateway = choice == 2 ? globalPayGateway : payFastGateway;
        switchablePaymentGateway.switchActiveGateway(chosenGateway);
        auditLogService.recordEntry("CONFIG_CHANGE", "Payment provider switched to " + chosenGateway.getProviderName());
        System.out.println("Active payment provider set to: " + chosenGateway.getProviderName());
    }

    private void setSystemDate() {
        LocalDate targetDate = consoleReader.readDate("Enter simulated date");
        adjustableClock.setDate(targetDate);
        auditLogService.recordEntry("CLOCK_CHANGE", "Simulated date changed to " + targetDate);
        System.out.println("System date is now: " + adjustableClock.currentDate());
    }

    private void generateAndExportReport() {
        YearMonth targetMonth = consoleReader.readYearMonth("Enter report month");
        MonthlyReport report = reportService.generateMonthlyReport(targetMonth);
        System.out.println();
        System.out.println(report.formatAsText());
        Path outputPath = Path.of("reports", "report-" + targetMonth + ".txt");
        try {
            Path exportedPath = reportService.exportMonthlyReport(report, outputPath);
            System.out.println("Report exported to: " + exportedPath.toAbsolutePath());
        } catch (IOException exportError) {
            System.out.println("Failed to export report: " + exportError.getMessage());
        }
    }

    private void viewAuditLog() {
        List<AuditLogEntry> entries = auditLogService.listAllEntries();
        if (entries.isEmpty()) {
            System.out.println("Audit log is empty.");
            return;
        }
        for (AuditLogEntry entry : entries) {
            System.out.println(entry);
        }
    }
}
