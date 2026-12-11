# HotelHub

Clean, object-oriented Java 17+ hotel booking and management system built following SOLID principles and GoF design patterns.

## Project Structure

- `src/com/thirdparty/` — Unmodified third-party payment SDK (`PayFastClient`, `GlobalPayGateway`)
- `src/com/hotelhub/exception/` — Domain-specific custom exceptions
- `src/com/hotelhub/model/value/` — Immutable value objects (`Money`, `DateRange`, `Email`)
- `src/com/hotelhub/model/room/` — Room hierarchy, Factory Method creators, registry, and `rooms.txt` loader
- `src/com/hotelhub/model/guest/` — Guest domain model and `MembershipLevel`
- `src/com/hotelhub/model/booking/` — `Booking`, `BookingBuilder`, `BookingExtras`, and `BookingState` lifecycle classes
- `src/com/hotelhub/model/housekeeping/` — Housekeeping task entity and status
- `src/com/hotelhub/pricing/` — Decorator (`PriceCalculator`) and Strategy (`PricingPolicy`, `RefundPolicy`) implementations
- `src/com/hotelhub/payment/` — Adapter (`PayFastGatewayAdapter`, `GlobalPayGatewayAdapter`) and runtime gateway switcher
- `src/com/hotelhub/notification/` — Observer events, listeners (Email, SMS, Housekeeping, Audit Log), and publisher
- `src/com/hotelhub/repository/` — Repository interfaces and in-memory implementations
- `src/com/hotelhub/command/` — Command pattern (`ReceptionistCommand`, `CommandHistory`, concrete commands)
- `src/com/hotelhub/service/` — Application services, `AdjustableClock`, and monthly report generator
- `src/com/hotelhub/ui/` — Role-based console menus and Appendix A acceptance scenario runner
- `src/com/hotelhub/Main.java` — Composition root
- `legacy-hotel/` — Original legacy code preserved for Part A diagnosis
- `docs/` — Part A diagnosis, Part B UML class diagram (PlantUML), and Part C4 pattern justifications

## Build and Run (JDK 17+)

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = Get-ChildItem -Recurse src -Filter "*.java" | ForEach-Object { $_.FullName }
javac -d out $sources
java -cp out com.hotelhub.Main
```

To run the Appendix A acceptance scenarios directly from the command line:

```powershell
java -cp out com.hotelhub.Main --run-scenarios
```
