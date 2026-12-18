# Week 4 LLD Notes: Design Patterns II + UML Class Diagrams

Same format as Week 3: **the smell → the pattern → Java code → when NOT to use it → the interview line.** If you haven't read Week 3's notes (Strategy, Factory, Observer, Singleton, Builder) yet, read at least §1 Strategy first. It's in the backlog, and three of this week's patterns are easiest to understand as "like Strategy, but…".

The examples use different domains on purpose. Your exercise (the café) is yours to design.

---

## 1. State

**Smell:** an object behaves differently depending on its status, and every method has the same `switch (status)` in it.

```java
// ✗ Every method checks the status. Adding ARCHIVED means editing all of them.
class Document {
    String status = "DRAFT";
    void submit() {
        if (status.equals("DRAFT")) status = "IN_REVIEW";
        else throw new IllegalStateException("can't submit from " + status);
    }
    void approve() {
        if (status.equals("IN_REVIEW")) status = "PUBLISHED";
        else throw new IllegalStateException("can't approve from " + status);
    }
    void reject() {
        if (status.equals("IN_REVIEW")) status = "DRAFT";
        else throw new IllegalStateException("can't reject from " + status);
    }
}
```

**Pattern:** one class per state. Each state decides what every action does **while the object is in that state**, including which state comes next.

```java
interface DocumentState {
    default DocumentState submit()  { throw new IllegalStateException(name() + ": can't submit"); }
    default DocumentState approve() { throw new IllegalStateException(name() + ": can't approve"); }
    default DocumentState reject()  { throw new IllegalStateException(name() + ": can't reject"); }
    String name();
}
class Draft implements DocumentState {
    public DocumentState submit() { return new InReview(); }
    public String name() { return "DRAFT"; }
}
class InReview implements DocumentState {
    public DocumentState approve() { return new Published(); }
    public DocumentState reject()  { return new Draft(); }
    public String name() { return "IN_REVIEW"; }
}
class Published implements DocumentState {
    public String name() { return "PUBLISHED"; }     // every action is illegal: the defaults throw
}

class Document {
    private DocumentState state = new Draft();
    void submit()  { state = state.submit(); }
    void approve() { state = state.approve(); }
    void reject()  { state = state.reject(); }
    String status() { return state.name(); }
}
```

Each state class answers only "what's allowed **from here**?" Draw the state diagram first, it's the spec:

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> IN_REVIEW: submit
    IN_REVIEW --> PUBLISHED: approve
    IN_REVIEW --> DRAFT: reject
    PUBLISHED --> [*]
```

**State vs Strategy** (a common interview question): the code looks the same (an interface, several classes). The difference is **who picks the class**. With Strategy, the *caller* chooses and it usually stays fixed. With State, the object **switches itself** as things happen, and the states know about each other.

**When not to:** 2–3 states with 1–2 actions. An `enum` with a `switch` and an `IllegalStateException` is clearer. A middle ground that interviewers like: an enum with a `Set<Status> allowedNext` per value.

> "The order's behaviour depends on its status, and the allowed transitions are the core rules, so I'd model it as a State: one class per status that decides what each action does and which state comes next. Illegal transitions throw in one place."

---

## 2. Decorator

**Smell:** you need optional extras that can be **combined**, and a subclass per combination explodes: `EncryptedFile`, `CompressedFile`, `EncryptedCompressedFile`, `CompressedEncryptedBufferedFile`…

**Pattern:** a wrapper that **implements the same interface** as the thing it wraps, holds a reference to it, adds its bit, and passes the call on.

```java
interface DataSource {
    void write(String data);
    String read();
}
class FileDataSource implements DataSource {                 // the real thing
    private String stored = "";
    public void write(String data) { stored = data; }
    public String read() { return stored; }
}

abstract class DataSourceDecorator implements DataSource {   // the base wrapper
    protected final DataSource inner;
    DataSourceDecorator(DataSource inner) { this.inner = inner; }
}
class EncryptionDecorator extends DataSourceDecorator {
    EncryptionDecorator(DataSource inner) { super(inner); }
    public void write(String data) { inner.write(encrypt(data)); }   // add, then pass on
    public String read() { return decrypt(inner.read()); }
    private String encrypt(String s) { return new StringBuilder(s).reverse().toString(); } // toy
    private String decrypt(String s) { return new StringBuilder(s).reverse().toString(); }
}
class CompressionDecorator extends DataSourceDecorator {
    CompressionDecorator(DataSource inner) { super(inner); }
    public void write(String data) { inner.write("zip(" + data + ")"); }
    public String read() { String s = inner.read(); return s.substring(4, s.length() - 1); }
}

// Pick any combination at runtime, no new classes:
DataSource ds = new CompressionDecorator(new EncryptionDecorator(new FileDataSource()));
ds.write("salary=50000");   // compressed, then encrypted, then stored
```

You've already used this: `new BufferedReader(new InputStreamReader(System.in))` in Java is a Decorator.

**Things to know:**
- The **order of wrapping matters** (compress-then-encrypt ≠ encrypt-then-compress). Say so.
- A decorator **is a** `DataSource` (implements it) **and has a** `DataSource` (wraps it). That's the trick: callers can't tell a decorated object from a plain one.

**When not to:** the extras never combine, or there are only 1–2 of them. A boolean field or a Strategy is simpler.

> "Add-ons stack in any combination, so a Decorator: each add-on wraps the item, implements the same interface and adds its own cost. New add-on = one new class; no subclass per combination."

---

## 3. Adapter

**Smell:** you want to use a class (often a third-party SDK) whose interface doesn't match the one your code expects, and you can't change it.

```java
// Your code depends on this (SOLID D: depend on your own interface)
interface DistanceService {
    double distanceKm(double lat1, double lon1, double lat2, double lon2);
}

// A vendor SDK you can't edit: different name, different units, a different input type
class MapVendorSdk {
    long routeLengthInMeters(String fromLatLon, String toLatLon) { /* calls their API */ return 12400; }
}

// The Adapter: implements YOUR interface, translates calls to THEIRS
class MapVendorAdapter implements DistanceService {
    private final MapVendorSdk sdk;
    MapVendorAdapter(MapVendorSdk sdk) { this.sdk = sdk; }
    public double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        long meters = sdk.routeLengthInMeters(lat1 + "," + lon1, lat2 + "," + lon2);
        return meters / 1000.0;
    }
}
```

Switching vendors = a new adapter class. The rest of your code never imports the SDK.

**Adapter vs Decorator:** both wrap something. A Decorator keeps the **same** interface and adds behaviour. An Adapter **changes** the interface so two things that don't fit can work together, and adds nothing.

**When not to:** you own both sides. Just change one of them.

> "The payment SDK has its own interface, so I wrap it in an adapter that implements my PaymentGateway interface. My service depends only on my interface, and swapping providers means writing a new adapter."

---

## 4. Command

**Smell:** you need to **undo**, queue, log or retry actions, but right now an action is just a method call that's gone once it runs.

**Pattern:** turn each action into an **object** with `execute()` (and `undo()`). Now actions can be stored in a list, put on a stack, sent to a queue, or replayed.

```java
interface Command {
    void execute();
    void undo();
}

class TextEditor {
    private final StringBuilder text = new StringBuilder();
    void insert(int pos, String s) { text.insert(pos, s); }
    void delete(int pos, int len)  { text.delete(pos, pos + len); }
    String text() { return text.toString(); }
}

class InsertCommand implements Command {
    private final TextEditor editor; private final int pos; private final String s;
    InsertCommand(TextEditor editor, int pos, String s) { this.editor = editor; this.pos = pos; this.s = s; }
    public void execute() { editor.insert(pos, s); }
    public void undo()    { editor.delete(pos, s.length()); }   // each command knows how to reverse itself
}

class CommandHistory {                                          // the "invoker"
    private final Deque<Command> done = new ArrayDeque<>();
    void run(Command c) { c.execute(); done.push(c); }
    void undo() { if (!done.isEmpty()) done.pop().undo(); }     // last in, first out: a stack (Week 2!)
}
```

**Redo** is a second stack: `undo()` pushes the command onto `redoStack`; `redo()` pops it, executes it and pushes it back onto `done`. Any **new** command clears the redo stack.

**Where Command shows up in systems:** job queues (a serialized "send this email" task), database migration scripts (up/down), retries (a failed command can just be run again).

**When not to:** no undo, queueing or logging is needed. Direct method calls are simpler.

> "Undo is a requirement, so each user action is a Command object with execute() and undo(), pushed onto a history stack. Undo pops the last command and reverses it."

---

## 5. Chain of Responsibility

**Smell:** a request must pass through a series of checks or handlers, the list changes over time, and one big method does all of them in a row.

```java
// ✗ One method, every new check = edit it, and the order is buried in the code
void handle(Request r) {
    if (r.token() == null) throw new UnauthorizedException();
    if (rateLimiter.tooMany(r.userId())) throw new TooManyRequestsException();
    if (r.body().length() > 10_000) throw new BadRequestException("too large");
    controller.process(r);
}
```

**Pattern:** each check is a **handler** with a link to the next one. A handler can stop the request (throw or return) or pass it on.

```java
abstract class Handler {
    private Handler next;
    Handler setNext(Handler next) { this.next = next; return next; }  // returns next → chainable
    void handle(Request r) {
        if (next != null) next.handle(r);                              // default: pass it on
    }
}
class AuthHandler extends Handler {
    void handle(Request r) {
        if (r.token() == null) throw new UnauthorizedException();
        super.handle(r);                                               // OK → next handler
    }
}
class RateLimitHandler extends Handler { /* same shape */ }
class SizeLimitHandler extends Handler { /* same shape */ }

// Build the chain once; the order is visible in one place:
Handler chain = new AuthHandler();
chain.setNext(new RateLimitHandler()).setNext(new SizeLimitHandler());
chain.handle(request);
```

You've used this already: **ASP.NET Core middleware** (`app.UseAuthentication(); app.UseRateLimiter(); …`) and **Java Servlet filters / Spring Security's filter chain** are Chains of Responsibility. Mention it, it shows real-world understanding.

Two flavours, know both:
- **Every handler runs** unless one rejects (middleware, validation, discounts applied one after another).
- **The first handler that can handle it does, and stops** (support ticket escalation: L1 → L2 → manager; expense approval by amount).

**When not to:** the steps are fixed and few. A plain method calling 3 private methods in order is fine.

> "Checks are added and reordered over time, so a chain of handlers: each does one check and passes the request on. New check = new handler, inserted where it belongs, and nothing else changes."

---

## 6. UML class diagrams (whiteboard version)

In a machine-coding or LLD round, you'll often be asked to "draw the classes first". You don't need full UML, just these:

| You want to show… | Draw | Example |
|---|---|---|
| a class with fields and methods | a box: name / fields / methods | `Order` / `-id: String` / `+cancel(): void` |
| visibility | `+` public, `-` private, `#` protected | |
| **inheritance** ("is a" a class) | solid line, **hollow triangle** at the parent | `Car --|> Vehicle` |
| **implements** an interface | **dashed** line, hollow triangle | `NormalFare ..|> FareStrategy` |
| **composition** (owns it; the part dies with the whole) | **filled diamond** at the owner | `Order *-- OrderLine` |
| **aggregation** (has it, but it lives on its own) | **hollow diamond** at the owner | `Team o-- Player` |
| **association** (uses / knows about) | plain arrow | `Order --> Customer` |
| multiplicity | numbers at the ends | `"1" -- "*"` |

**Composition vs aggregation, the one-line test:** if you delete the whole, does the part still make sense on its own? Delete an order → its order lines are gone (composition). Delete a team → the players still exist (aggregation). In interviews, getting this distinction right matters more than the exact arrow shapes.

Example (the document from §1, in Mermaid, which you can also use in your answers):

```mermaid
classDiagram
    class Document {
        -DocumentState state
        -List~Comment~ comments
        +submit() void
        +approve() void
        +status() String
    }
    class DocumentState {
        <<interface>>
        +submit() DocumentState
        +approve() DocumentState
        +reject() DocumentState
    }
    class Draft
    class InReview
    class Published
    class Comment {
        -String text
    }
    class User {
        -String name
    }
    Document --> DocumentState
    DocumentState <|.. Draft
    DocumentState <|.. InReview
    DocumentState <|.. Published
    Document "1" *-- "*" Comment : composition
    Document --> User : author
```

**How to draw one in an interview (5 minutes, before coding):**
1. Boxes for the nouns (your 4-step method, step 1).
2. Only the important fields; skip getters and setters.
3. Interfaces marked `<<interface>>`, with the classes that implement them.
4. Relationships + multiplicity.
5. Point at the diagram and name the patterns ("this interface + these 3 classes are a State").

---

## Cheat sheet

| Pattern | Smell that calls for it | One-line reason | Easily confused with |
|---|---|---|---|
| State | `switch (status)` in every method | each state decides what's allowed and what comes next | Strategy (caller picks it; doesn't change itself) |
| Decorator | subclass per combination of extras | stack wrappers that share one interface | Adapter (changes the interface) |
| Adapter | a class you can't change has the wrong interface | translate theirs to yours | Decorator (same interface, adds behaviour) |
| Command | need undo / queue / log / retry | an action becomes an object | Strategy (a *way* of doing, not *a thing done*) |
| Chain of Responsibility | a growing list of checks in one method | each handler does one check, then passes it on | Decorator (also wraps and forwards, but each handler can **stop** the request) |

**Across both weeks, the patterns machine-coding rounds use most:** Strategy, Factory, Observer, **State** (anything with a status: orders, bookings, elevators, vending machines). Decorator and Chain of Responsibility come up for pricing/add-ons and validation. Command comes up whenever "undo" is in the requirements.
