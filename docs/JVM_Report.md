# JVM Report — MediTrack

## 1. Class Loader Subsystem

The **Class Loader** is responsible for loading `.class` bytecode files into the JVM at runtime. It operates in three phases:

1. **Loading** — Finds and imports binary data for a class.
2. **Linking** — Verifies bytecode, prepares static variables, and resolves symbolic references.
3. **Initialization** — Executes static initializers and static blocks.

**Three built-in class loaders (delegation model):**

| Loader | Loads |
|---|---|
| Bootstrap ClassLoader | `java.lang`, `java.util` (rt.jar / JDK modules) |
| Extension/Platform CL | `javax.*`, JDK extension modules |
| Application ClassLoader | Project `.class` files (our MediTrack code) |

**Parent Delegation**: A child loader always delegates to its parent first. This prevents malicious classes from shadowing `java.lang.String`.

In MediTrack, when `Main.class` is loaded, it triggers loading of `Constants.class`, which in turn triggers its `static {}` block.

---

## 2. Runtime Data Areas

| Area | Per | Contents |
|---|---|---|
| **Method Area** | JVM | Class metadata, static fields, method bytecode |
| **Heap** | JVM (shared) | All object instances & arrays (`new Patient(...)`) |
| **Stack** | Thread | Frames for each method call (local variables, operand stack, return address) |
| **PC Register** | Thread | Address of the current JVM instruction being executed |
| **Native Method Stack** | Thread | Stack for native (C/C++) method calls |

### Heap in MediTrack
Every `Doctor`, `Patient`, `Appointment`, and `Bill` object lives on the heap. The `DataStore<T>` HashMap also resides in heap memory, with references stored in the `DoctorService` instance field.

### Stack in MediTrack
When `DoctorService.addDoctor()` calls `Validator.requireNonBlank()`, a new frame is pushed onto the thread's stack. When `requireNonBlank` returns, the frame is popped.

---

## 3. Execution Engine

The Execution Engine reads bytecode from the Method Area and executes it. It contains:

- **Interpreter** — Executes bytecode line-by-line. Simple but slow for repeated code.
- **JIT Compiler** — Detects "hot" methods (executed frequently) and compiles them to native machine code at runtime.
- **Garbage Collector** — Automatically reclaims heap memory from unreachable objects.

---

## 4. JIT Compiler vs Interpreter

| | Interpreter | JIT Compiler |
|---|---|---|
| **Strategy** | Line-by-line execution | Compiles hot bytecode to native |
| **Startup** | Fast | Slow (compilation overhead) |
| **Long-running** | Slow | Fast (native code executes directly) |
| **Example** | Cold-start of MediTrack menu | `DataStore.findWhere()` called 1000x |

JIT uses **profiling** to identify hot spots. In MediTrack, the main menu loop and `stream().filter()` operations are candidates for JIT compilation.

---

## 5. "Write Once, Run Anywhere"

Java achieves platform independence via the **bytecode layer**:

```
MediTrack.java  ──javac──►  MediTrack.class (bytecode)
                                    │
                    ┌───────────────┼───────────────┐
                    ▼               ▼               ▼
              JVM (Windows)   JVM (Linux)    JVM (macOS)
```

- The `.java` source is compiled **once** to `.class` bytecode — a platform-neutral instruction set.
- Each OS has its own JVM implementation that translates bytecode to native machine code.
- MediTrack's compiled `out/` folder can be copied to any machine with a JRE and run identically.

---

## 6. Garbage Collection

The GC automatically manages heap memory. Common algorithms in HotSpot JVM:

- **G1 GC** (default Java 9+): Divides heap into regions; collects garbage incrementally.
- **ZGC / Shenandoah**: Low-latency collectors for large heaps.

In MediTrack, `Patient` objects removed from `DataStore` become unreachable and are eligible for GC.
