# Progress and handoff

**Claude: read this first when continuing on another laptop.** Then read `HOW_TO_USE.md` §4 (tutoring rules) and the current week's `README.md`.
Update this file at the end of every session.

## Where we stopped

- **Last session:** Mon, Dec 28, 2026 (Day 1 on the plan; started early on Dec 24)
- **Day 1: complete.** Everything on the Mon, Dec 28 list is done.
- **Next session: Tue, Dec 29 (Day 2).** Folder `phase1/week01/day2/`. DSA #49 Group Anagrams, #347 Top K Frequent Elements. LLD `lld_notes.md` §1–2 + `Hello.java`.
- **Start Day 2 with:** a 5-minute recall of the load balancer (L4 vs L7), CDN and TLS one-liners, without notes (they were weak on Day 1).

## Day 1 checklist

- [x] Hashing concept (`dsa_notes.md` §1), taught in chat
- [x] #1 Two Sum: 4/4 tests, ~6 min, status **Hint** (Dec 24)
- [x] #1 Two Sum re-solve (2 days late): 6/6 tests, 6 min, code written alone; status **Hint**: no clarifying questions, and the approach said only "hashing" without what's stored or looked up; complexity and step counts correct (Dec 28)
- [x] #217 Contains Duplicate: 7/7 tests, 5 min, status **Hint**: step 1 was not a question; listed brute force → sort → HashSet with correct complexity (Dec 28)
- [x] #242 Valid Anagram: 8/8 tests, 11 min, status **Hint**: "nothing to clarify" (missed the character-set question); 2 HashMaps where int[26] fits; clean version added (Dec 28)
- [x] HLD §1 How a request travels: 36 min, drawn from memory (`day1/image.png`, `day1/RequestFlow.md`). Flow order correct up to the DB; missed the response and render steps. One-liners: TCP/UDP and stateless good; DNS, TLS and CDN partly right; load balancer blank. Review and refined answer are in the file (Dec 28)

## Re-solve queue

| Problem | Why | Re-solve on |
|---|---|---|
| ~~#1 Two Sum~~ | needed a hint on the approach | Dec 26, 2026 → done Dec 28 (6/6, no hints on the code) |

## How we work

- Claude is a tutor first: explain the concept, clear doubts, then ask questions. Stay inside the curriculum. Go slow and steady.
- Each day has a folder: `phase1/weekNN/dayN/`.
- **Daily session loop:** the student says "done". Claude takes the end time from the system clock, runs and reviews the code, updates every tracker (`dsa_problems.md`, the week `README.md`, this file), and prepares the next file with the start time left blank. Claude does **not** start the clock: the student reads the review (and any clean version) first, then says "starting". Only then does Claude write the start time from the system clock.
- Each coding question gets its own Java file there, with the problem, blanks for clarifying questions / approach / complexity, start and end time, an empty method, and named tests that print PASS or FAIL plus an "x/y passed" total. Never put the solution in it before the review.
- The student codes in the file and says "done". Claude reads it, runs it, reviews it like an interviewer, and fills in tests, time taken and status in the header.
- **Review style:** short and easy to skim. A result line (tests, time, status), then **Good:** (praise every part that's right, including good clarifying questions), then **Fix:** (each mistake in one line, with the exact fix, for example the question that should have been asked). No long paragraphs.
- After the review: if the approach and answer are right but the code is poorly written (redundant work, unclear names, messy structure), Claude adds a **clean version as a comment block at the end of the file**, with one line on each thing that changed. If the code is already decently written, Claude says so and says what was good. No "better version" just for the sake of it.
- Hints only, no full solutions. "Solved" counts only if clarifying questions, approach + why, and complexity with a real number were all given without help.

## Session summary: Dec 28, 2026 (Day 1)

**DSA: all code correct, all statuses Hint.** Two Sum re-solve 6 min · #217 5 min · #242 11 min.
- Every problem lost "Solved" on step 1: no clarifying questions, or "nothing to clarify".
- Good: complexity with real step counts every time; listed a middle option (sorting) on #217.
- #242: used 2 HashMaps; `int[26]` fits when the input is lowercase only, and that's O(1) space. Looked up `Map.equals` (an API, not the approach).

**HLD §1: flow strong, one-liners weak.**
- Drew DNS → TCP → TLS → HTTP → CDN → LB → app servers → Redis → DB (on a miss) in the right order.
- Missed: the response and render steps, that the CDN answers static files itself, the load balancer (blank), TLS identity, and regional deployment for dynamic data.

**Session setup changes:** installed JDK 21 (Temurin) on this laptop. Agreed the timing loop (clock starts only on "starting"), the review style, and when to add a clean version.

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
- Giving complexity with a real number. (Dec 28: done, 10^8 vs 10^4.)
- Writing clarifying questions every time, and saying exactly what the map stores and what you look up. (Dec 28: missed on all 3 problems: top priority.)
- HLD one-liners: load balancer L4 vs L7, what a CDN caches, TLS = encryption + identity.
