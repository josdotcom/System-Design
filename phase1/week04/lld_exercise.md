# LLD Exercise: Café Ordering System (Tue → Thu → Sat → Sun)

Think of the ordering screen at a coffee chain like Third Wave or Blue Tokai. Code goes in `D:\sysDes\phase1\week04\cafe\`. Java.

Use the 4-step method from **Week 2** `lld_notes.md` §1: nouns → fields → verbs and owners → rules. If you haven't read it yet (it's first in the backlog's suggested order), read it before Part A.

## Requirements
1. **Menu.** Base drinks: `Espresso` ₹120, `Latte` ₹180, `Cold Coffee` ₹160. Add-ons: `Extra shot` +₹40, `Oat milk` +₹50, `Whipped cream` +₹30, `Caramel syrup` +₹25. A drink can have **any number of add-ons, in any combination, including the same one twice** (two extra shots). A drink's description lists the base and its add-ons, e.g. `Latte + Oat milk + Extra shot`, and its price includes them.
2. **Cart.** A customer (name, number of past orders) builds an order: add a drink, remove a drink, and **undo** the last add or remove (as many times as they like).
3. **Discounts**, checked in this fixed order, and **every one that applies is applied** to the running total:
   1. `HAPPY_HOUR`: 20% off if the order is placed between 15:00 and 17:00 (pass the time in, don't read the clock).
   2. `FIRST10`: 10% off if the customer typed this coupon code.
   3. `LOYALTY`: ₹50 off if the customer has 5 or more past orders.
   The total never goes below ₹0. The bill shows each discount that was applied and how much it took off.
4. **Payment** goes through a third-party SDK that **you can't edit**:
   ```java
   class PayQuickSdk {
       // amount in paise; returns a transaction id like "PQ-1"
       String charge(String merchantId, long amountInPaise) { ... }
       void refund(String transactionId) { ... }
   }
   ```
   The rest of your code must not know PayQuick exists. (Write this class yourself as a fake that prints `[PayQuick] charged … paise, txn PQ-n` and counts transactions.)
5. **Order lifecycle:** `CART → PLACED` (when paid) `→ PREPARING → READY → COMPLETED`. An order can be **cancelled only while PLACED** (that refunds the payment). Any other move, e.g. cancelling while PREPARING or preparing a cancelled order, throws `IllegalOrderStateException` with a message naming the action and the current status. Cart actions (add, remove, undo) are only allowed in `CART`.

Required:
- custom exception `IllegalOrderStateException`
- the 5 patterns from this week's notes each appear **once, where they actually solve a problem**. Part B is where you decide where.

---

## Part A (Tue): classes and fields, on paper. No code yet.

1. **Nouns → classes.** Underline the nouns in the requirements. Which are classes, which are enums, which are just fields, and which are *not part of your system at all* (careful with the SDK)?
2. **Fields.** For each class, list its fields with types. Think about:
   - Where does a drink's price live, if `Latte + Oat milk + Extra shot` is one drink?
   - Should money be a `double`? (Say what you'd use in production, then it's fine to use `double` with 2-decimal printing here.)
   - What does an order need to remember so it can **refund** later?

Send me your list. I'll review it before Thursday.

## Part B (Thu): UML class diagram + where the patterns go. Still on paper.

1. **Draw the class diagram** (`lld_notes.md` §6): classes, interfaces marked `<<interface>>`, the important fields, and the relationships with multiplicity. Mermaid `classDiagram` or a photo of paper, either is fine. Mark at least one **composition** and say why it isn't aggregation.
2. **Patterns.** Answer each in one line, and point at the boxes in your diagram:
   - Add-ons stack in any combination. Which pattern? What interface do the drink and every add-on share?
   - "Undo the last add or remove." Which pattern? What data structure holds the history?
   - Discounts are checked in order and new ones will be added. Which pattern? Is this the "every handler runs" or the "first one handles it and stops" flavour?
   - PayQuick has the wrong method names, the wrong units and the wrong return type. Which pattern? Name your interface.
   - What each action does depends on the order's status. Which pattern? **Draw the state diagram** too (Mermaid `stateDiagram-v2` is fine).
3. **Rules.** Where does each check live? "Cart actions only in CART", "cancel only in PLACED", "total never below ₹0".

Send it to me. I'll review it like an interviewer, before you code.

## Part C (Sat): code it. It must compile and run.

Order (compile after each step): drinks + add-ons → cart commands + undo → discount chain → payment interface + PayQuick fake + adapter → states + exception → `Order` → `Main`.

**`Main` demo.** It must print this (spacing and wording after the numbers can differ, the numbers can't):

```
Setup:
  Alice (5 past orders), placed at 15:30, no coupon
    add Latte + Oat milk + Extra shot
    add Cold Coffee + Whipped cream + Caramel syrup
    add Espresso, then undo
    pay → start preparing → try to cancel → ready → complete
  Bob (0 past orders), placed at 10:00, coupon FIRST10
    add Espresso + Extra shot + Extra shot
    pay → cancel → try to start preparing

Expected output:
Undo: removed Espresso
Order #1 (Alice)
  Latte + Oat milk + Extra shot                   270.00
  Cold Coffee + Whipped cream + Caramel syrup     215.00
  Subtotal                                        485.00
  HAPPY_HOUR                                      -97.00
  LOYALTY                                         -50.00
  Total                                           338.00
[PayQuick] charged 33800 paise, txn PQ-1
Order #1: PLACED
Order #1: PREPARING
Cancel failed: can't cancel an order in PREPARING
Order #1: READY
Order #1: COMPLETED

Order #2 (Bob)
  Espresso + Extra shot + Extra shot              200.00
  Subtotal                                        200.00
  FIRST10                                         -20.00
  Total                                           180.00
[PayQuick] charged 18000 paise, txn PQ-2
Order #2: PLACED
[PayQuick] refunded PQ-2
Order #2: CANCELLED
Prepare failed: can't start preparing an order in CANCELLED
```

Check by hand **why** HAPPY_HOUR is ₹97 and not ₹87 (what would have to change for it to be ₹87?).

## Part D (Sun): three new requirements. **Don't edit** any existing class except where the chain is built and where drinks/add-ons are created.

1. Add a `STUDENT` discount: 15% off if the customer shows a student ID. It goes **between** `FIRST10` and `LOYALTY`.
2. The café adds a second payment provider. Its SDK (also not editable):
   ```java
   class UpiNowSdk {
       boolean collect(String vpa, double amountRupees, String referenceId) { ... }
   }
   ```
   An order can be paid through either provider.
3. Add a `Hazelnut syrup` add-on, +₹35.

Then count the existing lines you changed. If your patterns are in the right places, it's about one line per requirement, and everything else is new classes.

## Review questions (Sun, after it runs). Write the answers in `cafe/review.md`
1. A `Latte + Extra shot + Extra shot` is how many Java objects? The customer now wants to remove **one** extra shot from the middle. Why is that awkward with Decorator, and what would you do?
2. PayQuick charges the card, then your app crashes before the order becomes PLACED. What state is the customer in? What would a real system do? (Week 6 preview: idempotency keys.)
3. Swap the order of `HAPPY_HOUR` and `LOYALTY` and recompute Alice's total. Which order is better for the café, and where in your code is that decision made?
4. Rewrite your `cancel()` as if you had used an `enum OrderStatus` + `switch` instead of State. When would you actually prefer the enum version?
5. Should "undo" still work after the order is PLACED? Where in your design is that rule enforced, and how many places would change if the answer became "yes, within 2 minutes"?
