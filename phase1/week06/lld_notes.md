# Week 6 LLD Notes: Design Inside the Round, Injecting the Outside World, Game Loops, Money and Ledgers

This week has **two machine-coding rounds**: Snake & Ladder (Thursday, 60 minutes) and Splitwise (Saturday, 90 minutes). From now on the design is **inside** the timer, like the real round: nobody gives you a day to think.

> **Haven't done Week 5 LLD (Parking Lot) yet?** You need two ideas from it.
> **The round:** you get a problem, ~10 minutes to ask questions and sketch classes, then you code something that **runs** with a `Main` demo. They grade, roughly in order: it runs and is correct → clean classes with one job each → easy to extend (interfaces for the rules that change) → edge cases and exceptions → thread safety if asked.
> **Concurrency:** two threads doing "check, then act" on shared data (e.g. "is this spot free? then take it") can both pass the check. Fix it with one atomic call (`putIfAbsent`, `merge`) or a lock (`synchronized`) around the whole check-and-act. Week 5 `lld_notes.md` §4–§6 has the details (it's in the backlog).

---

## 1. The round with the design inside the timer

### The 90-minute plan (Saturday)
| Minutes | Do | Output |
|---|---|---|
| 0–10 | **Clarify**: read the problem twice, ask 5+ questions, write the assumed answers at the top of `Main.java` as comments | a short list of rules |
| 10–20 | **Design on paper**: nouns → classes/enums, one line per class saying its job, the 1–3 rules that will change → interfaces, the main service's public methods | a sketch, not a pretty UML |
| 20–70 | **Code** in this order: enums → small model classes → interfaces + today's implementations → exceptions → the service → `Main`. **Compile after each file** | code that compiles all the time |
| 70–85 | **Run the demo**, fix, then the edge cases (bad input, empty, duplicates) | the expected output |
| 85–90 | Write 3 lines: what's done, what you'd add next, what you'd change with more time | something to say at the end |

### The 60-minute plan (Thursday)
Same order, squeezed: 0–5 clarify, 5–12 design, 12–50 code, 50–60 run and fix. Some companies really do run 60-minute rounds, usually with a smaller problem like Snake & Ladder or Tic-Tac-Toe.

### The rule that saves rounds
**At 20 minutes (12 in the short round), start coding even if the design isn't perfect.** A design that's 80% right and runs beats a perfect design with no working code. You can refactor in the last 15 minutes; you can't make up for 30 minutes of drawing.

### What a good 10-minute design looks like
```
Rules (assumed):  2–4 players · board 100 · exact roll needed to land on 100 · ...
Classes:
  Board        - knows the size and where each jump goes
  Player       - name, position
  Dice         <<interface>> roll()       ← changes: crooked dice, 2 dice
  Game         - turn order, plays one turn, knows who won
Main service API:
  Game(board, players, dice)
  TurnResult playTurn()
  boolean isOver()
```
That's all. Arrows and multiplicities only if they ask for a diagram.

---

## 2. Inject the outside world: time, randomness, ids

Three things make code impossible to test and demos impossible to predict:
- **the current time** (`LocalDateTime.now()`),
- **random numbers** (`new Random().nextInt(6)`),
- **ids generated in hidden places** (`UUID.randomUUID()`).

If any of these sits deep inside your service, the interviewer can't check your output and you can't write a demo with an "expected output". The fix is the one you used for the parking fee: **hide it behind an interface and pass it in through the constructor** (Week 2 SOLID D).

```java
public interface Clock {
    LocalDateTime now();
}

public class SystemClock implements Clock {            // the real one
    public LocalDateTime now() { return LocalDateTime.now(); }
}

public class FixedClock implements Clock {             // for the demo / tests
    private LocalDateTime time;
    public FixedClock(LocalDateTime start) { this.time = start; }
    public LocalDateTime now() { return time; }
    public void advanceMinutes(long m) { time = time.plusMinutes(m); }
}

public class Library {                                  // the service never calls LocalDateTime.now()
    private final Clock clock;
    public Library(Clock clock) { this.clock = clock; }
}
```
In the round, say: "I've put the clock behind an interface so I can show you a deterministic demo; in production we'd pass the system clock."

**Randomness is the same story.** A game that rolls dice should not create its own `Random`. Give it something it can ask for the next roll, and write one real implementation and one that returns a fixed list of numbers for the demo. This is also exactly what the interviewer's follow-up will need ("now make a crooked dice that only rolls even numbers", "now roll two dice").

**Ids:** a simple counter in the service (`"T" + (++count)`) is fine and predictable. If you need ids from outside, inject an `IdGenerator`.

---

## 3. Game-loop problems (Snake & Ladder, Tic-Tac-Toe, …)

Many machine-coding problems are turn-based games. They share a shape:

| Part | Typical Java | Watch out for |
|---|---|---|
| **Whose turn** | a `Deque<Player>`: `poll()` the current player, `offer()` them back at the end. Or an index `turn = (turn + 1) % n` | removing a player who has finished (the deque makes that easy: just don't put them back) |
| **Game state** | `enum GameStatus { IN_PROGRESS, FINISHED }` | `playTurn()` after the game is over → throw `IllegalStateException`, don't silently do nothing |
| **One turn** | a method that does exactly one move and **returns what happened** (a small result object or a string) | printing from deep inside the model: return data, let `Main` print it |
| **The rules** | separate from the loop: the board knows where a jump goes, the game knows whose turn it is | one 80-line `play()` method that does everything |
| **Setup validation** | check in the constructor, throw `IllegalArgumentException` with a clear message | accepting a broken setup and failing later with a confusing error |

**Fail fast at construction.** If a configuration can never make sense (a jump that goes outside the board, two things starting on the same square, fewer than 2 players), refuse it in the constructor. Then the rest of the code can trust the data, and you don't need `if` checks everywhere.

**Return results instead of printing.** `Main` decides how to show things. The model returns what happened. This keeps the model testable (you can compare the returned value) and is what reviewers look for as "separation of concerns".

```java
public record TurnResult(String player, int roll, int from, int to, String note) { }   // Java 16+
```
(If your JDK is older than 16, write it as a small class with `final` fields, a constructor and getters.)

---

## 4. Money in Java

### Never `double`
```java
System.out.println(0.1 + 0.2);          // 0.30000000000000004
```
`double` stores numbers in binary, and most decimal fractions (like 0.1) can't be stored exactly. Add up thousands of them and the paise drift. In a money question, using `double` is an instant red flag.

Two correct options:

| Option | How | Good for |
|---|---|---|
| **`long` in the smallest unit** (paise) | ₹1,000.50 = `100050L`. Add, subtract, compare with normal operators | machine-coding rounds: simple and exact. **Recommended this week** |
| **`BigDecimal`** | `new BigDecimal("1000.50")` (from a **String**, not a double); `a.add(b)`, `a.compareTo(b)`; `setScale(2, RoundingMode.HALF_UP)` | real banking code, percentages, currency conversion |

`BigDecimal` traps: `new BigDecimal(0.1)` copies the binary error (use the String constructor or `BigDecimal.valueOf(0.1)`); `equals` says `2.0` and `2.00` are **different** (use `compareTo(...) == 0`).

### Splitting without losing a paisa
₹100 among 3 people: 10000 paise / 3 = 3333 each, and 1 paisa is left over. If you drop it, the shares add up to ₹99.99 and the books don't balance. Rule: **compute the base share with integer division, then give the leftover paise one each to the first few people**.
```java
long base = total / n;            // 3333
long left = total % n;            // 1
for (int i = 0; i < n; i++) {
    long share = base + (i < left ? 1 : 0);    // 3334, 3333, 3333
}
```
Whichever rule you choose, **say it and keep it deterministic** (here: list order). Then check: the shares must add up to the total exactly.

### Showing money
```java
static String rupees(long paise) {
    return String.format("%d.%02d", paise / 100, paise % 100);    // 21666 → "216.66", 5 → "0.05"
}
```
(Only for non-negative amounts; print the sign separately if you need one.)

### Validate at the door
Check the input when it arrives, and throw a **custom exception** with a message that says what's wrong:
- amounts must be positive,
- exact shares must add up to the total,
- every user mentioned must exist.

Then the rest of the code can assume the data is valid.

---

## 5. Data you can compute vs data you keep up to date

A common design decision in ledgers, leaderboards and dashboards: some value (a balance, a score, a count) depends on a history of events. Two ways to store it:

| | **Compute on read** | **Maintain on write** |
|---|---|---|
| Store | only the events (the list of expenses) | the events **and** a running total that each new event updates |
| Read | add everything up each time: O(number of events) | O(1) lookup |
| Write | O(1): append | a bit more work: update the totals |
| Risk | slow reads when history is long | the totals and the history must never disagree (keep the update in one place, and lock it if threads are involved) |

Interviewers like hearing both options and a reason for your choice ("reads are far more frequent than writes, so I keep a running total, and I keep the expense list too so we can show history and rebuild the totals if needed").

### Nested maps in Java (you'll want this on Saturday)
```java
Map<String, Map<String, Long>> table = new HashMap<>();

// add 500 to table[a][b], creating the inner map if needed
table.computeIfAbsent(a, k -> new HashMap<>()).merge(b, 500L, Long::sum);

// read table[a][b], 0 if missing
long v = table.getOrDefault(a, Map.of()).getOrDefault(b, 0L);
```
- `computeIfAbsent(key, k -> new HashMap<>())`: returns the inner map, creating and storing it the first time.
- `merge(key, value, Long::sum)`: if the key is missing, store `value`; otherwise store `old + value`. One call instead of get-add-put.
- Need a stable order for printing (e.g. by id)? Use a `TreeMap` instead of `HashMap`, or sort the keys before printing.

**Map keys:** keying by a `String` id is the simplest. If you key by your own class (e.g. `User`), you **must** override `equals` and `hashCode` (or use a `record`, which does it for you), or two equal users will be two different keys.

---

## 6. Thread safety in a ledger

"Two people add expenses at the same moment" is the follow-up this week.

- `ConcurrentHashMap.merge(...)` is **atomic for one key**. So `balances.merge(id, amount, Long::sum)` from many threads never loses an update.
- But one expense usually updates **several** entries (each participant's share, maybe both directions of a pair). Each `merge` is safe on its own; the **group** of updates isn't. A reader could see the expense half-applied.
- Simple, correct answer: make the method that applies one expense `synchronized` (or use one `ReentrantLock` for the whole ledger). Say the cost: all writes go one at a time. For a group-expense app that's fine (a group gets a few writes a minute). If they push: lock per group, since expenses in different groups never touch the same balances.

Testing it is the same as Week 5: start N threads with a `CountDownLatch`, have each add many small expenses, wait for all of them, and check the final balance is exactly what it should be. Run it several times.

```java
ExecutorService pool = Executors.newFixedThreadPool(threads);
CountDownLatch start = new CountDownLatch(1);
for (int t = 0; t < threads; t++) {
    pool.submit(() -> {
        try { start.await(); } catch (InterruptedException e) { return; }
        for (int i = 0; i < perThread; i++) { /* one operation on the shared object */ }
    });
}
start.countDown();                                   // all threads go at once
pool.shutdown();
pool.awaitTermination(30, TimeUnit.SECONDS);         // wait for them to finish
```

---

## 7. Interview questions to practise (out loud)

1. Your game class calls `new Random()` inside `playTurn()`. The interviewer asks for a test that proves a snake works. What do you change?
2. Why is `double` wrong for money? Give the two correct options and when you'd pick each.
3. ₹1,000 split among 3 people. What does each pay, exactly, and how does your code decide who pays the extra paisa?
4. "Show me all balances" is called 100× more often than "add expense". Running totals or recompute? What's the risk of running totals and how do you control it?
5. `ConcurrentHashMap` is thread-safe, so why might your ledger still show a half-applied expense?
6. You're at minute 25 of a 90-minute round and still drawing classes. What do you do?

## Cheat sheet
- 90 min = 10 clarify + 10 design + 50 code + 15 run/fix + 5 wrap-up. Code by minute 20 no matter what.
- Time, randomness, ids: **interfaces passed into the constructor**, never created deep inside.
- Games: `Deque` for turns, a status enum, one method per turn that **returns** what happened, validation in the constructor.
- Money: `long` paise (or `BigDecimal` from a String), never `double`. Split with `/` and `%`, hand out the leftover paise in a fixed order, check the sum.
- Nested map: `computeIfAbsent(a, k -> new HashMap<>()).merge(b, x, Long::sum)`.
- Thread safety: one atomic call per key isn't enough when one operation updates several keys → lock the whole operation.
