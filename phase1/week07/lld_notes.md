# Week 7 LLD Notes: Booking Systems: Holds That Expire, All-or-Nothing, Seat Locking

Machine coding #4 is **BookMyShow** (movie tickets). It's one of the most-asked machine-coding problems in India because it has everything: a model with several layers, a rule that depends on **time** (a seat hold expires), and a race that's easy to explain and easy to get wrong (**two people, one seat**).

Same round rules as Week 6: the design goes inside the timer, compile after every file, run it yourself before you send it.

> **Haven't done Week 5 LLD (concurrency) yet?** What you need this week, in four lines:
> - Two threads doing **check-then-act** ("is the seat free? then take it") can both pass the check before either acts. Both "win".
> - Fix: make the check and the act **one step**: a `synchronized` block around both, or one atomic call.
> - `AtomicInteger.incrementAndGet()` is a thread-safe counter (use it for ids).
> - Test with a `CountDownLatch` "starting gun" so all threads go at the same moment (Week 5 `lld_notes.md` §6; the snippet is repeated in §4 below).

---

## 1. The shape of a booking problem

BookMyShow, a hotel, a meeting room, a doctor's slot, a train berth: they're all the same problem.
- **Inventory:** a fixed set of things (seats in a show).
- **Contention:** many users want the same few things at the same time (a Friday night show).
- **A gap between choosing and paying:** you pick seats, then spend 2–5 minutes paying. Nobody else may take those seats meanwhile, but if you abandon the payment, they can't stay locked forever.

### The nouns, and the one modelling mistake everyone makes
```
Movie      - id, title, duration
Theatre    - name, city, its screens
Screen     - a seat layout (rows, seat ids, seat types)
Show       - one movie on one screen at one start time, with prices per seat type
Seat       - id ("A1") and type (REGULAR / PREMIUM)
Hold       - a user's temporary claim on some seats of one show, with an expiry time
Booking    - a confirmed, paid set of seats of one show
BookingService - search, hold, confirm, cancel
```
**The mistake:** putting a `booked` flag on `Seat`. Seat A1 is a physical chair; it's booked for the **6 pm show** and free for the **9 pm show**. So the status belongs to the **(show, seat)** pair: the `Show` keeps "which of my seats are held or booked". Say this in the design step; interviewers listen for it.

### What changes later (→ interfaces, or at least one place to change)
- **Pricing** (weekend surcharge, premium rows, convenience fee, coupons). Today it's a price per seat type on the show; tomorrow it's a rule. Strategy (Week 3) when it comes.
- **Payment** (UPI, card, wallet). In the round, payment is simulated: `confirm(holdId)` means "payment succeeded".
- **Hold duration** (5 minutes today). A constant in one place.

---

## 2. Holds that expire

### The life of a seat in one show
```mermaid
flowchart TD
    A[AVAILABLE] -->|hold: user picks it| H[HELD by hold H, until expiresAt]
    H -->|confirm before expiresAt| B[BOOKED by booking BK]
    H -->|clock passes expiresAt| A
    B -->|booking cancelled| A
```

### "Expire" without a background thread
You don't need a timer that wakes up at 10:05 to free the seats. Store `expiresAt` in the hold and **decide when you look**:
```java
boolean isFree(String seatId, LocalDateTime now) {
    if (bookedSeats.containsKey(seatId)) return false;
    Hold h = heldSeats.get(seatId);
    return h == null || !now.isBefore(h.expiresAt());   // no hold, or the hold has run out
}
```
This is **lazy expiry**, the same idea as the lazy refill in this week's token bucket (HLD §4) and Redis's own key expiry. It's simpler, and it can't get out of sync. Say: "In production I might add a cleanup job so old holds don't pile up in memory, but correctness doesn't depend on it."

### The clock is injected (Week 6 §2)
`now` comes from a `Clock` passed into the service's constructor, never from `LocalDateTime.now()` inside the code. That's the only way your demo can say "advance 5 minutes; now the hold has expired" and print the same thing every run.

**Boundary:** is a hold that expires at 10:05 still valid at exactly 10:05? Pick a rule and use it **everywhere** (in `isFree` and in `confirm`). The usual choice: valid while `now < expiresAt`, so at 10:05 it's gone. If `isFree` and `confirm` disagree, at 10:05 one user can book a seat that was just given to someone else.

---

## 3. All-or-nothing: several seats in one request

"Hold A2 and A3" when A2 is free and A3 isn't. The answer must be: **hold neither**. A family of 4 doesn't want 3 seats.

The pattern: **validate everything first, then change everything.**
```java
// 1. check: every seat exists, every seat is free
for (String id : seatIds) if (!show.hasSeat(id)) throw new BookingException("no seat " + id);
for (String id : seatIds) if (!show.isFree(id, now)) throw new BookingException("seat " + id + " is not available");
// 2. act: only now touch the state
Hold hold = new Hold(...);
for (String id : seatIds) show.markHeld(id, hold);
```
If you mark seats as you check them, a failure halfway leaves the first seats held by nobody's valid request, and you need an undo loop. Validate-then-act avoids it. (It's the Week 6 Splitwise rule too: a refused expense changes nothing.)

The **check and the act must sit inside the same lock** (§4), or another thread can take A3 between your check and your act.

---

## 4. Seat locking in Java

### The race
Asha and Bharat both click A1 at 10:00:00.000. Without a lock:
| Time | Asha's thread | Bharat's thread |
|---|---|---|
| t1 | `isFree(A1)` → true | |
| t2 | | `isFree(A1)` → true |
| t3 | mark A1 held by Asha | |
| t4 | | mark A1 held by Bharat (overwrites) |
Both get a success message. One of them will be standing in the aisle on Friday.

### Where to put the lock: the options
| Option | How | Correct? | Throughput | Deadlock risk |
|---|---|---|---|---|
| **One global lock** | `synchronized` on `hold()`, `confirm()`, `cancel()` | yes | every show waits for every other show | none |
| **One lock per show** | `synchronized (show) { … }` or a `ReentrantLock` field in `Show` | yes (seats of different shows never interact) | shows run in parallel | none (one lock per request) |
| **One lock per seat** | lock each requested seat, then check + act | yes **only if** you lock in a fixed order | best | **yes**, see below |

**Per show is the sweet spot**, and the answer to give in a round: "A hold only ever touches one show, so I lock that show. Different shows don't block each other. Inside one show, holds are quick (a few map operations), so serialising them is fine even for a Friday night."

```java
public Hold hold(String userId, String showId, List<String> seatIds) {
    Show show = findShow(showId);                 // reading the show map: no lock needed if it never changes after setup
    validateCount(seatIds);                       // checks that don't touch seat state: outside the lock
    synchronized (show) {                         // check + act on THIS show's seats, as one step
        LocalDateTime now = clock.now();
        // ... validate all seats, then mark all (§3)
    }
}
```
`confirm` and `cancel` must lock the **same** show object, because they change the same seat state.

### Why per-seat locks can deadlock
Thread 1 wants [A1, B1] and locks A1 first. Thread 2 wants [B1, A1] and locks B1 first. Now thread 1 waits for B1 (held by 2), and thread 2 waits for A1 (held by 1). Neither ever continues: a **deadlock**.
Fix: **always lock in the same order**: sort the seat ids before locking. Then both threads go for A1 first; one waits, and nobody holds what the other needs. (The `ConcurrencyDemo` in the exercise sends [A1, B1] and [B1, A1] at the same time on purpose. With per-show locking it can't deadlock; with per-seat locking it tests that you sorted.)

### Ids from many threads
`"H" + (++count)` with an `int` field loses or repeats ids under threads (`++` is read-add-write, Week 5). Use `AtomicInteger.incrementAndGet()`.

### Testing it (the same starting gun as Week 5)
```java
ExecutorService pool = Executors.newFixedThreadPool(threads);
CountDownLatch start = new CountDownLatch(1);
AtomicInteger ok = new AtomicInteger(), failed = new AtomicInteger();
for (int t = 0; t < threads; t++) {
    final int i = t;
    pool.submit(() -> {
        try { start.await(); } catch (InterruptedException e) { return; }
        try { service.hold("user" + i, "s1", List.of("A1", "A2")); ok.incrementAndGet(); }
        catch (BookingException e) { failed.incrementAndGet(); }
    });
}
start.countDown();
pool.shutdown();
pool.awaitTermination(30, TimeUnit.SECONDS);
System.out.println(ok.get() + " holds succeeded, " + failed.get() + " failed");   // must be 1 and 49, every run
```

---

## 5. The same problem with many servers (the HLD follow-up)

The interviewer's last question is often: "Your `synchronized` works inside one JVM. The real BookMyShow runs 50 app servers. What now?" A Java lock only stops threads **in the same process**. Across servers, the **shared store** has to do the locking. Three standard answers:

**1. Pessimistic: lock the rows in the database.**
```sql
BEGIN;
SELECT * FROM show_seats WHERE show_id = 's1' AND seat_id IN ('A2','A3') FOR UPDATE;   -- other transactions wait here
-- check they're all AVAILABLE (or their hold has expired), then
UPDATE show_seats SET status = 'HELD', hold_id = 'H9', expires_at = now() + interval '5 minutes'
 WHERE show_id = 's1' AND seat_id IN ('A2','A3');
COMMIT;
```
Correct and simple; rows are locked only for milliseconds. The DB also has the same deadlock risk as §4, so lock rows in a fixed order (`ORDER BY seat_id`).

**2. Optimistic: update only if nothing changed.** No lock; the `WHERE` clause does the check:
```sql
UPDATE show_seats SET status = 'HELD', hold_id = 'H9', expires_at = ...
 WHERE show_id = 's1' AND seat_id IN ('A2','A3') AND status = 'AVAILABLE';
-- rows updated == 2 → you got both.  Fewer → someone beat you: undo and report "not available".
```
(Expired holds complicate the `WHERE`; a cleanup job that flips expired holds back to AVAILABLE keeps it simple.) Best when conflicts are rare; under heavy contention many requests fail and retry.

**3. Redis holds with a TTL.** `SET hold:s1:A2 H9 NX EX 300` succeeds only if nobody holds A2 (`NX`), and Redis deletes it after 300 s by itself (`EX`), which is the expiry for free. Several seats at once → a Lua script so it's all-or-nothing. The final booking is still written to the database.

**Last line of defence, whatever you choose:** a **unique constraint** on `(show_id, seat_id)` in the bookings table. Even if every layer above has a bug, the database refuses the second booking of the same seat.

---

## 6. Interview questions to practise (out loud)

1. Why doesn't `Seat` have a `booked` flag? Where does seat status live, and why?
2. Your hold expires at 10:05 and the user's payment succeeds at 10:05:02. What should happen? What would you tell the product manager?
3. A user holds 4 seats and one is taken. Why do you refuse all 4, and how does your code make sure nothing changed?
4. You lock per seat. Show the deadlock with two users and two seats, and the fix.
5. Why is per-show locking enough here? When would it stop being enough?
6. 50 app servers: the `synchronized` block no longer protects you. Give two ways to hold seats safely, and the trade-off between them.

---

## Cheat sheet
- Status of a seat belongs to **(show, seat)**, kept by the `Show`, not by `Seat`.
- Hold = seats + user + `expiresAt`. Expiry is **lazy**: decided when you look, with an **injected clock**.
- One rule for the boundary (`now < expiresAt` = still held), used in every method.
- Several seats: **validate all, then change all**, inside **one lock**.
- Lock **per show**: correct, simple, no deadlock. Per seat: lock in **sorted order**.
- Ids: `AtomicInteger`. Money: `long` paise (Week 6).
- Across servers: DB `SELECT … FOR UPDATE`, or an optimistic `UPDATE … WHERE status = 'AVAILABLE'`, or Redis `SET NX EX`. Always a **unique constraint** on (show, seat) in bookings.
