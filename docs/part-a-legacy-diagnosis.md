# Part A — Legacy System Diagnosis

## 1. Design Problems Table

| # | File / Method | Problem | Principle or Smell Violated | Consequence |
|---|---|---|---|---|
| 1 | `HotelManager` (entire class) | Single class handles room inventory, booking rules, pricing math, string-CSV persistence, HTML email formatting, receipt printing, room cleaning, file reporting, and promotional emails. | **Single Responsibility Principle (SRP)** / God Class | Any change to pricing, email layout, or storage requires editing the same fragile class, risking regressions across unrelated features. |
| 2 | `HotelManager.bookRoom` (`switch (roomType)`) | Room charges and add-on fees are hardcoded in a `switch` chain on string room types (`"SINGLE"`, `"DOUBLE"`, `"SUITE"`). | **Open/Closed Principle (OCP)** | Adding a new room type (e.g., Deluxe or Penthouse) forces modifying `bookRoom` and recompiling core booking logic. |
| 3 | `MaintenanceRoom` (`extends Room`) | Overrides `getPrice()` to throw `IllegalStateException` and `setPrice()` to throw `UnsupportedOperationException`, breaking `Room` callers. | **Liskov Substitution Principle (LSP)** | Any method expecting a `Room` and calling `getPrice()` crashes at runtime unless callers guard with `instanceof MaintenanceRoom`. |
| 4 | `HotelService` & `HousekeepingStaff` | `HotelService` bundles booking, cancellation, cleaning, reporting, and promotional emails into one fat interface; `HousekeepingStaff` throws `UnsupportedOperationException` or uses empty bodies on 4 of 5 methods. | **Interface Segregation Principle (ISP)** | Clients and staff classes are forced to depend on and stub methods unrelated to their role, hiding runtime failures behind dummy overrides. |
| 5 | `HotelManager` fields (`new MySqlDatabase()`, `new EmailSender()`) | `HotelManager` directly instantiates concrete `MySqlDatabase` and `EmailSender` classes instead of depending on abstractions injected from outside. | **Dependency Inversion Principle (DIP)** | Impossible to swap persistence or notification providers, or unit-test `HotelManager` in isolation without hitting console/DB stubs. |
| 6 | `HotelManager.bookings` (`Map<Integer, String>`) | Bookings are serialized into comma-delimited strings (`"guestName,guestEmail,roomNumber,nights,total"`) and parsed with `row.split(",")` and magic array indices. | **Primitive Obsession** | If a guest name contains a comma, parsing silently corrupts fields or throws `NumberFormatException` / `ArrayIndexOutOfBoundsException`. |
| 7 | `Room.price`, `HotelManager.bookRoom`, `cancelBooking` | Monetary values and discounts use `double` without scale or rounding control (`* 1.16`, `* 0.85`). | **Money as `double`** / Precision loss | Binary floating-point arithmetic introduces rounding drift (e.g. `1702.5552` variants) unsuitable for financial transactions and invoices. |
| 8 | `HotelManager.bookRoom` (`LocalDate.now()`) & magic numbers | Calls `LocalDate.now()` directly for summer check and hardcodes `50`, `80`, `150`, `1.20`, `0.90`, `1.16` inline. | **Hidden Dependency & Magic Numbers** | Date-dependent pricing cannot be tested deterministically on arbitrary dates, and business rates are scattered with no single source of truth. |
| 9 | `HotelManager.bookRoom` & `generateMonthlyReport` | Validation errors return `-1` and print to `System.out`; file I/O errors are swallowed with a print message; invalid emails are never validated. | **Poor Error Handling** | Callers can pass `-1` to `cancelBooking(-1)` or ignore failures silently; invalid inputs such as malformed emails are accepted without rejection. |
| 10 | `HotelManager.isBooked` & `Room.clean` | `isBooked` checks only if `roomNumber` appears anywhere in `bookings` (ignoring dates and public mutable `Room.clean`), and `HotelManager` uses `if (r instanceof MaintenanceRoom)` to skip maintenance rooms. | **Missing Domain Model / Public Mutable State / `instanceof` check** | Rooms cannot be booked for non-overlapping future dates, anyone can mutate `room.clean` directly, and state checks leak outside `Room`. |

---

## 2. Three Problems Fixed in the New Design

### Fix 1 — Eliminating the `switch` on room type (OCP + Factory Method + Polymorphism)

**Legacy code (`HotelManager.java`):**
```java
double total = room.getPrice() * nights;
switch (roomType) {
    case "DOUBLE":
        total = total + 10 * nights;
        break;
    case "SUITE":
        total = total + 30 * nights + 25;
        break;
}
```

**New design (`SuiteRoom.java` & `RoomFactoryRegistry.java`):**
Each `Room` subclass encapsulates its own charge calculation, and `RoomConfigurationLoader` resolves `RoomFactory` instances from `RoomFactoryRegistry`:
```java
public BigDecimal calculateStayCharge(int numberOfNights) {
    BigDecimal combinedNightlyRate = NIGHTLY_BASE_RATE.add(NIGHTLY_BUTLER_FEE);
    return combinedNightlyRate
            .multiply(BigDecimal.valueOf(numberOfNights))
            .add(ONE_TIME_WELCOME_BASKET_FEE);
}
```
Adding a new room type only requires adding a `Room` subclass and a matching `RoomFactory` registered in `Main`, without modifying existing pricing or loading code.

### Fix 2 — Replacing `MaintenanceRoom` inheritance with `RoomStatus` (LSP)

**Legacy code (`MaintenanceRoom.java`):**
```java
@Override
public double getPrice() {
    throw new IllegalStateException("Room " + number + " is under maintenance");
}
```

**New design (`Room.java` & `RoomStatus.java`):**
Maintenance is modeled as `RoomStatus.MAINTENANCE` rather than a broken subclass. Every `Room` honors the full `Room` contract, and availability is queried via `canAcceptFutureBooking()` and `canCheckIn()`:
```java
public boolean canAcceptFutureBooking() {
    return currentStatus.isBookableForFutureDates();
}
```

### Fix 3 — Segregating `HotelService` and inverting dependencies (ISP + DIP)

**Legacy code (`HousekeepingStaff.java`):**
```java
@Override
public int bookRoom(String guestName, String guestEmail, String roomType, int nights) {
    throw new UnsupportedOperationException("Housekeeping cannot book rooms");
}
```

**New design (`HousekeepingService.java`, `BookingService.java`, `PaymentGateway.java`):**
Capabilities are split into focused services (`RoomService`, `GuestService`, `BookingService`, `HousekeepingService`, `ReportService`, `AuditLogService`), and infrastructure dependencies (`BookingRepository`, `PaymentGateway`, `BookingEventPublisher`, `Clock`) are injected through constructors from `Main`.
