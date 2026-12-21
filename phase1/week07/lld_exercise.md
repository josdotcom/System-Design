# LLD Exercise: Machine Coding #4, BookMyShow (Tue → Sun)

One problem this week, built in steps. Java. Your code goes in `phase1/week07/bookmyshow/`.

| Part | Day | What | Read first |
|---|---|---|---|
| A | Tue | **12-minute** design drill on paper | `lld_notes.md` §1–§3 |
| B | Thu | Code the core (search, hold, confirm, expiry) against a **60-minute** timer | your Part A design only |
| C | Sat | Cancel a booking + make it **thread-safe** + `ConcurrencyDemo` | `lld_notes.md` §4–§5 |
| D | Sun | Review questions in `bookmyshow/review.md` | `lld_notes.md` §6 |

---

## Requirements
A movie-ticket booking service, in memory (no database, no UI).

1. **Catalogue.** Movies (title). Theatres (name, city). A **show** is one movie in one theatre at one start time. Every show has a seat layout: seat ids like `A1`, each seat **REGULAR** or **PREMIUM**, and a **price per seat type** for that show. All of this is set up in `Main` at the start and doesn't change.
2. **Search.** Given a movie title and a city, list the shows, **earliest first**.
3. **Hold seats.** A user picks **1 to 4** seats of one show. If **every** seat exists and is free, they're all held for that user for **5 minutes**, and the user gets a hold id, the total price and the expiry time. If **any** seat is missing or not free, **nothing** is held and the user gets a clear error.
4. **Free means:** not booked, and either not held or held by a hold that has **expired**. A hold that expires at 10:05 is no longer valid at 10:05 (valid while `now < expiresAt`).
5. **Confirm.** Confirming a hold (we pretend payment succeeded) turns it into a **booking** with a booking id, if the hold hasn't expired and hasn't been used already. Otherwise a clear error and nothing changes.
6. **Seat map.** For a show, print each row with `[ ]` free, `[H]` held, `[X]` booked.
7. **Money** in paise (`long`), printed as rupees with 2 decimals (Week 6 §4).
8. **Time** comes from an injected clock (Week 6 §2). The demo must print the same thing every run.
9. Errors are a custom exception (e.g. `BookingException`) with the message; `Main` catches it and prints it.

Later parts add: cancelling a booking, and several users at the same moment.

---

## Part A (Tue): 12-minute design drill, on paper

Set a timer for **12 minutes**.
1. **Clarify (4 min).** At least **4 questions** you'd ask, each with the answer you'll assume. (Several are answered above. Ask about what isn't: for example, can one user hold seats in two shows at once? What happens to a hold when its user makes a second one?)
2. **Classes (6 min).** Each class, enum and interface with **one line** about its job and its main fields. Answer these two in your design: **where does a seat's status live?** and **which object knows a hold's expiry?**
3. **API (2 min).** The service's public methods with parameter and return types.

When the timer rings, stop. Send me what you have and how many minutes each step really took. I'll review it like an interviewer.

---

## Part B (Thu): code the core against a 60-minute timer

**Rules of the round:**
- Start a timer when you open the IDE. You may look at your Part A design, not at the notes.
- Compile after every file. At **60 minutes, stop** and write down what runs. Then finish without the timer.
- Run `javac` and `java` yourself before you send it. Send me: the time it took, the code, and the output.

Single-threaded is fine today (Part C adds thread safety). Do put the clock behind an interface now.

**`Main` demo.** Set up:
```
Movies: Inception, Dune
Theatres: PVR Phoenix (Pune), INOX Amanora (Pune), PVR Juhu (Mumbai)
Every show uses the same layout: A1–A4 REGULAR, B1–B4 PREMIUM
Shows (all on 26 Dec 2026):
  s1  Inception  PVR Phoenix   18:00   REGULAR 200.00, PREMIUM 350.00
  s2  Inception  INOX Amanora  15:30   REGULAR 180.00, PREMIUM 300.00
  s3  Dune       PVR Phoenix   21:30   REGULAR 200.00, PREMIUM 350.00
  s4  Inception  PVR Juhu      19:00   REGULAR 250.00, PREMIUM 400.00
Clock starts at 26 Dec 2026, 10:00
```
Then, in this order (each line of output starts with the clock time, to make it easy to compare):
```
 1. search "Inception" in "Pune"
 2. Asha holds s1: A1 A2
 3. Bharat holds s1: A2 A3                 (fails: A2 is held; A3 must NOT be held afterwards)
 4. clock +2 min
 5. Bharat holds s1: A3 B1
 6. Dev holds s1: C9                       (fails: no such seat)
 7. Dev holds s1: A4 B2 B3 B4 B1           (fails: 5 seats)
 8. print the seat map of s1
 9. clock +1 min, Asha confirms H1
10. clock +5 min, Bharat confirms H2       (fails: expired at 10:07)
11. Chitra holds s1: A3 B1                 (works: Bharat's hold has expired)
12. Asha confirms H1 again                 (fails: already used)
13. print the seat map of s1
```

Expected output (wording and spacing can differ; the numbers, ids and order can't):
```
Inception in Pune:
  s2 INOX Amanora, 26-Dec 15:30
  s1 PVR Phoenix, 26-Dec 18:00
10:00 Hold H1 for Asha: A1 A2, total 400.00, expires 10:05
10:00 Hold failed for Bharat: seat A2 is not available
10:02 Hold H2 for Bharat: A3 B1, total 550.00, expires 10:07
10:02 Hold failed for Dev: no seat C9 in show s1
10:02 Hold failed for Dev: choose 1 to 4 seats
Seat map s1:
A: [H] [H] [H] [ ]
B: [H] [ ] [ ] [ ]
10:03 Booking BK1 confirmed for Asha: A1 A2, paid 400.00
10:08 Confirm failed: hold H2 expired at 10:07
10:08 Hold H3 for Chitra: A3 B1, total 550.00, expires 10:13
10:08 Confirm failed: hold H1 was already used
Seat map s1:
A: [X] [X] [H] [ ]
B: [H] [ ] [ ] [ ]
```
Check three things by hand before you code:
- Why is H2's total **550.00**?
- Why does the first seat map show A3 as held, but **not** A4?
- At step 11 Bharat's H2 still exists in your data. Why is Chitra allowed to take A3 and B1 anyway?

---

## Part C (Sat): cancel, then make it thread-safe

**1. Cancel a booking.** `cancel(bookingId)`: the seats become free again and the user gets a refund of the full amount. Cancelling the same booking twice is an error. Count the existing lines you had to change.

Add to the end of the Part B demo:
```
14. cancel BK1
15. cancel BK1 again                       (fails)
16. print the seat map of s1
```
Expected:
```
10:08 Booking BK1 cancelled: A1 A2 are free again, refund 400.00
10:08 Cancel failed: booking BK1 is already cancelled
Seat map s1:
A: [ ] [ ] [H] [ ]
B: [H] [ ] [ ] [ ]
```

**2. Thread safety.** Read `lld_notes.md` §4 first. Make `hold`, `confirm` and `cancel` safe when many users call them at the same moment. Write down **where** your lock is and **what it covers** in a comment at the top of the service.

**3. `ConcurrencyDemo.java`** (separate from `Main`). Each run builds a **fresh** service with the same catalogue and a clock frozen at 10:00, starts the threads together with a `CountDownLatch`, waits for all of them, then prints how many holds succeeded and how many failed:
- **Run 1:** 50 threads, each user tries to hold s1 `A1 A2`.
- **Run 2:** 50 threads. Even-numbered users try `A1 B1`; odd-numbered users try `B1 A1` (same seats, opposite order).
- **Run 3:** 8 threads, each user holds a **different** single seat (A1, A2, A3, A4, B1, B2, B3, B4).

Expected, **every run** (run the program 10 times, and it must also finish within a few seconds every time):
```
Run 1: 1 holds succeeded, 49 failed
Run 2: 1 holds succeeded, 49 failed
Run 3: 8 holds succeeded, 0 failed
```
If you can, first run it **without** your lock and write down what you see (more than one success? an exception?). Run 2 is there to catch a deadlock if you lock seat by seat; Run 3 is there to catch a lock that's so strict it refuses valid holds.

---

## Part D (Sun): review questions. Write the answers in `bookmyshow/review.md` (2–4 lines each, no code needed)
1. Where is your lock, and what exactly does it cover? Why is that enough, and what would go wrong if you locked only the line that marks a seat as held?
2. Asha's hold expires at 10:05. Her payment succeeds at 10:05:02, and Chitra already holds the same seats. What does your code do? What should the product do? (There's no single right answer; give one and its cost.)
3. "Add a convenience fee of 2% per booking, waived for premium members." Which classes change, which are new? How many existing lines would you touch?
4. "Users may hold at most 2 times per show in 30 minutes" (bots hold every seat over and over). Where does this rule live? Does this week's HLD §4 help?
5. The real system has 50 app servers and a database. Your `synchronized` is useless there. Describe how a hold works then, in 3–4 lines (`lld_notes.md` §5).
