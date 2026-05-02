# MediTrack — Clinic & Appointment Management System

> A modular, object-oriented Java project demonstrating core OOP principles, design patterns, Java 8+ features, and clean architecture.

---

## Quick Start

### Prerequisites
- JDK 17+ installed
- No external build tools required (plain javac)

### Compile & Run

```bash
# From project root
javac -d out -sourcepath src/main/java \
  $(find src/main/java -name "*.java")

# Run main app
java -cp out com.airtribe.meditrack.Main

# Run with CSV data loading
java -cp out com.airtribe.meditrack.Main --loadData

# Run manual tests
java -cp out com.airtribe.meditrack.test.TestRunner
```

> **VS Code users**: Install the "Extension Pack for Java" and open the project root. VS Code will auto-detect the source and let you run `Main.java` directly.

---

## Features

| Category | Feature |
|---|---|
| **OOP** | Inheritance (Person → Doctor/Patient), Polymorphism, Encapsulation, Abstraction |
| **Advanced OOP** | Deep/Shallow copy (Cloneable), Immutable class (BillSummary), Enums, Static blocks |
| **Collections** | ArrayList, HashMap, Generic DataStore\<T\> |
| **Exceptions** | Custom checked exceptions with chaining |
| **File I/O** | CSV read/write with try-with-resources |
| **Design Patterns** | Singleton, Factory, Strategy, Observer |
| **Java 8+** | Streams, Lambdas, Optional, Comparators |
| **AI Feature** | Rule-based doctor recommendation by symptoms |

---

## Menu Overview

```
1. Doctor Management     — Add, list, search, update, delete doctors
2. Patient Management    — Register, view, search patients
3. Appointment Management— Book, cancel, complete appointments
4. Billing               — Generate bills (Standard/Emergency/Insurance)
5. Search                — Overloaded search by name/age/specialization
6. Analytics             — Stream-powered statistics
7. AI Recommendation     — Symptom → doctor matching
8. Save Data             — Persist to CSV
9. Demo Advanced OOP     — Interactive demo of all advanced features
```

---

## Project Structure

```
src/main/java/com/airtribe/meditrack/
├── Main.java
├── constants/     Constants.java
├── entity/        Person, Doctor, Patient, Appointment, Bill, BillSummary, Enums
├── service/       DoctorService, PatientService, AppointmentService, Observer
├── util/          Validator, DateUtil, CSVUtil, IdGenerator, DataStore<T>, AIHelper
├── exception/     AppointmentNotFoundException, InvalidDataException
├── interfaces/    Searchable, Payable
└── test/          TestRunner.java (manual tests)
docs/
├── JVM_Report.md
├── Setup_Instructions.md
└── Design_Decisions.md
```

---

## Sample Run Output

```
╔══════════════════════════════════════════════════╗
║   MediTrack — Clinic & Appointment Management    ║
║              Version 1.0.0                       ║
╚══════════════════════════════════════════════════╝

[Constants] Loaded: TAX_RATE=0.18, SENIOR_CUTOFF=60
[IdGenerator] Eager singleton initialised.

  *** [EVENT] New doctor added: Dr. Priya Sharma (Cardiologist) ***
  *** [NOTIFICATION] Appointment CONFIRMED: Sanket Kumbhare with Dr. Priya Sharma ***
  *** [BILLING] Bill generated: BILL-4000 | Total: ₹1770.00 ***
```

---

## Design Decisions

See `docs/Design_Decisions.md` for full rationale.

---

## Author
MediTrack | Built for Airtribe Java Mentorship Program
