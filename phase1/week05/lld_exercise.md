# LLD Exercise: Machine Coding #1, Parking Lot (Tue → Thu → Sat → Sun)

The most-asked machine-coding problem in India. This week you design it on paper first (Tue, Thu), then code it **against a 90-minute timer** (Sat), then make it thread-safe and extend it (Sun). From Week 6 the design part goes inside the 90 minutes too.

Code goes in `D:\sysDes\phase1\week05\parkinglot\`. Java. Read `lld_notes.md` §1–§3 before Part A.

## Requirements
1. **Layout.** The lot has several **floors** (numbered from 0). Each floor has numbered **spots**, and each spot has a size: `SMALL`, `MEDIUM` or `LARGE`. The layout is given when the lot is created (it doesn't change while running).
2. **Vehicles** have a licence plate and a type: `BIKE` parks only in `SMALL`, `CAR` only in `MEDIUM`, `TRUCK` only in `LARGE`.
3. **Park.** A vehicle arrives at a given time. The lot gives it the **nearest free spot that fits**: the lowest floor first, then the lowest spot number on that floor. It returns a **ticket** with an id (`T1`, `T2`, … counted only for successful parks), the plate, the spot and the entry time.
   - No free spot that fits → `ParkingFullException`.
   - The same plate is already parked → it fails with a clear message.
4. **Exit.** The driver hands in the ticket id at a given time. The spot becomes free and the lot returns the **fee**: a rate per started hour, `BIKE` ₹10, `CAR` ₹20, `TRUCK` ₹50. A partial hour counts as a full hour; the minimum is 1 hour (15 minutes = 1 hour, 2h 30m = 3 hours, exactly 3h = 3 hours).
   - An unknown ticket id, or one that was already used → `InvalidTicketException`.
5. **Display board.** At any time, show the number of free spots of each size on each floor.
6. **Rules that will change** (Sunday): how a spot is chosen, and how the fee is calculated. Expect new versions of both.

Required: the 2 custom exceptions above · times passed in (no `LocalDateTime.now()` inside the lot) · a `Main` demo that prints the output in Part C.

---

## Part A (Tue): clarify, then classes and fields, on paper. No code yet.

1. **Clarify (5 min, like the real round).** Write down **at least 5 questions** you'd ask the interviewer and the answer you'll assume for each. At least one must be about concurrency and one about the fee. (Use the list in `lld_notes.md` §2.)
2. **Nouns → classes.** Which nouns are classes, which are enums, and which are just fields?
3. **Fields.** For each class, list the fields with types. Think about:
   - A spot is "free" or "taken". Where does that live, and does a spot need to know **which** vehicle is in it?
   - At exit you get only a ticket id. What must the lot store so that `exit("T1", 12:30)` can find the spot, the vehicle type and the entry time?
   - "The same plate is already parked" must be checked fast. What do you store for that?

Send me your list. I'll review it before Thursday.

## Part B (Thu): class diagram, method signatures, strategies, and the race. Still on paper.

Read `lld_notes.md` §4–§6 first (threads, races).

1. **Class diagram** (Mermaid `classDiagram` or a photo of paper): classes, enums, interfaces marked `<<interface>>`, important fields, relationships with multiplicity (a floor has many spots, etc.).
2. **Service signatures.** Write the public methods of your main class with parameter and return types (`park(...)`, `exit(...)`, the board). Nothing inside them yet.
3. **Strategies.** Requirement 6 says two rules will change. For each: the interface name, its one method's signature, and the name of today's implementation. Who creates the implementation, and how does the lot get it?
4. **The race.** Two entry gates call `park` at the same moment and only **one** spot is free. Point at the exact lines (in words or pseudo-code) where both cars could get the same spot. Which tool from §5 would you use, and what exactly would it cover?

Send it to me. I'll review it like an interviewer before you code.

## Part C (Sat): code it against a 90-minute timer

**Rules of the round:**
- Start a timer when you open the IDE. Code from your Part B design (you can look at your own design, not at the notes).
- Order (compile after each step): enums → `Vehicle`, `ParkingSpot`, `Ticket` → `ParkingFloor` → the 2 strategy interfaces + today's implementations → exceptions → `ParkingLot` → `Main`.
- **At 90 minutes, stop and write down** what runs and what doesn't. Then finish without the timer. Send me both: the time it took and the code.
- Run `javac` and `java` yourself before you send it.

**`Main` demo.** Set up the lot:
```
Floor 0: spot 1 SMALL, spot 2 MEDIUM, spot 3 MEDIUM, spot 4 LARGE
Floor 1: spot 1 SMALL, spot 2 MEDIUM
```
Then do these steps (all on the same day):
```
10:00 park CAR   KA-01
10:05 park CAR   KA-02
10:10 park CAR   KA-03
10:15 park CAR   KA-04          (fails: nothing free)
10:20 park TRUCK KA-05
10:25 park BIKE  KA-06
10:30 park CAR   KA-01          (fails: already parked)
10:40 exit T5
      show the board
12:30 exit T1
12:31 exit T1                   (fails: already used)
12:35 park CAR   KA-04
13:20 exit T4
      show the board
```

Expected output (wording and spacing can differ; the ids, spots and numbers can't):
```
T1: KA-01 parked at F0-2 (10:00)
T2: KA-02 parked at F0-3 (10:05)
T3: KA-03 parked at F1-2 (10:10)
Park failed: no free spot for CAR
T4: KA-05 parked at F0-4 (10:20)
T5: KA-06 parked at F0-1 (10:25)
Park failed: KA-01 is already parked
T5 exit: KA-06 left F0-1, 15 min, fee 10
Floor 0: SMALL 1, MEDIUM 0, LARGE 0
Floor 1: SMALL 1, MEDIUM 0, LARGE 0
T1 exit: KA-01 left F0-2, 150 min, fee 60
Exit failed: ticket T1 is not active
T6: KA-04 parked at F0-2 (12:35)
T4 exit: KA-05 left F0-4, 180 min, fee 150
Floor 0: SMALL 1, MEDIUM 0, LARGE 1
Floor 1: SMALL 1, MEDIUM 0, LARGE 0
```

Check by hand why T1 costs ₹60 and T4 costs ₹150 (and not ₹80 or ₹200). Those are the two rounding cases interviewers try.

## Part D (Sun): make it thread-safe, then three changes

**1. Concurrency.** Write `ConcurrencyDemo.java` (separate from `Main`): a lot with **one floor of 50 `MEDIUM` spots**, and **100 cars** (`C-1` … `C-100`) that all call `park` at the same moment from a pool of 8 threads (use the `CountDownLatch` pattern from `lld_notes.md` §6). Print:
```
tickets issued: 50
park failures: 50
distinct spots used: 50
distinct ticket ids: 50
```
Run it 10 times; it must print exactly that every time. If you can, first run it **without** your fix and note what goes wrong (it might take a few runs).

**2. Bikes may overflow.** A `BIKE` may park in a `MEDIUM` spot when no `SMALL` spot is free anywhere. Cars and trucks don't change.

**3. Weekend pricing.** On weekends the lot uses a different fee: **the first 30 minutes are free**, then the normal rate per started hour counted from the start (so 31 minutes = 1 hour, 90 minutes = 2 hours). The weekday fee stays as it is, and `Main` picks which one the lot uses.

For 2 and 3, **don't edit** `ParkingLot` or your existing strategy classes; add new classes and change only the line in `Main` that creates the lot. Count the existing lines you changed.

## Review questions (Sun, after it runs). Write the answers in `parkinglot/review.md`
1. Where did you put your lock (or atomic operation), and how much does it lock: the whole lot, a floor, or one spot? What's the throughput cost, and how would you make it finer?
2. `exit` frees a spot at the same moment `park` is looking for one. Can anything go wrong in your code? Why or why not?
3. The board reads the free counts while cars are parking. Can it show a number that was never true? Does that matter for a display board? (Week 5 HLD: which consistency model is "good enough" here?)
4. The owner adds **EV charging spots**: only electric cars may use them, and they pay ₹30 per hour extra for charging. List every class you'd add or change.
5. The app restarts and every active ticket is lost. What would you change so it survives a restart, and which class would that touch? (One sentence; Week 6 has the details.)
