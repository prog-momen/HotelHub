# Part C4 — Design Pattern Justifications

## 1. Factory Method — Room Creation

- **Problem solved:** `rooms.txt` specifies room entries as `TYPE;NUMBER[;STATUS]`. The loader must instantiate `SingleRoom`, `DoubleRoom`, and `SuiteRoom` without hardcoding type branches so new room types can be added without modifying the file loader.
- **Pattern roles:**
  - Creator: `RoomFactory`
  - Concrete Creators: `SingleRoomFactory`, `DoubleRoomFactory`, `SuiteRoomFactory`
  - Product: `Room`
  - Concrete Products: `SingleRoom`, `DoubleRoom`, `SuiteRoom`
  - Registry/Client: `RoomFactoryRegistry`, `RoomConfigurationLoader`
- **Without the pattern:** `RoomConfigurationLoader` would contain a `switch (type)` creating concrete subclasses directly, violating OCP every time a new room tier is introduced.
- **Trade-offs:** Slightly more small classes (one factory per room type), offset by clean registration and zero changes to `RoomConfigurationLoader` for new room types.

## 2. Builder — Booking Creation

- **Problem solved:** A `Booking` requires a guest, room, date range, pricing policy, and four optional add-ons/requests (`extraBed`, `airportPickup`, `lateCheckout`, `specialRequests`), plus cross-field validation (`checkOutDate` after `checkInDate`, room not under `MAINTENANCE`).
- **Pattern roles:**
  - Builder: `BookingBuilder`
  - Product: `Booking`
- **Without the pattern:** Telescoping constructors with many boolean/string parameters (`new Booking(id, guest, room, in, out, true, false, true, "...")`), error-prone parameter ordering, and scattered validation.
- **Trade-offs:** Adds a `BookingBuilder` class, in exchange for readable fluent construction and guaranteed invariant checks inside `build()`.

## 3. Strategy — Pricing and Refund Policies

- **Problem solved:** The manager switches between `StandardPricingPolicy` and `RamadanOfferPricingPolicy` at runtime without changing existing bookings' prices. Refund calculation also varies by policy (`StandardRefundPolicy`, `FlexibleRefundPolicy`).
- **Pattern roles:**
  - Strategy: `PricingPolicy`, `RefundPolicy`
  - Concrete Strategies: `StandardPricingPolicy`, `RamadanOfferPricingPolicy`, `StandardRefundPolicy`, `FlexibleRefundPolicy`
  - Context: `BookingService` / `BookingBuilder` / `Booking`
- **Without the pattern:** `if (ramadanActive)` conditionals inside `BookingService`, coupling booking orchestration to promotional rules.
- **Trade-offs:** Requires passing/storing the active strategy reference; new promotional campaigns become simple additive classes.

## 4. Decorator — Optional Booking Extras

- **Problem solved:** Extra bed (`+15/night`), airport pickup (`+20`), and late checkout (`+25`) can be combined in any combination and any order on top of room base charges.
- **Pattern roles:**
  - Component: `PriceCalculator`
  - Concrete Component: `RoomBasePriceCalculator`
  - Decorator: `PriceCalculatorDecorator`
  - Concrete Decorators: `ExtraBedDecorator`, `AirportPickupDecorator`, `LateCheckoutDecorator`
- **Without the pattern:** Subclass explosion (`SingleWithBedAndPickup`, `SuiteWithLateCheckout`, etc.) or rigid `if` chains inside pricing calculation.
- **Trade-offs:** Increases small wrapper objects at calculation time, while keeping each add-on isolated and composable in any order.

## 5. Adapter — Third-Party Payment Providers

- **Problem solved:** `PayFastClient` uses `long` cents and returns integer error codes (`402`, `451`), whereas `GlobalPayGateway` uses `BigDecimal`, returns string transaction IDs, and throws checked `GlobalPayException`. Neither SDK may be modified, and SDK details must not leak into the domain.
- **Pattern roles:**
  - Target: `PaymentGateway`
  - Adapters: `PayFastGatewayAdapter`, `GlobalPayGatewayAdapter`
  - Adaptees: `PayFastClient`, `GlobalPayGateway`
- **Without the pattern:** `BookingService` and `ConfirmedBookingState` would branch on provider names with `switch`/`if` and catch SDK-specific exceptions everywhere.
- **Trade-offs:** Extra adapter layer and translation of SDK failures into `PaymentDeclinedException`, keeping the domain 100% decoupled from vendor SDKs.

## 6. State — Booking Lifecycle

- **Problem solved:** A booking transitions across `PENDING`, `CONFIRMED`, `CHECKED_IN`, `CHECKED_OUT`, `CANCELLED`, and `NO_SHOW`, each with strict guards (e.g., check-in only when `CONFIRMED` and on the check-in date; no transitions out of terminal states).
- **Pattern roles:**
  - Context: `Booking`
  - State: `BookingState` (`AbstractBookingState`)
  - Concrete States: `PendingBookingState`, `ConfirmedBookingState`, `CheckedInBookingState`, `CheckedOutBookingState`, `CancelledBookingState`, `NoShowBookingState`
- **Without the pattern:** Every action (`pay`, `checkIn`, `checkOut`, `cancel`, `markNoShow`) would contain nested `switch (status)` blocks scattered across `Booking` and services.
- **Trade-offs:** Six small state classes instead of one enum check, making each state's allowed transitions self-contained and eliminating status `switch` chains.

## 7. Observer — Notifications, Housekeeping, and Audit Log

- **Problem solved:** Booking state transitions must notify the guest by email (and SMS only if a phone number exists), inform housekeeping on check-outs to create a cleaning task, and record every lifecycle event in the audit log without coupling `Booking` to concrete listeners.
- **Pattern roles:**
  - Subject / Publisher: `BookingEventPublisher`, `InMemoryBookingEventPublisher`
  - Observers: `BookingLifecycleListener`, `RoomCheckOutListener`
  - Concrete Observers: `EmailNotificationListener`, `SmsNotificationListener`, `HousekeepingCheckOutListener`, `AuditLogBookingListener`
- **Without the pattern:** `Booking` or `BookingService` would hold direct references to email, SMS, housekeeping, and audit log classes, violating SRP and DIP.
- **Trade-offs:** Indirect control flow through event dispatch; wiring listeners in `Main` keeps domain classes decoupled and extensible.

## 8. Command — Receptionist Actions with Multi-Level Undo / Redo

- **Problem solved:** Receptionists need multi-level undo and redo for `CreateBookingCommand`, `CheckInCommand`, `CheckOutCommand`, and `CancelBookingCommand`, respecting business rules (refusing undo of a refunded cancellation) and logging every execution, undo, and redo to the audit log.
- **Pattern roles:**
  - Command: `ReceptionistCommand`
  - Concrete Commands: `CreateBookingCommand`, `CheckInCommand`, `CheckOutCommand`, `CancelBookingCommand`
  - Invoker: `CommandHistory`
  - Receivers: `BookingService`, `HousekeepingService`
- **Without the pattern:** The UI would call service methods directly with no history stack or structured rollback state for multi-step undo/redo.
- **Trade-offs:** Each undoable action needs a dedicated command class storing minimal rollback context (such as `stateBeforeCancellation`), while `CommandHistory` handles multi-level stacks and audit logging uniformly.
