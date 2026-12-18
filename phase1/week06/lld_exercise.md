# LLD Exercise: Machine Coding #2 Snake & Ladder (Tue → Thu) and #3 Splitwise (Sat → Sun)

Two rounds this week. Java. Read `lld_notes.md` §1–§3 before Part A.

| Part | Day | What | Where |
|---|---|---|---|
| A | Tue | Snake & Ladder: **12-minute** design drill on paper | send it to me |
| B | Thu | Snake & Ladder: code it against a **60-minute** timer | `phase1/week06/snakeladder/` |
| C | Sat | Splitwise: a full **90-minute** round, design included | `phase1/week06/splitwise/` |
| D | Sun | Splitwise: a new split type, "simplify debts", thread safety + review questions | same folder |

> **Don't read Part C before Saturday.** In a real round you see the problem when the timer starts, and the clarifying-questions step is part of what's being practised.

---

# Snake & Ladder

## Requirements
1. **Board.** Cells are numbered 1 to N (N is given when the game is created; usually 100).
2. **Snakes and ladders.** A snake goes from its head down to its tail. A ladder goes from its bottom up to its top. All of them are given when the game is created and don't change.
3. **Players.** 2 or more players, each with a name. Everyone starts at **0** (off the board). They play in the order given.
4. **A turn.** The player rolls **one six-sided die** and moves forward that many cells.
   - If the move would go **past N**, the player doesn't move (an exact roll is needed to finish).
   - Landing on a snake's head → slide to its tail. Landing on a ladder's bottom → climb to its top.
   - At most **one** jump per turn (the setup guarantees no snake or ladder ends where another one starts).
5. **Winning.** The first player to land exactly on N wins, and the game ends. Playing a turn after that is an error.
6. **Bad setups are refused when the game is created**, with a clear message: a snake that goes up, a ladder that goes down, anything starting or ending outside the board, two things starting on the same cell, a jump ending where another one starts, fewer than 2 players.
7. **Rules that will change** (follow-up questions): the dice (two dice, a crooked one), and extra rules for a roll of 6.

Required: a `Main` demo that produces the output in Part B **every time you run it** (so the rolls can't really be random in the demo; see `lld_notes.md` §2).

## Part A (Tue): 12-minute design drill, on paper

Set a timer for **12 minutes**. This is the "clarify + design" part of a 60-minute round, done for real.
1. **Clarify (4 min).** At least **4 questions** you'd ask the interviewer, each with the answer you'll assume. (Some are already answered above; ask about what isn't.)
2. **Classes (6 min).** Each class, enum and interface with **one line** about its job and its main fields. Which class knows where a jump goes? Which knows whose turn it is?
3. **API (2 min).** The public methods `Main` will call, with parameter and return types.

When the timer rings, stop and send me what you have, plus how many minutes each step really took. I'll review it like an interviewer.

## Part B (Thu): code it against a 60-minute timer

**Rules of the round:**
- Start a timer when you open the IDE. You may look at your Part A design, not at the notes.
- Compile after each file. At **60 minutes, stop** and write down what runs. Then finish without the timer.
- Run `javac` and `java` yourself before you send it. Send me: the time it took, the code, and the output.

**`Main` demo.** Set up:
```
N = 30
Ladders: 3 → 15, 11 → 26
Snakes: 17 → 4, 27 → 9, 29 → 1
Players: Alice, Bob
Rolls, in this order: 3 2 6 4 5 6 2 5 1 3 4 2 6 1 2 3 4 5 2
```
Play until someone wins, then try **one more turn**. After that, try to create a second game with a **snake from 12 to 20**.

Expected output (wording and spacing can differ; the numbers and the order can't):
```
Alice rolled 3: 0 -> 3, ladder to 15
Bob rolled 2: 0 -> 2
Alice rolled 6: 15 -> 21
Bob rolled 4: 2 -> 6
Alice rolled 5: 21 -> 26
Bob rolled 6: 6 -> 12
Alice rolled 2: 26 -> 28
Bob rolled 5: 12 -> 17, snake to 4
Alice rolled 1: 28 -> 29, snake to 1
Bob rolled 3: 4 -> 7
Alice rolled 4: 1 -> 5
Bob rolled 2: 7 -> 9
Alice rolled 6: 5 -> 11, ladder to 26
Bob rolled 1: 9 -> 10
Alice rolled 2: 26 -> 28
Bob rolled 3: 10 -> 13
Alice rolled 4: needs 2, stays at 28
Bob rolled 5: 13 -> 18
Alice rolled 2: 28 -> 30
Alice wins!
Turn failed: the game is over
Setup failed: snake 12 -> 20 must go down
```

**Follow-up questions** (answer in `snakeladder/review.md` after it runs, 2–3 lines each; no code needed):
1. "Now roll **two** dice and move by the sum." Which classes change? How many existing lines?
2. "Add a **crooked** die that only rolls even numbers." Same question.
3. "A 6 gives you another turn, but three 6s in a row cancel the whole turn and send you back to where you started it." Where does this rule live, and why not inside the dice?
4. "The game continues after the first winner until only one player is left; print the ranking." What changes in your turn order?

---

# Splitwise

**Stop here until Saturday.** Start the 90-minute timer, then read on.

&nbsp;

&nbsp;

&nbsp;

## Requirements
An app where friends record shared expenses and see who owes whom.

1. **Users** have an id and a name. They're all registered at the start.
2. **Add an expense.** One user **paid** an amount for a list of **participants**, with a **split type**:
   - `EQUAL`: the amount is divided equally among the participants.
   - `EXACT`: the share of each participant is given, in rupees.
   The payer may or may not be one of the participants. The payer's own share is nobody's debt.
3. **Money is exact.** Amounts have at most 2 decimal places. No paisa may be lost or invented: in `EQUAL`, if the amount doesn't divide evenly, the leftover paise go **one each to the first participants, in the order they were listed** (₹100 among 3 → 33.34, 33.33, 33.33).
4. **Bad expenses are refused** (a custom exception with a clear message), and nothing changes: amount ≤ 0, no participants, an unknown user, `EXACT` shares that don't add up to the amount.
5. **Balances are netted per pair.** If Bharat owes Asha 100 and Asha owes Bharat 30, show only "Bharat owes Asha: 70.00".
6. **Show balances.**
   - All: every pair with a non-zero balance, as `X owes Y: amount`, sorted by the debtor's name, then the creditor's name. `No balances` if there are none.
   - One user: only the lines where that user owes or is owed, in the same order.
7. **Rules that will change** (Sunday): more split types, and a smarter way to settle up.

Required: the custom exception, a `Main` demo that prints the output below.

## Part C (Sat): the 90-minute round

**Rules of the round:** the plan in `lld_notes.md` §1. Minutes 0–20 on paper (questions + classes + the service's methods), then code. Compile after each file. **At 90 minutes, stop** and write down what runs; then finish without the timer. Send me: your paper design, how long each phase took, the code and the output.

**`Main` demo.** Users: `u1` Asha, `u2` Bharat, `u3` Chitra, `u4` Dev. Then:
```
1. Asha paid 1000.00, EQUAL among Asha, Bharat, Chitra, Dev
2. Asha paid 1250.00, EXACT: Bharat 370.00, Chitra 880.00
3. Dev paid 100.00, EQUAL among Asha, Bharat, Chitra
4. Bharat paid 500.00, EXACT: Asha 100.00, Chitra 300.00      (fails)
5. Chitra paid 300.00, EQUAL among Asha, Bharat
6. Asha paid 50.00, EQUAL among Asha, u9                     (fails)
   show all balances
   show Dev's balances
```

Expected output (wording and spacing can differ; the numbers and the order can't):
```
Expense 1 added
Expense 2 added
Expense 3 added
Expense failed: EXACT shares add up to 400.00, not 500.00
Expense 5 added
Expense failed: unknown user u9
All balances:
Bharat owes Asha: 620.00
Bharat owes Chitra: 150.00
Bharat owes Dev: 33.33
Chitra owes Asha: 980.00
Chitra owes Dev: 33.33
Dev owes Asha: 216.66
Dev's balances:
Bharat owes Dev: 33.33
Chitra owes Dev: 33.33
Dev owes Asha: 216.66
```
(The expense number is the step number here, to make the output easy to compare. Number only the successful ones if you prefer.)

Check two lines by hand before you code: why Dev owes Asha **216.66** (not 250.00), and why Bharat owes Dev **33.33** but Asha's share of step 3 is 33.34.

## Part D (Sun): change it, settle it, make it thread-safe

**1. A new split type: `PERCENT`.** Each participant's share is a percentage of the amount; the percentages must add up to exactly 100. Each share is rounded **down** to the paisa, and the leftover paise go one each to the first participants (same rule as `EQUAL`). **Don't edit** your existing split classes; add new ones. Count the existing lines you had to change anywhere.

Add to the end of the demo:
```
7. Bharat paid 200.00, PERCENT: Asha 50, Bharat 25, Chitra 25
8. Chitra paid 90.00, PERCENT: Asha 50, Dev 30                (fails)
   show all balances
```
Expected:
```
Expense 7 added
Expense failed: percentages add up to 80, not 100
All balances:
Bharat owes Asha: 520.00
Bharat owes Chitra: 100.00
Bharat owes Dev: 33.33
Chitra owes Asha: 980.00
Chitra owes Dev: 33.33
Dev owes Asha: 216.66
```

**2. Simplify debts.** Six people paying each other six times is annoying. Add a method that returns a **plan of payments** that settles everyone with as few payments as you reasonably can. It only suggests; it doesn't change the balances. Hint: forget the pairs and start from each person's **net** amount (everything they're owed minus everything they owe). Week 5's heaps may help.

Expected for the balances above:
```
Settle up:
Chitra pays Asha 913.33
Bharat pays Asha 653.33
Dev pays Asha 150.00
```
(3 payments instead of 6. Check that every person's net amount is settled.)

**3. Thread safety.** Write `ConcurrencyDemo.java` (separate from `Main`), using the `CountDownLatch` pattern in `lld_notes.md` §6, with **only Asha and Bharat** registered:
- **Run 1:** 8 threads, each adds 500 expenses of "Asha paid 1.00, EQUAL among Asha, Bharat". Print the balances. Expected: `Bharat owes Asha: 2000.00`.
- **Run 2:** a fresh app. 4 threads do the same as above; the other 4 add "Bharat paid 1.00, EQUAL among Asha, Bharat". Expected: `No balances`.

Run it 10 times; it must print exactly that every time. If you can, first run it without your fix and note what goes wrong.

## Review questions (Sun, after it runs). Write the answers in `splitwise/review.md`
1. Where is your lock (or atomic operation), and what exactly does it cover? What would go wrong if you locked only the single map update instead of the whole expense?
2. Did you keep running balances, or compute them from the expense list each time? Why? What happens if the two ever disagree?
3. The "settle up" plan tells Chitra to pay Asha 913.33, though Chitra only ever borrowed 980.00 from Asha and owes Dev too. Why is that still correct? Why might a user dislike it, and what would you ask the product manager?
4. Add **groups** (a Goa trip, a flat): balances are shown per group, and a user can be in many groups. Which classes do you add or change?
5. A user wants to **delete** an expense they added by mistake. How does your design support that, and which of your answers to Q2 makes it easier?
