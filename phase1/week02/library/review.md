# Library: Review Questions (answered Dec 8 + Dec 16)

## Q1. Tomorrow we add DVDs that can also be borrowed. What changes?

- **New:** abstract `LibraryItem { int id; String title; }`, plus `DVD extends LibraryItem { String director; }`
- **Changes:**
  - `Book`: extends `LibraryItem`; `title` moves up to the parent (`isbn` and `author` stay in `Book`).
  - `BookCopy` → `ItemCopy`: `Book book` becomes `LibraryItem item`; `borrowed` stays on the copy (it describes one physical copy, not the title).
  - `Loan`: its field type changes `BookCopy` → `ItemCopy`.
  - `LibraryService`: looks items up by `itemId` instead of `isbn` (a DVD has no ISBN).
- **Unchanged:** `Member`, `MemberType`, `LateFeeCalculator`, `PerDayLateFeeCalculator`
- **Why the parent goes above `Book`/`DVD` and not above the copies:** a `BookCopy` and a `DVDCopy` differ only in what they point to (`id` ✅, pointer ❌, `borrowed` ✅). With the parent above `Book`/`DVD`, one copy class serves every item type, so magazines later need no new copy class.
- **Mistakes caught on the way:** `borrowed` first put in `LibraryItem` (one title has many copies, so it can't say "borrowed"); `id` declared again in `DVD` (it's inherited; a second one would hide the parent's).

## Q2. Faculty pay no late fee. How many existing lines change?

- Add `NoLateFeeCalculator implements LateFeeCalculator` that returns 0.
- Give `MemberType` a fee-calculator field next to `maxBooks`, so each type carries its own rule. No `if FACULTY` anywhere.
- **3 existing lines change:**
  1. `STUDENT(3), FACULTY(10);` → `STUDENT(3, new PerDayLateFeeCalculator()), FACULTY(10, new NoLateFeeCalculator());`
  2. `MemberType(int maxBooks)` → `MemberType(int maxBooks, LateFeeCalculator feeCalculator)`
  3. `LibraryService` line 79 → `loan.getBorrower().getMemberType().getFeeCalculator().calculateFee(...)`
- Optional cleanup: the service's own calculator field and constructor parameter become unused.
- Adding `GUEST(2, new DoubleLateFeeCalculator())` later = **zero** service edits (SOLID O).
- Design note: `MemberType` (models) now depends on the calculators (service package). A cleaner home for the fee interface is `library.models` or its own package.

## Q3. Reserve a book and get notified when a copy comes back

**Deferred:** it needs the Observer pattern (Week 3 `lld_notes.md` §3). Answer it right after reading that section.

## Q4. Two members borrow the last copy at the same instant

**Deferred:** it needs concurrency (Week 5 `lld_notes.md` §4–§6). Answer it right after reading those sections.

## Q5. Which SOLID principle does each follow?

1. `MemberType` enum → **O**: a new member type with its own limit and fee is a new constant, with zero service edits.
2. `LateFeeCalculator` interface → **O** (a new rule is a new class) and **D** (the service depends on the interface, handed in through the constructor).
3. Dates passed in → **D**: the service isn't tied to the system clock, so a test can use any date.

**Rule to remember:** O asks "does a new requirement mean editing old code?"; D asks "does this class create or reach out for its own concrete things (`new …`, `LocalDate.now()`, `new Random()`), or is it handed them?" An interface helps both, but having one doesn't prove either.
