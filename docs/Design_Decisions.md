# Design Decisions — MediTrack

## 1. Abstract Class vs Interface for Base Entity

**Decision**: Used `MedicalEntity` as an abstract class (not an interface) as the root of all entities.

**Rationale**: `MedicalEntity` holds state (`id`) and provides a default `toString()` via `getDisplayInfo()`. Interfaces cannot hold instance state in Java. The abstract class provides a contract (`validate()`, `getDisplayInfo()`) while sharing the ID field across all entities.

---

## 2. Enum for Specialization and AppointmentStatus

**Decision**: Replaced raw `String` fields with `Specialization` and `AppointmentStatus` enums.

**Rationale**: Enums provide compile-time type safety, prevent typos like `"Cardilogist"`, and allow switch expressions. They also have a clean `fromString()` factory for CSV deserialization.

---

## 3. Generic DataStore\<T\>

**Decision**: Created a single `DataStore<T>` backed by `HashMap<String, T>` instead of separate lists per entity type.

**Rationale**: Eliminates code duplication. Each service instantiates its own `DataStore` with a method reference for ID extraction (`Doctor::getId`). This demonstrates generics, functional interfaces, and the separation of concerns.

---

## 4. Strategy Pattern for Billing

**Decision**: `BillingStrategy` is a `@FunctionalInterface` — standard, emergency, and insurance billing are lambda expressions.

**Rationale**: Adding a new billing type only requires a new lambda — no new class needed. This follows the Open/Closed Principle (open for extension, closed for modification).

---

## 5. Observer Pattern for Notifications

**Decision**: Services fire events via `AppointmentObserver` when entities are created, cancelled, or billed.

**Rationale**: Decouples notification logic from business logic. In `Main.java`, a lambda observer prints `*** EVENT ***` messages. A future SMS or email notifier can be added by registering a new observer — no changes to service code.

---

## 6. Singleton — Eager vs Lazy

**Decision**: `IdGenerator` uses eager initialization. `LazyIdGenerator` (inner class) demonstrates lazy initialization.

**Rationale**: Eager is simpler and thread-safe by default (class loading is thread-safe in Java). Lazy is shown for completeness, using the static-inner-class holder pattern (preferred over double-checked locking).

---

## 7. Deep Copy via Cloneable

**Decision**: `Patient` and `Appointment` implement `Cloneable` and override `clone()`.

**Rationale**: `Patient` has a mutable `List<String> allergies`. A shallow clone would share the same list reference, causing bugs when one copy's allergies are modified. The deep clone creates `new ArrayList<>(this.allergies)` to isolate the copies.

---

## 8. Immutable BillSummary

**Decision**: `BillSummary` is `final`, has `private final` fields, no setters, and is constructed via a static factory `BillSummary.from(Bill)`.

**Rationale**: Bills, once summarized, should never be modified. Immutability guarantees thread safety without synchronization — important if multiple threads read the same summary.

---

## 9. CSVUtil with try-with-resources

**Decision**: All CSV I/O uses `try (PrintWriter pw = ...)` / `try (BufferedReader br = ...)`.

**Rationale**: Guarantees streams are closed even if an exception is thrown, preventing resource leaks. This is the idiomatic Java I/O pattern post-Java 7.

---

## 10. No External Libraries

**Decision**: Zero third-party dependencies — only Java SE.

**Rationale**: The project is a learning exercise targeting core Java. Adding libraries (e.g., Jackson, Spring) would hide the plumbing that students need to understand.
