package com.hotelhub;

import com.hotelhub.command.CommandHistory;
import com.hotelhub.model.room.DoubleRoomFactory;
import com.hotelhub.model.room.Room;
import com.hotelhub.model.room.RoomConfigurationLoader;
import com.hotelhub.model.room.RoomFactoryRegistry;
import com.hotelhub.model.room.SingleRoomFactory;
import com.hotelhub.model.room.SuiteRoomFactory;
import com.hotelhub.notification.AuditLogBookingListener;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.notification.ConsoleEmailSender;
import com.hotelhub.notification.ConsoleSmsSender;
import com.hotelhub.notification.EmailNotificationListener;
import com.hotelhub.notification.EmailSender;
import com.hotelhub.notification.HousekeepingCheckOutListener;
import com.hotelhub.notification.InMemoryBookingEventPublisher;
import com.hotelhub.notification.SmsNotificationListener;
import com.hotelhub.notification.SmsSender;
import com.hotelhub.payment.GlobalPayGatewayAdapter;
import com.hotelhub.payment.PayFastGatewayAdapter;
import com.hotelhub.payment.PaymentGateway;
import com.hotelhub.payment.SwitchablePaymentGateway;
import com.hotelhub.pricing.FlexibleRefundPolicy;
import com.hotelhub.pricing.PricingPolicy;
import com.hotelhub.pricing.RamadanOfferPricingPolicy;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.pricing.StandardPricingPolicy;
import com.hotelhub.pricing.StandardRefundPolicy;
import com.hotelhub.repository.AuditLogRepository;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.GuestRepository;
import com.hotelhub.repository.HousekeepingTaskRepository;
import com.hotelhub.repository.InMemoryAuditLogRepository;
import com.hotelhub.repository.InMemoryBookingRepository;
import com.hotelhub.repository.InMemoryGuestRepository;
import com.hotelhub.repository.InMemoryHousekeepingTaskRepository;
import com.hotelhub.repository.InMemoryRoomRepository;
import com.hotelhub.repository.RoomRepository;
import com.hotelhub.service.AdjustableClock;
import com.hotelhub.service.AuditLogService;
import com.hotelhub.service.BookingService;
import com.hotelhub.service.GuestService;
import com.hotelhub.service.HousekeepingService;
import com.hotelhub.service.ReportService;
import com.hotelhub.service.RoomService;
import com.hotelhub.ui.AcceptanceScenarioRunner;
import com.hotelhub.ui.ConsoleReader;
import com.hotelhub.ui.HotelConsoleApplication;
import com.hotelhub.ui.HotelEnvironment;
import com.hotelhub.ui.HotelEnvironmentFactory;
import com.hotelhub.ui.HousekeepingMenu;
import com.hotelhub.ui.ManagerMenu;
import com.hotelhub.ui.NotificationTracker;
import com.hotelhub.ui.ReceptionistMenu;
import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path ROOM_CONFIG_PATH = Path.of("rooms.txt");

    public static void main(String[] commandLineArguments) {
        HotelEnvironmentFactory environmentFactory = Main::buildEnvironment;
        HotelEnvironment interactiveEnvironment = environmentFactory.createEnvironment(true);

        ConsoleReader consoleReader = new ConsoleReader(new Scanner(System.in));
        ReceptionistMenu receptionistMenu = new ReceptionistMenu(
                consoleReader,
                interactiveEnvironment.getRoomService(),
                interactiveEnvironment.getGuestService(),
                interactiveEnvironment.getBookingService(),
                interactiveEnvironment.getHousekeepingService(),
                interactiveEnvironment.getCommandHistory());
        HousekeepingMenu housekeepingMenu = new HousekeepingMenu(
                consoleReader,
                interactiveEnvironment.getHousekeepingService(),
                interactiveEnvironment.getRoomService());
        ManagerMenu managerMenu = new ManagerMenu(
                consoleReader,
                interactiveEnvironment.getBookingService(),
                interactiveEnvironment.getReportService(),
                interactiveEnvironment.getAuditLogService(),
                interactiveEnvironment.getSwitchablePaymentGateway(),
                interactiveEnvironment.getPayFastGateway(),
                interactiveEnvironment.getGlobalPayGateway(),
                interactiveEnvironment.getStandardPricingPolicy(),
                interactiveEnvironment.getRamadanPricingPolicy(),
                interactiveEnvironment.getStandardRefundPolicy(),
                interactiveEnvironment.getFlexibleRefundPolicy(),
                interactiveEnvironment.getClock());
        AcceptanceScenarioRunner scenarioRunner = new AcceptanceScenarioRunner(environmentFactory);

        HotelConsoleApplication consoleApplication = new HotelConsoleApplication(
                consoleReader,
                receptionistMenu,
                housekeepingMenu,
                managerMenu,
                scenarioRunner);

        if (commandLineArguments.length > 0 && "--run-scenarios".equalsIgnoreCase(commandLineArguments[0])) {
            scenarioRunner.runAllScenarios();
            return;
        }
        consoleApplication.run();
    }

    private static HotelEnvironment buildEnvironment(boolean printNotifications) {
        AdjustableClock adjustableClock = new AdjustableClock(LocalDate.now(), ZoneId.systemDefault());

        RoomFactoryRegistry roomFactoryRegistry = new RoomFactoryRegistry(List.of(
                new SingleRoomFactory(),
                new DoubleRoomFactory(),
                new SuiteRoomFactory()));
        RoomConfigurationLoader roomLoader = new RoomConfigurationLoader(roomFactoryRegistry);
        RoomRepository roomRepository = new InMemoryRoomRepository();
        for (Room loadedRoom : roomLoader.loadFromFile(ROOM_CONFIG_PATH)) {
            roomRepository.save(loadedRoom);
        }

        GuestRepository guestRepository = new InMemoryGuestRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        HousekeepingTaskRepository housekeepingTaskRepository = new InMemoryHousekeepingTaskRepository();
        AuditLogRepository auditLogRepository = new InMemoryAuditLogRepository();

        AuditLogService auditLogService = new AuditLogService(auditLogRepository, adjustableClock);
        HousekeepingService housekeepingService = new HousekeepingService(
                housekeepingTaskRepository, roomRepository, adjustableClock);
        RoomService roomService = new RoomService(roomRepository, bookingRepository);
        GuestService guestService = new GuestService(guestRepository);
        ReportService reportService = new ReportService(roomRepository, bookingRepository);

        EmailSender baseEmailSender = printNotifications
                ? new ConsoleEmailSender()
                : (recipient, subject, body) -> { };
        SmsSender baseSmsSender = printNotifications
                ? new ConsoleSmsSender()
                : (phoneNumber, message) -> { };
        NotificationTracker notificationTracker = new NotificationTracker(baseEmailSender, baseSmsSender);

        BookingEventPublisher eventPublisher = new InMemoryBookingEventPublisher(
                List.of(
                        new EmailNotificationListener(notificationTracker),
                        new SmsNotificationListener(notificationTracker),
                        new AuditLogBookingListener(auditLogService)),
                List.of(new HousekeepingCheckOutListener(housekeepingService)));

        PaymentGateway payFastGateway = new PayFastGatewayAdapter(
                new PayFastClient(), "MERCHANT-HOTELHUB-01", "USD");
        PaymentGateway globalPayGateway = new GlobalPayGatewayAdapter(
                new GlobalPayGateway(), "TOKEN-HOTELHUB-01", "USD");
        SwitchablePaymentGateway switchablePaymentGateway = new SwitchablePaymentGateway(payFastGateway);

        PricingPolicy standardPricingPolicy = new StandardPricingPolicy();
        PricingPolicy ramadanPricingPolicy = new RamadanOfferPricingPolicy();
        RefundPolicy standardRefundPolicy = new StandardRefundPolicy();
        RefundPolicy flexibleRefundPolicy = new FlexibleRefundPolicy();

        BookingService bookingService = new BookingService(
                bookingRepository,
                roomRepository,
                guestRepository,
                switchablePaymentGateway,
                eventPublisher,
                standardPricingPolicy,
                standardRefundPolicy,
                adjustableClock);
        CommandHistory commandHistory = new CommandHistory(auditLogService);

        return new HotelEnvironment(
                adjustableClock,
                roomService,
                guestService,
                bookingService,
                housekeepingService,
                reportService,
                auditLogService,
                commandHistory,
                switchablePaymentGateway,
                payFastGateway,
                globalPayGateway,
                standardPricingPolicy,
                ramadanPricingPolicy,
                standardRefundPolicy,
                flexibleRefundPolicy,
                notificationTracker);
    }
}
