# Week 1 LLD Notes: Go / JavaScript → Java Bridge + OOP

You've built backends in Go and Node.js and used Java a little. The ideas carry over. The differences below are where interview bugs come from.

---

## 1. Setup
- **JDK 21 or 25** (both LTS). Check with `java -version`.
- **IntelliJ IDEA Community**: New Project → Java → no build system is fine for now (Maven comes in Phase 2 with Spring Boot).
- Run a single file without a project: `java Main.java` (works since JDK 11).
- Machine coding rounds usually let you use your own IDE. Get fast with IntelliJ shortcuts (Mac): `⌥ Enter` (quick fix), `⌘ ⌥ L` (format), `⌘ N` (generate constructor/getters), `⌃ R` (run).

## 2. Go / JavaScript → Java: the differences that bite

| Go / JavaScript | Java | ⚠️ Trap |
|---|---|---|
| Go `package`, JS module | `package x;` (lowercase, must match the folder) | one **public** class per file, and the file name must match it |
| `==` (Go) / `===` (JS) compares string **values** | `a.equals(b)` | **`==` compares references!** It sometimes looks right because literals are shared |
| Go struct, JS object | class with private fields + `getX()`/`setX()`, or a **`record`** for immutable data | IntelliJ `⌘ N` generates them |
| Go: Capitalized = exported | `public` / `private` / `protected` | no keyword means **package-private**, not public. Write `private` on fields yourself |
| slice / array, map, JS `Set` | `List<T> l = new ArrayList<>()` / `Map<K,V> m = new HashMap<>()` / `Set<T> s = new HashSet<>()` | declare with the **interface** type, create with the implementation |
| Go: a missing map key gives the zero value | `map.get(k)` gives **`null`** | `int n = map.get(k)` throws `NullPointerException`. Use `getOrDefault(k, 0)` or `merge` |
| `[]int`, `map[string]int` | generics need wrapper types: `List<Integer>` | `Integer a = 1000, b = 1000; a == b` is **false**, but with `127` it's **true**: autoboxing calls `Integer.valueOf()`, which returns a *cached* object for -128..127 and (by default) a new object outside that range. Never use `==` on wrappers. Use `.equals` |
| Go interfaces are satisfied automatically | `class Car implements Vehicle` | you must declare it, or it won't compile where a `Vehicle` is expected |
| Go embedding, JS `extends` | `extends` (one parent only) | every non-final instance method can be overridden. Mark overrides with `@Override`; a `final` class or method can't be extended/overridden |
| `const` | `static final` / `final` | like JS `const`, `final` fixes the **reference**: a `final List` can still be added to |
| JS `filter` / `map`, Go `for` loops | Streams: `list.stream().filter(...).map(...).toList()` | `.toList()` is Java 16+ and unmodifiable. Older code uses `collect(Collectors.toList())` |
| functions as values, `x => x * 2` | `Function<T,R>`, `Consumer<T>`, `Supplier<T>`, `Predicate<T>`, or your own `@FunctionalInterface` | the arrow is `->`: `x -> x * 2`. Captured local variables must never be reassigned |
| goroutines, `async`/`await` | `ExecutorService`, `CompletableFuture`, **virtual threads** (Java 21) | concurrency comes in Week 5 |
| Go `sync.Mutex` | `synchronized (obj)` or `ReentrantLock` | Java's locks are reentrant (the same thread can take one twice); Go's isn't |
| Go `nil`, JS `null` / `undefined` | `null`, or `Optional<T>` for return values | don't use Optional for fields or parameters |
| Go `if err != nil`, JS `throw` | exceptions. **Checked** ones must be declared (`throws IOException`) or caught | prefer custom unchecked ones: `extends RuntimeException` |
| Go `defer file.Close()` | `try (var in = ...) { }` (try-with-resources) or `finally` | runs at the end of the **block**, not the function |
| Go `iota`, TS enums / string unions | `enum` = full classes (fields, constructors, methods) | very useful in LLD (e.g. `VehicleType` with a rate) |
| `:=`, `let` | `var` (local variables only) | the type is still fixed at compile time |

```java
// Records: Java's short form for a data class (DTO). Immutable; equals/hashCode/toString are free.
public record Book(String isbn, String title, String author) {}

// Enum with behavior
public enum MemberType {
    STUDENT(3), FACULTY(10);
    private final int maxBooks;
    MemberType(int maxBooks) { this.maxBooks = maxBooks; }
    public int maxBooks() { return maxBooks; }
}
```

## 3. The 4 OOP pillars (and how interviewers actually test them)

| Pillar | What it means | How it's tested in LLD |
|---|---|---|
| **Encapsulation** | Hide state; expose behavior. Fields are `private`; change state only through methods that enforce the rules | "Why is `balance` public?" → it should be `withdraw(amount)`, which validates |
| **Abstraction** | Callers depend on *what*, not *how* | Interfaces like `PaymentProcessor`, `NotificationSender` |
| **Inheritance** | "is-a" reuse | Use it sparingly. Interviewers like to see that you know when **not** to use it |
| **Polymorphism** | One interface, many implementations, picked at runtime | Replacing `if (type == CAR) ... else if (type == BIKE)` with `vehicle.getFee()` |

```java
// Polymorphism instead of if-else chains: the #1 thing machine-coding graders look for
interface FeeStrategy { double fee(long hours); }
class CarFee  implements FeeStrategy { public double fee(long h) { return 20 * h; } }
class BikeFee implements FeeStrategy { public double fee(long h) { return 10 * h; } }
// Adding a Truck = a new class. Existing code doesn't change (Open/Closed, coming in Week 2).
```

## 4. Interface vs abstract class, and composition over inheritance

| | Interface | Abstract class |
|---|---|---|
| State (fields) | no (constants only) | yes |
| Multiple | a class can implement many | only one parent |
| Use for | a **capability/contract** ("can be paid", "can notify") | **shared base code** among closely related types |

Default rule: **start with an interface**. Use an abstract class only when you have real shared state or code.

**Composition over inheritance.** `class Car extends Engine` is wrong: a car *has* an engine.
```java
class Car {
    private final Engine engine;              // has-a
    Car(Engine engine) { this.engine = engine; } // injected, so it's easy to swap or test
    void start() { engine.start(); }
}
```
Inheritance locks the relationship at compile time and exposes parent internals. Composition can be swapped at runtime (this becomes the Strategy pattern in Week 3).

## 5. How machine coding is graded (keep this in mind from day 1)
1. **It runs** and handles the demo flows (this alone filters ~50% of candidates).
2. **Separation:** models / services / repositories (in-memory) / a driver `Main`.
3. **Extensibility:** "now add X". You should only need to *add* classes, not edit 10 if-else chains.
4. **Validation & exceptions:** custom exceptions, no silent failures.
5. **Naming and readability.**
6. **Patterns used where they fit**, and *not* forced in.
