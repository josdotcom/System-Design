# Week 5 (Dec 7–13): Heaps, Intervals, Greedy, Trie + CAP & Consistent Hashing + Machine Coding #1

**DSA:** Heaps and Top-K, two heaps, k-way merge, Intervals, Greedy, Trie
**HLD:** CAP and PACELC, consistency models (strong → eventual, quorums), consistent hashing
**LLD:** **your first machine-coding round: Parking Lot** (design on paper Tue/Thu, code against a 90-minute timer Sat) · Java concurrency basics (threads, races, `synchronized`, atomics, `ConcurrentHashMap`)

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `test.md`

Unfinished Week 4 work (and what's still open from Weeks 2 and 3) is in the **Backlog** at the end of this file. It's separate from the daily plan below.

---

## What's new this week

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

### Mon, Dec 7 (2h)
- [ ] Read `dsa_notes.md` §1 Heaps and Top-K (15m). Push 3 numbers into a `priority_queue` and print the top, once with the default and once with `greater<int>`
- [ ] DSA: #1046 Last Stone Weight, #703 Kth Largest Element in a Stream ⭐, #215 Kth Largest Element in an Array ⭐
- [ ] HLD: `hld_notes.md` §1 Why this is hard, §2 CAP

### Tue, Dec 8 (2h)
- [ ] DSA: #973 K Closest Points to Origin ⭐, #621 Task Scheduler
- [ ] LLD: `lld_notes.md` §1 The machine-coding round, §2 The 90-minute plan, §3 Coding fast
- [ ] LLD: `lld_exercise.md` **Part A** on paper (clarifying questions + classes + fields). Send it to me

### Wed, Dec 9 (2h)
- [ ] DSA: #295 Find Median from Data Stream ⭐ (H)
- [ ] **Redo #560 Subarray Sum Equals K cold** (20 min). First write 3 comments: what goes in the map, what I look up, what the map starts with and why
- [ ] HLD: `hld_notes.md` §3 PACELC, §4 Consistency models + quorums

### Thu, Dec 10 (2h)
- [ ] Read `dsa_notes.md` §2 Intervals (10m)
- [ ] DSA: #56 Merge Intervals ⭐, #57 Insert Interval, #435 Non-overlapping Intervals
- [ ] LLD: `lld_notes.md` §4 Threads, §5 Races and the tools that fix them, §6 Concurrency in an LLD round
- [ ] LLD: `lld_exercise.md` **Part B**: class diagram + method signatures + the 2 strategies + where the race is. Send it to me

### Fri, Dec 11 (2h)
- [ ] Read `dsa_notes.md` §3 Greedy (15m)
- [ ] DSA: #452 Minimum Number of Arrows to Burst Balloons, #55 Jump Game ⭐
- [ ] HLD warm-up (10m): say **"quiz me on Week 2 HLD"** (load balancers, stateless services, 1 → 1M users: the HLD you've already done). Use the 4-part failure answer
- [ ] HLD: `hld_notes.md` §5 Consistent hashing. Then answer the §6 practice questions out loud

### Sat, Dec 12 (5h)
- [ ] **Redo #567 Permutation in String cold** (20 min), then the `matches` counter follow-up
- [ ] Read `dsa_notes.md` §4 Trie (10m)
- [ ] DSA block (2.5h): #45 Jump Game II, #134 Gas Station, #763 Partition Labels, #208 Implement Trie ⭐
- [ ] LLD block (2.5h): `lld_exercise.md` **Part C**: code the Parking Lot **against a 90-minute timer**. Note what runs at 90 min, then finish. It must compile and print the expected demo output

### Sun, Dec 13 (5h)
- [ ] DSA: #211 Design Add and Search Words, #23 Merge k Sorted Lists ⭐ (H)
- [ ] Stretch, only if you have energy: #212 Word Search II (H)
- [ ] LLD: `lld_exercise.md` **Part D** (thread-safety demo + bike overflow + weekend pricing, no edits to `ParkingLot`) + review questions
- [ ] **Week 5 `test.md`**, closed book (45m). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 5 done, review my tracker"**, and say which backlog items you finished

### Job search this week (~1.5h, any day)
- [ ] **Resume fixes** (`Downloads/resume_todo.md`), then send it to me for one review pass. This has been carried since Week 1, and everything below waits on it
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / .NET", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get. (After this week you can honestly say "I've built a Parking Lot in a timed round", which is what these companies ask.)

---

## Backlog (do it whenever you have spare time; it isn't part of the plan above)

### Week 4 backlog (files in `phase1/week04/`)

Nothing from Week 4 is marked done in the tracker, so all of it is here, in the Week 4 README's order:

| Was due | Item | Done |
|---|---|---|
| Mon | `dsa_notes.md` §1 Tree basics + DFS, then #104 ⭐, #226 ⭐, #100 | [ ] |
| Mon | HLD `hld_notes.md` §1 SQL vs NoSQL (+ ACID) | [ ] |
| Tue | `dsa_notes.md` §2 BFS, then #102 ⭐, #199, #112 | [ ] |
| Tue | LLD `lld_notes.md` §1 State, §2 Decorator + café **Part A** (classes + fields) | [ ] |
| Wed | #543 Diameter ⭐, #110 Balanced Binary Tree | [ ] |
| Wed | **Redo #424 Longest Repeating Character Replacement cold** (+ why a stale `maxFreq` is OK) | [ ] |
| Wed | HLD `hld_notes.md` §2 Indexes | [ ] |
| Thu | `dsa_notes.md` §3 BST, then #700, #98 ⭐ | [ ] |
| Thu | LLD `lld_notes.md` §3 Adapter, §4 Command, §5 Chain of Responsibility, §6 UML + café **Part B** | [ ] |
| Fri | #230 Kth Smallest in a BST, #235 LCA of a BST ⭐ | [ ] |
| Fri | HLD Week 3 flashcards ("quiz me"); `hld_notes.md` §3 Replication, §4 Sharding, §5 practice Qs | [ ] |
| Sat | **Redo #155 Min Stack cold** (pair-stack version, 10 min) | [ ] |
| Sat | `dsa_notes.md` §4 LCA/build/serialize, then #236 ⭐, #1448, #105 ⭐, #437 | [ ] |
| Sat | LLD café **Part C** (code it, must run) | [ ] |
| Sun | #572, #297 Serialize and Deserialize ⭐ (H) (+ #124 stretch) | [ ] |
| Sun | LLD café **Part D** + review questions | [ ] |
| Sun | Week 4 `test.md` (45m) | [ ] |

### Week 3 backlog (files in `phase1/week03/`), unchanged

| Was due | Item | Done |
|---|---|---|
| Mon | `dsa_notes.md` §1 Binary Search, then #704, #35, #74 | [ ] |
| Mon | HLD `hld_notes.md` §1 Why cache, where caches live | [ ] |
| Tue | #33 Search in Rotated Sorted Array ⭐, #153 Find Minimum in Rotated Sorted Array | [ ] |
| Tue | LLD `lld_notes.md` §1 Strategy, §2 Factory + alert system **Part A** (classes + fields) | [ ] |
| Wed | `dsa_notes.md` §2 BS on the answer, then #875 Koko ⭐, #1011 Ship Packages | [ ] |
| Wed | **Redo #3 Longest Substring cold** (trace `"abba"`) | [ ] |
| Wed | HLD `hld_notes.md` §2 Read/write strategies, §3 Eviction + the 3 cache failures | [ ] |
| Thu | #34 First and Last Position ⭐, #162 Find Peak Element | [ ] |
| Thu | LLD `lld_notes.md` §3 Observer, §4 Singleton, §5 Builder + alert system **Part B** | [ ] |
| Fri | `dsa_notes.md` §3 Linked List, then #206 Reverse ⭐, #21 Merge ⭐ | [ ] |
| Fri | HLD Week 1 + 2 flashcards ("quiz me"); `hld_notes.md` §4 CDN, §5 Redis, §6 practice Qs | [ ] |
| Sat | #141, #876, #19 ⭐, #143, #2 | [ ] |
| Sat | LLD alert system **Part C** (code it, must run) | [ ] |
| Sun | #138 Copy List with Random Pointer, #146 LRU Cache ⭐ (+ #287 stretch) | [ ] |
| Sun | LLD alert system **Part D** + review questions | [ ] |
| Sun | Week 3 `test.md` (45m) | [ ] |

### Week 2 backlog, still open (files in `phase1/week02/`)

| Was due | Item | Done |
|---|---|---|
| Sat | Library **review questions** in `library/review.md` (5 Qs). **Paused in Q1** on Dec 8: next step is comparing `BookCopy` vs a `DVDCopy` field by field and choosing where the parent class goes | [~] |
| Sun | #84 Largest Rectangle in Histogram ⭐ (H) (+ #239 stretch) | [ ] |
| Sun | Week 1 `test.md` + Week 2 `test.md` (45m each) | [ ] |
| Wk 1 | Week 1 flashcards ("quiz me") | [ ] |

(Everything else from Week 2 is done: the Library runs, all the Saturday stack problems are logged.)

### Suggested order when you get spare time
To be straight with you: the backlog is now about 2½ weeks of work, and the **midterm starts Jan 4** (it covers Weeks 1–8). Here's what pays off most, in order:
1. **Finish the Library review questions** (~45 min). You're halfway through Q1, and it closes Week 2's LLD for good.
2. **Redo #155 Min Stack cold** (10 min). It's overdue since Dec 5.
3. **Week 4 HLD §3 Replication, §4 Sharding** (~1h). This week's HLD (CAP, consistent hashing) is about exactly those copies and shards. Read them before Wednesday if you can.
4. **Week 3 LLD §1 Strategy, §2 Factory** (~40 min). The Parking Lot's two changing rules are Strategies. (This week's `lld_notes.md` §3 has a 1-minute version, so this isn't blocking.)
5. **The ⭐ problems**, Week 4 first (trees come up constantly): #104, #226, #102, #543, #98, #235, #236, #105, #297; then Week 3: #33, #875, #34, #206, #21, #19, #146; then #84.
6. **Week 3 HLD (caching)**. It's in nearly every HLD design in Weeks 7–8.
7. Everything else, in table order.

If you build only **one** of the two backlog designs (Stock Alerts or Café), build the **Café** (Week 4): it covers 5 patterns plus your first UML diagram, and machine-coding rounds lean on State and Decorator.
