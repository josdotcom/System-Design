# Week 5 LLD Notes: The Machine-Coding Round + Java Concurrency Basics

This week is your **first machine-coding round**. Up to now you designed slowly over 4 days (Library). In an interview you get one problem statement and **90 minutes** to turn it into working Java code. §1–§3 are about how to use those 90 minutes. §4–§6 are about threads, because "what if two people do this at the same time?" is the follow-up in almost every round (Parking Lot, BookMyShow, Splitwise).

---

## 1. What a machine-coding round is

Companies that ask it: Flipkart, Swiggy, Zomato, PhonePe, Razorpay, Uber, Cred, Atlassian, Walmart, and most Indian product companies at SDE-1/SDE-2. Usually:

- one problem (Parking Lot, Splitwise, Snake & Ladder, BookMyShow, Cab booking…), often with a few pages of requirements,
- 90–120 minutes, your own IDE, **in memory** (no database, no framework, no UI),
- a **driver/demo** (`Main`) that shows it working,
- then 15–30 minutes where the interviewer reads your code and adds a requirement.

### What they grade (in rough order)
| # | They look for | What it means in practice |
|---|---|---|
| 1 | **It runs** | `Main` compiles and shows the main flows. Half-finished "beautiful" code loses to plain working code |
| 2 | **Separation** | models (data) vs services (rules) vs the demo. No 400-line class that does everything |
| 3 | **Extensibility** | the new requirement at the end touches 1–2 places, not 10. That's where Strategy/Factory pay off |
| 4 | **Edge cases** | invalid input, "full", "not found", doing the same thing twice. A custom exception with a clear message |
| 5 | **Readable code** | names that say what things are, small methods, private fields |
| 6 | **Concurrency awareness** | at least: "this method has a race; here's how I'd make it safe". Bonus: it's actually safe |

What they **don't** want: a pattern in every class to look clever, interfaces with one method that will never get a second implementation, or getters and setters for every field "just because".

---

## 2. The 90-minute plan

| Minutes | Step | Output |
|---|---|---|
| 0–10 | **Clarify.** Read the whole statement. Write down your assumptions and ask about anything unclear | 5–10 bullet points of scope + assumptions |
| 10–25 | **Design on paper.** The 4-step method (Week 2 `lld_notes.md` §1): nouns → fields → verbs and owners → rules. Quick class diagram | boxes + arrows, method signatures for the service |
| 25–75 | **Code**, in this order, compiling after each step: enums → models → interfaces + their implementations → exceptions → the service → `Main` | it compiles at every step |
| 75–85 | **Run the demo**, fix what breaks | the expected output |
| 85–90 | **Tidy + talk:** say what you'd do with more time (thread safety, persistence, tests) | |

**If you're running late at minute 60:** stop polishing. Get the main flow working end to end in `Main`, even with a missing edge case. Working-but-incomplete beats complete-but-doesn't-compile every time.

### Clarifying questions that work for almost any problem
1. **Scope:** which features are required, and which can I skip? (Say what you'll skip.)
2. **Actors:** who uses it? (Customer, admin, gate attendant?) Does anyone need a separate interface?
3. **Scale and concurrency:** one user at a time, or many at once? ("Many entry gates" means threads.)
4. **Rules with numbers:** limits, prices, rounding ("is a partial hour a full hour?").
5. **Failure cases:** what happens when it's full, not found, already done?
6. **Output:** what should the demo print?

---

## 3. Coding fast without making a mess

- **Storage = maps.** `Map<String, Ticket> activeTickets = new HashMap<>();` stands in for a database table. Put them inside the service (or a small `XxxRepository` class if you have time).
- **IDs:** a counter in the service (`"T" + (++ticketCounter)`). Thread-safe version: `AtomicInteger` (§5).
- **Time is passed in**, never read inside (`LocalDateTime entryTime` as a parameter). You learned this in the Library (SOLID D): it lets `Main` pretend it's 12:30.
- **Money:** `int` rupees (or `long` paise) is fine in a round; say "in production I'd use `BigDecimal` or paise as `long`".
- **Exceptions:** one custom exception per business failure (`XxxFullException`, `InvalidXxxException`), extending `RuntimeException` so you don't need `throws` everywhere. The message names what went wrong.
- **Enums with fields** (you did `MemberType` with `maxBooks`) are great for fixed lists with data attached.
- **Compile every 10 minutes.** `javac` + `java` before you say "done". (In a real round, the interviewer runs it.)

### Strategy in one minute (from Week 3; you'll need it this week)
When a rule has several versions and will get more ("how to pick", "how to price"), put the rule behind an interface and pass it in through the constructor:

```java
interface ShippingCostStrategy {
    int cost(int weightKg);
}

class FlatRate implements ShippingCostStrategy {
    public int cost(int weightKg) { return 50; }
}

class PerKg implements ShippingCostStrategy {
    public int cost(int weightKg) { return 20 * weightKg; }
}

class OrderService {
    private final ShippingCostStrategy shipping;            // the interface, not FlatRate
    OrderService(ShippingCostStrategy shipping) { this.shipping = shipping; }
    int total(int itemsCost, int weightKg) { return itemsCost + shipping.cost(weightKg); }
}

// Main decides which one:  new OrderService(new PerKg());
```
A new rule = a new class + one changed line in `Main`. The service isn't edited. That's the "Open/Closed" principle from Week 2 in action. (The full Strategy and Factory notes are in Week 3 `lld_notes.md` §1–§2.)

---

## 4. Threads in Java: the 5-minute version

A **thread** is a separate line of execution inside the same program. Two threads share the same objects in memory. That's the source of every concurrency bug.

```java
Runnable task = () -> System.out.println("hello from " + Thread.currentThread().getName());
Thread t = new Thread(task);
t.start();     // runs task on a NEW thread (calling task.run() directly would NOT)
t.join();      // wait for it to finish
```

In real code you rarely create `Thread`s yourself. You use a **thread pool**:

```java
ExecutorService pool = Executors.newFixedThreadPool(4);   // 4 worker threads
Future<Integer> f = pool.submit(() -> 6 * 7);             // runs on some worker
int answer = f.get();                                     // waits for the result → 42
pool.shutdown();                                          // no new tasks; workers exit when done
```

### Bridge from Go and Node.js
| Go | Java |
|---|---|
| `mu.Lock(); defer mu.Unlock()` | `synchronized (obj) { … }`, or `ReentrantLock` with `unlock()` in `finally` |
| `atomic.AddInt64(&x, 1)` | `AtomicLong.incrementAndGet()` (`AtomicInteger` for an `int`) |
| `sync.Map` | `ConcurrentHashMap<K,V>` |
| `go f()` + a channel for the result | `ExecutorService.submit(…)` + `Future.get()` (or `CompletableFuture`) |
| `sync.WaitGroup` | `CountDownLatch` |
| a buffered channel used as a queue | `BlockingQueue` |
| a buffered channel used to limit concurrency | `Semaphore` |

**Coming from Node.js?** Your JavaScript runs on one thread, so `count++` can't be interrupted halfway. In Java, many threads run your code at the same time, so it can. That's the next section.

---

## 5. Race conditions and the tools that fix them

### Race 1: `count++` is not one step
```java
class Counter {
    private int count = 0;
    void increment() { count++; }     // really: read count → add 1 → write count
    int get() { return count; }
}
// 2 threads × 10,000 increments each → prints something like 13,742, not 20,000
```
Both threads read `5`, both write `6`: one increment is lost. This is a **race condition**: the result depends on the timing of the threads.

### Fix A: `synchronized` (a lock)
```java
synchronized void increment() { count++; }   // only one thread at a time inside ANY synchronized method of this object
```
`synchronized` on a method locks `this`. Every other thread that calls a `synchronized` method on the **same object** waits. Simple and correct, but threads queue up, so keep the locked part small.

You can also lock just a block:
```java
void increment() {
    // ... work that doesn't touch shared data, done in parallel ...
    synchronized (this) { count++; }
}
```

### Fix B: atomic classes (no lock)
```java
private final AtomicInteger count = new AtomicInteger(0);
void increment() { count.incrementAndGet(); }        // one indivisible step, done by the CPU
```
`AtomicInteger`, `AtomicLong`, `AtomicBoolean`, `AtomicReference`. The key method is **`compareAndSet(expected, newValue)`**: "if the value is still `expected`, set it to `newValue` and return true; otherwise change nothing and return false". It's how you **claim** something without a lock:

```java
AtomicBoolean taken = new AtomicBoolean(false);
if (taken.compareAndSet(false, true)) {
    // I'm the only thread that ever gets in here
}
```

### Race 2: check-then-act (the one interviewers ask about)
Cinema seat booking:
```java
if (!seat.isBooked()) {        // 1. check   ← thread A and thread B both see "free"
    seat.setBooked(true);      // 2. act     ← both book it → two people, one seat
    return new Booking(seat);
}
```
Each line is fine by itself; the **gap between the check and the act** is the bug. Any time you see "if it's free, take it", "if it's not there, add it", or "if the balance ≥ amount, subtract", ask: *what if another thread runs between these two lines?*

The fix: make check + act **one atomic step**:
- put both lines inside the same `synchronized` block (and make **every** path that touches `booked` use the same lock), or
- use one atomic operation that does both: `compareAndSet(false, true)`, `map.putIfAbsent(k, v)`, `map.remove(k)` (returns null if someone else already removed it).

### `ConcurrentHashMap`: safe map, but not a safe *sequence* of calls
```java
Map<String, Integer> stock = new ConcurrentHashMap<>();
// each single call is thread-safe:
stock.put("apple", 10);
stock.merge("apple", 1, Integer::sum);          // atomic "add 1" (or insert 1)
stock.computeIfAbsent("pear", k -> 0);           // atomic "insert if missing"

// but this SEQUENCE is still a check-then-act race:
if (!stock.containsKey("kiwi")) stock.put("kiwi", 5);    // ✘ use putIfAbsent("kiwi", 5)
```
A plain `HashMap` used from several threads can lose entries or even corrupt itself. If more than one thread writes to a map, it's `ConcurrentHashMap` or a lock, never a plain `HashMap`.

### `volatile`: visibility, not atomicity
Each CPU core may keep its own cached copy of a variable. `volatile` makes every read see the latest write. Good for a simple flag (`volatile boolean running`). **Not** enough for `count++` or check-then-act, because those are still two steps.

### `ReentrantLock`: a lock with more options
```java
private final ReentrantLock lock = new ReentrantLock();
void book() {
    lock.lock();
    try {
        // check + act
    } finally {
        lock.unlock();         // ALWAYS in finally, or an exception leaves it locked forever
    }
}
```
Use it over `synchronized` when you need `tryLock()` ("try for 2 seconds, then give up"), fairness, or one lock **per item** (a lock per seat, per floor) instead of one lock for the whole object.

### Deadlock
Thread 1 locks seat A, then waits for seat B. Thread 2 locks seat B, then waits for seat A. Both wait forever.
**Fix:** always take multiple locks in the **same global order** (e.g. by seat id), or use `tryLock` with a timeout and retry.

---

## 6. Concurrency in an LLD round: what to say and do

### Lock granularity: how much do you lock?
| Option | Correct? | Throughput |
|---|---|---|
| `synchronized` on the whole service method | yes | lowest: every request waits for every other one, even for different seats/floors |
| one lock per group (per show, per floor) | yes, if every path uses the right lock | better: unrelated groups run in parallel |
| atomic claim per item (`compareAndSet` on each seat) | yes, if the claim is the **only** way to take the item | best |

In a 90-minute round: **start with `synchronized` on the method that does check-then-act, and say out loud why it's correct and what you'd do for more throughput.** That's usually the full-marks answer at SDE-1. Refining it to per-item locking is a good extension.

### How to test that it's actually safe
```java
ExecutorService pool = Executors.newFixedThreadPool(8);
CountDownLatch start = new CountDownLatch(1);            // a starting gun, so all threads go together
AtomicInteger successes = new AtomicInteger();

for (int i = 0; i < 100; i++) {
    pool.submit(() -> {
        start.await();                                    // wait for the gun
        try { service.bookSeat("A1"); successes.incrementAndGet(); }
        catch (SeatTakenException e) { /* expected for 99 of them */ }
        return null;                                      // makes it a Callable, so await() may throw
    });
}
start.countDown();                                        // fire
pool.shutdown();
pool.awaitTermination(5, TimeUnit.SECONDS);
System.out.println("successes = " + successes.get());    // must be exactly 1, every run
```
Run it 10 times. If the answer is ever not 1, there's a race. (Remove the `synchronized` and watch it fail; that's the best way to believe it.)

### Interview questions to practise (out loud)
1. Why is `count++` not thread-safe? What are the three steps?
2. What's a check-then-act race? Give an example from a booking system and two ways to fix it.
3. `ConcurrentHashMap` is thread-safe. Why can code that uses it still have a race?
4. `synchronized` vs `ReentrantLock`: when would you pick the second?
5. What's a deadlock, and what's the simplest way to prevent one?

---

## Cheat sheet
| Need | Use |
|---|---|
| a counter or ID generator used by many threads | `AtomicInteger` / `AtomicLong` |
| a map written by many threads | `ConcurrentHashMap` + its atomic methods (`putIfAbsent`, `merge`, `computeIfAbsent`, `remove`) |
| check + act on shared state | `synchronized` around both, or one atomic operation (`compareAndSet`) |
| a stop flag | `volatile boolean` |
| lock with a timeout / per-item locks | `ReentrantLock` (`unlock()` in `finally`) |
| run many tasks | `ExecutorService` + `Future`; shut the pool down |
| start many threads at the same instant (tests) | `CountDownLatch(1)` |
