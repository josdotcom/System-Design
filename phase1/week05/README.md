# Week 5 (Jan 11–17): Heaps, Intervals, Greedy, Trie + CAP & Consistent Hashing + Machine Coding #1

**DSA:** Heaps and Top-K, two heaps, k-way merge, Intervals, Greedy, Trie
**HLD:** CAP and PACELC, consistency models (strong → eventual, quorums), consistent hashing
**LLD:** **your first machine-coding round: Parking Lot** (design on paper Tue/Thu, code against a 90-minute timer Sat) · Java concurrency basics (threads, races, `synchronized`, atomics, `ConcurrentHashMap`)

**Job skills:** SQL grouping (`GROUP BY`, `HAVING`) · Spring Data JPA · AI-code drill #2

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `job_skills.md` · `test.md`

---

## What's new this week

- **Job skills continue** (`job_skills.md`, about 2 extra hours): one SQL problem on Mon, Wed and Fri, Spring Data JPA on Saturday with your SecureAuth repo, and an AI-code drill on Sunday that uses Thursday's concurrency notes.

- **The first timed round.** Saturday's Parking Lot is coded against a 90-minute timer, like a real Flipkart/Swiggy round. You design it on paper first this week (Tue, Thu); from Week 6 the design part is inside the 90 minutes too. `lld_notes.md` §1–§2 explain how to spend the 90 minutes.
- **Concurrency.** "What if two gates park a car at the same moment?" is the follow-up in almost every round. `lld_notes.md` §4–§6 cover it with a C# ↔ Java table (you know `lock` and `ConcurrentDictionary` from work).
- **A rule for every "what if X fails?" question** (`hld_notes.md` §6): **failure → impact (is it a single point of failure?) → fix → how**. You skipped naming the SPOF three times so far, so it's now a fixed 4-part answer.
- **Compile before you send.** Run `javac` + `java` yourself before saying "done". In a real round the interviewer runs it.
- **Redos this week:** #560 Subarray Sum Equals K cold on **Wednesday** (your request; 3rd attempt, write the 3 map comments first). #567 Permutation in String cold on **Saturday**, then the `matches` counter follow-up you wanted to do in the redo.
- Same "Solved" rule: checklist steps 1–3 happen **without me asking**, or it's a Hint.

### Before-you-code checklist (unprompted, every problem)
| # | Step | What it sounds like this week |
|---|---|---|
| 1 | Clarifying questions: **extremes + output** | "Can k be larger than n? Duplicates? Do touching intervals `[1,2]` and `[2,3]` overlap? Is the input already sorted?" |
| 2 | Approach **and why it works** | "Min-heap of size k: the top is the weakest of my best k, so it's the one to drop." For greedy: **why the choice can't be wrong** (or try to break it first) |
| 3 | Complexity **with the number** | n = 10⁵, k = 10: O(n log k) ≈ 10⁵ × 4 = 4×10⁵ steps; space O(k) |
| 4 | Overflow | #973: x, y up to 10⁴ → x² + y² ≤ 2×10⁸, fits an `int`. If they went up to 10⁵ it would be 2×10¹⁰ → `long long` |
| 5 | Code that follows your approach | if one input fails, find the cause. Don't add an `if` for that input |
| 6 | Trace the smallest input | k = 1, k = n, one interval, intervals that touch, one-letter words |

---

### Mon, Jan 11 (2h)
- [ ] Read `dsa_notes.md` §1 Heaps and Top-K (15m). Push 3 numbers into a `priority_queue` and print the top, once with the default and once with `greater<int>`
- [ ] DSA: #1046 Last Stone Weight, #703 Kth Largest Element in a Stream ⭐, #215 Kth Largest Element in an Array ⭐
- [ ] HLD: `hld_notes.md` §1 Why this is hard, §2 CAP
- [ ] SQL (25m today): read `job_skills.md` §1 once (10m), then #182 Duplicate Emails

### Tue, Jan 12 (2h)
- [ ] DSA: #973 K Closest Points to Origin ⭐, #621 Task Scheduler
- [ ] LLD: `lld_notes.md` §1 The machine-coding round, §2 The 90-minute plan, §3 Coding fast
- [ ] LLD: `lld_exercise.md` **Part A** on paper (clarifying questions + classes + fields). Send it to me

### Wed, Jan 13 (2h)
- [ ] DSA: #295 Find Median from Data Stream ⭐ (H)
- [ ] **Redo #560 Subarray Sum Equals K cold** (20 min). First write 3 comments: what goes in the map, what I look up, what the map starts with and why
- [ ] HLD: `hld_notes.md` §3 PACELC, §4 Consistency models + quorums
- [ ] SQL (15m): #570 Managers with at Least 5 Direct Reports

### Thu, Jan 14 (2h)
- [ ] Read `dsa_notes.md` §2 Intervals (10m)
- [ ] DSA: #56 Merge Intervals ⭐, #57 Insert Interval, #435 Non-overlapping Intervals
- [ ] LLD: `lld_notes.md` §4 Threads, §5 Races and the tools that fix them, §6 Concurrency in an LLD round
- [ ] LLD: right after §4–§6, Library review **Q4** (two members borrow the last copy at once) in `week02/library/review.md`
- [ ] LLD: `lld_exercise.md` **Part B**: class diagram + method signatures + the 2 strategies + where the race is. Send it to me

### Fri, Jan 15 (2h)
- [ ] Read `dsa_notes.md` §3 Greedy (15m)
- [ ] DSA: #452 Minimum Number of Arrows to Burst Balloons, #55 Jump Game ⭐
- [ ] HLD warm-up (10m): say **"quiz me on Week 2 HLD"** (load balancers, stateless services, 1 → 1M users: the HLD you've already done). Use the 4-part failure answer
- [ ] HLD: `hld_notes.md` §5 Consistent hashing. Then answer the §6 practice questions out loud
- [ ] SQL (15m): #1193 Monthly Transactions I

### Sat, Jan 16 (5h)
- [ ] **Redo #567 Permutation in String cold** (20 min), then the `matches` counter follow-up
- [ ] Read `dsa_notes.md` §4 Trie (10m)
- [ ] DSA block (2.5h): #45 Jump Game II, #134 Gas Station, #763 Partition Labels, #208 Implement Trie ⭐
- [ ] LLD block (2.5h): `lld_exercise.md` **Part C**: code the Parking Lot **against a 90-minute timer**. Note what runs at 90 min, then finish. It must compile and print the expected demo output
- [ ] Spring Boot (60m): `job_skills.md` §2 Spring Data JPA (30m read), then the §2.6 task on your SecureAuth repo (30m). Send me the 5 answers

### Sun, Jan 17 (5h)
- [ ] DSA: #211 Design Add and Search Words, #23 Merge k Sorted Lists ⭐ (H)
- [ ] Stretch, only if you have energy: #212 Word Search II (H)
- [ ] LLD: `lld_exercise.md` **Part D** (thread-safety demo + bike overflow + weekend pricing, no edits to `ParkingLot`) + review questions
- [ ] AI-code drill #2 (15m): `job_skills.md` §3 (a "thread-safe" counter). Send me your bug list, then the fixed code
- [ ] **Week 5 `test.md`**, closed book (45m), then Part D: job skills (10m, scored separately). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 5 done, review my tracker"**

### Job search this week (~1.5h, any day)
- [ ] **Resume:** it was due in Week 2 (Sat Dec 26). If you still haven't sent it to me, it's overdue: do it first, before anything else in this list
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / .NET", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get. (After this week you can honestly say "I've built a Parking Lot in a timed round", which is what these companies ask.)
