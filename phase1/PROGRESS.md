# Progress and handoff

**Claude: read this first when continuing on another laptop.** Then read `HOW_TO_USE.md` §4 (tutoring rules) and the current week's `README.md`.
Update this file at the end of every session.

## Where we stopped

- **Last session:** Thu, Dec 24, 2026 (Day 1, started 4 days before the planned Dec 28)
- **Current task:** #217 Contains Duplicate, in `phase1/week01/day1/ContainsDuplicate.java`. The file is ready, but no code is written yet (0/7 tests).
- **Next step:** the student fills in the three "before coding" points without help, writes the code, then says "check".

## Day 1 checklist

- [x] Hashing concept (`dsa_notes.md` §1), taught in chat
- [x] #1 Two Sum: 4/4 tests, ~6 min, status **Hint**
- [ ] #217 Contains Duplicate
- [ ] #242 Valid Anagram
- [ ] HLD: `hld_notes.md` §1 How a request travels, then draw it from memory

## Re-solve queue

| Problem | Why | Re-solve on |
|---|---|---|
| #1 Two Sum | needed a hint on the approach | Dec 26, 2026 |

## How we work

- Claude is a tutor first: explain the concept, clear doubts, then ask questions. Stay inside the curriculum. Go slow and steady.
- Each day has a folder: `phase1/weekNN/dayN/`.
- Each coding question gets its own Java file there, with the problem, blanks for clarifying questions / approach / complexity, start and end time, an empty method, and named tests that print PASS or FAIL plus an "x/y passed" total. Never put the solution in it.
- The student codes in the file and says "check". Claude reads it, runs it, reviews it like an interviewer, and fills in tests, time taken and status in the header.
- Hints only, no full solutions. "Solved" counts only if clarifying questions, approach + why, and complexity with a real number were all given without help.

## Session summary: Dec 24, 2026

**Hashing: covered**
- Trade-off: O(n) extra space takes a repeated search from O(n²) to O(n).
- Picked the right tool each time: `HashSet` (seen before?), `HashMap` (key → value), `int[26]` (letter counts).
- `map.get(missingKey)` returns `null`, and unboxing it to `int` throws `NullPointerException`. Fix: `getOrDefault(key, 0)`.
- Asked how lookup can be constant time. Explained with buckets: key → hash → index → go straight there; collisions are compared with `equals()`; the table doubles at about 75% full.
- Bucket exercise (16 buckets; 742, 22, 35; look up 38): bucket and comparisons correct. Said the result was 38; the correct answer is `false`, because `contains` returns a boolean.

**Two Sum: review**
- Good: clarifying questions, and checking the map before inserting.
- First assumed the numbers were unique. "Exactly one solution" does not mean unique numbers (`[3, 3]`, target 6).
- Left out what to look up (the complement) and the step counts for n = 10,000 until prompted.
- Code cleanup: store the `map.get()` result instead of looking it up twice.

**Watch for next time**
- Assuming constraints the problem doesn't state.
- Giving complexity with a real number.
