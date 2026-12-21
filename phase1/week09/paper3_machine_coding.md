# Midterm Paper 3: Machine Coding (90 minutes, Java)

> ## ⛔ STOP: open this only on **Sat, Mar 27**, when the 90-minute timer starts.
> Or tell Claude **"start midterm paper 3"**: I'll paste the requirements and answer your clarifying questions like an interviewer.

&nbsp;

&nbsp;

&nbsp;

&nbsp;

&nbsp;

## Rules of the round
- **The timer starts now**, before you read the requirements. The design is inside the 90 minutes (the plan from `week06/lld_notes.md` §1): about **20 minutes** for questions + classes + the public methods on paper, then code. **Start coding by minute 20** even if the design isn't perfect.
- Java, your IDE, the Java docs. No notes, no old code, no AI.
- Compile after each file. **At 90 minutes, stop** and write down what compiles and what runs. Then you may finish without the timer.
- Put the code in `phase1/week09/vending/`. Run `javac` and `java` yourself before you send it.
- Send me: your paper design, the minutes each phase took, the code, the output.

---

# Vending Machine

## Requirements

A snack vending machine that takes coins and notes, sells items and gives change.

1. **Items.** Each slot has a **code** (`A1`, `B1`, …), an item **name**, a **price** and a **quantity**. The operator sets them up when the machine is created.
2. **Money.** The machine accepts exactly these: **₹1, ₹2, ₹5, ₹10** coins and **₹20, ₹50, ₹100** notes. Prices and change are always whole rupees, but **store money in paise** (`long`), as in Week 6. Nothing else is accepted.
3. **Cash box.** The machine holds a count of each coin and note. The operator puts some in at the start (for change). Money a customer inserts goes **into the cash box straight away** and can be used as change.
4. **Buying, step by step.**
   - The customer **inserts** money, one coin or note at a time. The machine shows the balance.
   - The customer **selects** a code.
     - Unknown code → refused.
     - Sold out → refused.
     - Balance lower than the price → refused, showing how much more is needed.
     - Otherwise the change is `balance − price`. If the machine **can't give that exact change** from its cash box → refused.
     - Otherwise: the item is dispensed, the change is given, the balance goes back to 0.
   - **A refused selection keeps the balance.** The customer can insert more, choose another item, or cancel.
   - **Cancel** returns **exactly the coins and notes the customer inserted** in this purchase, and the balance goes back to 0.
5. **How change is chosen (for now):** largest coin/note first. Take as many of the largest as fit and are in the cash box, then the next one down, and so on. If that doesn't add up to exactly the change, the change "can't be given" (even if some other combination would have worked; this rule changes in Part 2).
6. **Not every action makes sense at every moment:**
   - Selecting or cancelling **before inserting any money** is refused ("insert money first" / "nothing to return").
   - The operator can switch on **maintenance** only when no purchase is in progress. In maintenance, customers can't insert, select or cancel; the operator can **restock** a slot. Restocking is allowed **only** in maintenance.
7. **Refusals** are a custom exception with a clear message. A refused action changes nothing.

Required: the custom exception and a `Main` demo that prints the output below (wording and spacing can differ; the numbers and the order can't).

## `Main` demo

Set up:
```
Items:     A1 Chips 20.00 x2,  A2 Juice 35.00 x1,  B1 Biscuits 14.00 x3
Cash box:  ₹2 x3,  ₹5 x1,  ₹10 x1
```
Then, in this order (print a line for every step, including the refused ones):
```
select A1
insert 10
select A1
insert 10
select A1
insert 20
select B1
select A2
cancel
insert 50
select A2
insert 20
select A2
select B1
cancel
operator: maintenance on
insert 10
operator: restock A2 +2
operator: maintenance off
insert 100
select C9
select A1
print the stock
print the cash box
```

Expected output:
```
Failed: insert money first. Balance: 0.00
Inserted 10. Balance: 10.00
Failed: insert 10.00 more for Chips. Balance: 10.00
Inserted 10. Balance: 20.00
Dispensed Chips. Change: none
Inserted 20. Balance: 20.00
Failed: cannot give exact change of 6.00; choose another item or cancel. Balance: 20.00
Failed: insert 15.00 more for Juice. Balance: 20.00
Returned: 20
Inserted 50. Balance: 50.00
Dispensed Juice. Change: 10 + 5
Inserted 20. Balance: 20.00
Failed: A2 (Juice) is sold out. Balance: 20.00
Dispensed Biscuits. Change: 2 + 2 + 2
Failed: nothing to return
Maintenance on
Failed: machine is under maintenance
Restocked A2 +2
Maintenance off
Inserted 100. Balance: 100.00
Failed: unknown item C9. Balance: 100.00
Dispensed Chips. Change: 50 + 20 + 10
Stock: A1 Chips x0; A2 Juice x2; B1 Biscuits x2
Cash box: 10 x1, 100 x1 (total 110.00)
```

Check two lines by hand before you code: why the **first** Biscuits purchase (change 6.00) is refused but the **second** one works, and why the cash box ends with exactly ₹110.

---

## Part 2 (after the 90 minutes, ~30 min): a change request

The operator is tired of refusing customers. **New rule:** give change using **any** combination of coins and notes in the cash box, choosing the combination with the **fewest** coins and notes. Refuse only if **no** combination adds up to the change.

- The old "largest first" rule must still be available (some machines keep it). **Choose the rule when the machine is created.**
- Count how many **existing** lines you had to change, anywhere.

Add to the end of the demo: a **fresh** machine with the same set-up, using the new rule:
```
insert 20
select B1
insert 20
select B1
print the cash box
```
Expected:
```
Inserted 20. Balance: 20.00
Dispensed Biscuits. Change: 2 + 2 + 2
Inserted 20. Balance: 20.00
Failed: cannot give exact change of 6.00; choose another item or cancel. Balance: 20.00
Cash box: 5 x1, 10 x1, 20 x2 (total 55.00)
```

## Review questions (after it runs). Write the answers in `vending/review.md`, 2–3 lines each
1. Which design pattern did you use for "not every action makes sense at every moment" (requirement 6), and where would a **"dispensing, please wait"** moment go if dispensing took 3 seconds?
2. Which pattern did you use for the change rule in Part 2? How many existing lines changed, and which SOLID principle does that number show?
3. Two customers can't use one machine at once, but the **operator's app** can restock over the network while a customer is buying. What could go wrong, and what would you lock?
4. The machine now also accepts **UPI**. With UPI there are no coins in and no change out. Which classes change, and which stay the same?
5. The fewest-coins rule in Part 2: what's its time complexity, in terms of the change amount and the number of coins in the box? Is it fast enough for a real machine?

---

<details><summary>🔑 Rubric + a reference design (open only after you've sent your code)</summary>

## Rubric (20 marks; **pass = 14 and it runs**)

| Area | Marks | Full marks look like |
|---|---|---|
| **Runs** | 6 | Compiles; the Part 1 demo prints the expected output **at the 90-minute bell** (3 marks if it runs but with 1–2 wrong lines; 0 if it doesn't compile at the bell) |
| **Design / patterns justified** | 5 | Requirement 6 handled with the **State** pattern (or a clean enum state + switch, which you can defend: 3/5), not a pile of booleans. Change rule behind an interface (**Strategy**), injected in the constructor. You can say **why** each pattern is there |
| **Extensible** | 3 | Part 2 = a **new class** + 1 line in `Main`; 0–2 existing lines changed. (5+ lines changed or editing the old change code: 1/3) |
| **Correctness details** | 3 | Money in paise (`long`), no `double`. A refused action changes nothing (balance, stock, cash box). Cancel returns the **inserted** coins, not "a coin mix that adds up". Change is removed from the cash box only when the sale goes through |
| **Code quality** | 2 | Clear names, small methods, a custom exception, no copy-pasted blocks for each state |
| **Time** | 1 | Design finished by minute ~20, coding started |

The review answers aren't marked, but we'll go through them together. They're the follow-up questions a real interviewer asks in the last 10 minutes.

## A reference design (one of several good ones)

```mermaid
classDiagram
    direction TB
    class VendingMachine {
        -Map~String, Product~ products
        -Map~Denomination, Integer~ cash
        -List~Denomination~ inserted
        -long balance
        -State state
        -ChangeMaker changeMaker
        +insert(Denomination)
        +select(String code) String
        +cancel() List~Denomination~
        +enterMaintenance()
        +exitMaintenance()
        +restock(String code, int qty)
    }
    class State {
        <<interface>>
        +insert(machine, d)
        +select(machine, code)
        +cancel(machine)
    }
    class IdleState
    class HasMoneyState
    class MaintenanceState
    class ChangeMaker {
        <<interface>>
        +makeChange(long paise, Map cash) List~Denomination~
    }
    class GreedyChangeMaker
    class FewestCoinsChangeMaker
    class Product {
        code
        name
        long pricePaise
        int quantity
    }
    class Denomination {
        <<enum>>
        ONE TWO FIVE TEN TWENTY FIFTY HUNDRED
        long paise
    }
    VendingMachine --> State
    VendingMachine --> ChangeMaker
    VendingMachine --> Product
    State <|.. IdleState
    State <|.. HasMoneyState
    State <|.. MaintenanceState
    ChangeMaker <|.. GreedyChangeMaker
    ChangeMaker <|.. FewestCoinsChangeMaker
```

- **States:** `Idle` (insert → add money, go to `HasMoney`; select/cancel → refused), `HasMoney` (insert → add; select → try to sell, on success go to `Idle`, on a refusal stay; cancel → refund, go to `Idle`), `Maintenance` (everything refused). The machine does the actual work (`addMoney`, `trySell`, `refund`); the state only decides **whether** an action is allowed and **which state comes next**.
- **`ChangeMaker`** returns the list of coins, or `null` / an empty `Optional` if impossible, **without touching the cash box**. The machine removes those coins only after deciding to sell. That's what makes "a refused action changes nothing" easy.
- **Greedy:** walk the denominations from largest to smallest, take `min(have, change / value)` of each.
- **Fewest coins (Part 2):** this is the **0/1 knapsack / coin change** idea from Weeks 7–8. Treat each physical coin as an item; `best[s]` = fewest coins that make `s` rupees; loop each coin over `s` from high to low (so each coin is used once). Keep which coin set each `best[s]` to rebuild the list. Time **O(C × A)** for C coins in the box and change A in rupees (say 200 coins × 100 rupees = 2×10⁴: instant). A version that walks each denomination with its count (bounded knapsack) is also full marks; so is backtracking over denominations with a clear explanation (Week 7), since the numbers are tiny.

Reference output (this was produced by running a reference implementation, so the expected output above is exact):
```
--- Part 1 ---  (as above)
--- Part 2 ---
Inserted 20. Balance: 20.00
Dispensed Biscuits. Change: 2 + 2 + 2
Inserted 20. Balance: 20.00
Failed: cannot give exact change of 6.00; choose another item or cancel. Balance: 20.00
Cash box: 5 x1, 10 x1, 20 x2 (total 55.00)
```

**The two hand checks:** First Biscuits: change 6, cash box has ₹2 ×3, ₹5 ×1, ₹10 ×3 (after the Chips sale), ₹20 ×1. Largest first takes the ₹5, then needs ₹1, and there are no ₹1 coins → refused (even though 2 + 2 + 2 would work: that's the Part 2 story). Second Biscuits: the ₹5 went out as change for the Juice, so largest first goes straight to the ₹2s → 2 + 2 + 2. Cash box: starts at 6 + 5 + 10 = 21; +20 (Chips); +50 − 15 (Juice) = 76; +20 − 6 (Biscuits) = 90; the cancelled ₹20 came in and went out; +100 − 80 (Chips) = **110**.

**Review answers, short:**
1. **State.** A 3-second dispense becomes a `DispensingState` that refuses everything, entered from `HasMoney` and left for `Idle` when the hardware says "done". No `if (dispensing)` checks spread around.
2. **Strategy** (`ChangeMaker`), injected in the constructor. 0–1 existing lines changed (only `Main`) → **Open/Closed**: extended by adding a class, not by editing.
3. Restock (`quantity += k`) and a sale (`quantity--`) at the same moment are a read-modify-write race on the same field (lost update), and a sale could see "in stock" while the operator removes the last one. Lock the machine's state for the whole action (a `synchronized` method or one `ReentrantLock` around insert/select/cancel/restock): the critical section is short, so one lock per machine is fine.
4. A `Payment` abstraction: coins/notes become one kind of payment, UPI another (no inserted coins, no change: the "balance" comes from a confirmed UPI payment, and cancel becomes a refund request). `Product`, the stock, the states' rules and `ChangeMaker` stay as they are.
5. O(C × A) as above; with a few hundred coins and change under ₹100 it's tens of thousands of steps: microseconds. Fine.

</details>
