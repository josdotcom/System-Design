# Week 6 (Dec 14–20): Graphs + Queues, Kafka & API Design + Machine Coding #2 and #3

**DSA:** graphs: DFS/BFS (grids, multi-source), topological sort, Union-Find, Dijkstra (+ a first look at minimum spanning trees)
**HLD:** message queues and Kafka, async processing, delivery guarantees and idempotent consumers, API design (REST, gRPC), idempotency keys
**LLD:** **two timed rounds with the design inside the timer**: Snake & Ladder (Thu, 60 min) and Splitwise (Sat, 90 min) · injecting time/randomness · money in Java (no `double`)

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `test.md`

Unfinished Week 5 work (and what's still open from Weeks 2–4) is in the **Backlog** at the end of this file. It's separate from the daily plan below.

> This week was written on **Wed, Dec 16**, so Mon and Tue are already behind you. Start with Monday's list and work forward in order; don't skip ahead to "today".

---

## What's new this week

- **The design goes inside the timer.** Last week you had two days to design the Parking Lot on paper. Real rounds don't give you that. Tuesday is a 12-minute design drill; Thursday and Saturday are full rounds where the clock starts when you read the problem. `lld_notes.md` §1 has the minute-by-minute plan and the rule that saves rounds: **start coding by minute 20 even if the design isn't perfect**.
- **Don't read the Splitwise requirements before Saturday.** Reading the problem cold is part of the practice.
- **Graphs need two extra sentences before you code:** what are the nodes and edges, and is it directed / weighted? That decides BFS vs Dijkstra, and how you fill the adjacency list.
- **HLD is about things going wrong twice.** A message processed twice, a payment request sent twice. The answer is the same idea both times: **a unique id per operation, recorded in the same transaction as the work** (`hld_notes.md` §4, §6). The 4-part failure answer (failure → impact / SPOF → fix → how) is still required on every "what if X fails?".
- **No redo this week.** The four overdue redos (#155, #560, #567, #424) are at the top of the backlog's suggested order.
- **Compile before you send.** Same as last week: run `javac` + `java` yourself before saying "done".
- Same "Solved" rule: checklist steps 1–3 happen **without me asking**, or it's a Hint.

### Before-you-code checklist (unprompted, every problem)
| # | Step | What it sounds like this week |
|---|---|---|
| 1 | Clarifying questions: **extremes + output** | "Can the grid be empty? Is the graph connected? Can there be self-loops or duplicate edges? Are weights ever negative? What do I return if it's unreachable?" |
| 2 | Approach **and why it works** | "Nodes are cells, edges go to the 4 neighbours, unweighted → BFS, because BFS reaches every cell by the fewest steps first." |
| 3 | Complexity **with the number** | 200 × 200 grid → 4×10⁴ cells × 4 neighbours ≈ 1.6×10⁵ steps, space O(R × C). Dijkstra, V = 10⁴, E = 5×10⁴: about 6×10⁴ × 14 ≈ 8×10⁵ |
| 4 | Overflow | #743: times ≤ 100, n ≤ 100 → any path ≤ 10⁴, `int` is fine. #1584: distances ≤ 4×10⁶, a total over 1,000 points can pass 2×10⁹ → `long long` |
| 5 | Code that follows your approach | if one input fails, find the cause. Don't add an `if` for that input |
| 6 | Trace the smallest input | one node, one cell, no edges, a cycle of 2, an unreachable node |

---

### Mon, Dec 14 (2h)
- [ ] Read `dsa_notes.md` §1 Graph basics, DFS and BFS (20m)
- [ ] DSA: #733 Flood Fill, #200 Number of Islands ⭐, #695 Max Area of Island
- [ ] HLD: `hld_notes.md` §1 Why async, §2 Message queues

### Tue, Dec 15 (2h)
- [ ] DSA: #994 Rotting Oranges ⭐, #133 Clone Graph ⭐
- [ ] LLD: `lld_notes.md` §1 The round with the design inside, §2 Inject the outside world, §3 Game-loop problems
- [ ] LLD: `lld_exercise.md` **Part A**: Snake & Ladder, **12-minute** design drill on paper. Send it to me

### Wed, Dec 16 (2h)
- [ ] DSA: #130 Surrounded Regions, #127 Word Ladder ⭐ (H)
- [ ] HLD: `hld_notes.md` §3 Kafka, §4 Delivery guarantees and idempotent consumers

### Thu, Dec 17 (2h)
- [ ] Read `dsa_notes.md` §2 Topological sort (10m)
- [ ] DSA: #207 Course Schedule ⭐, #210 Course Schedule II ⭐
- [ ] LLD: `lld_exercise.md` **Part B**: code Snake & Ladder **against a 60-minute timer**. It must compile and print the expected demo output. Then the 4 follow-up questions in `snakeladder/review.md`

### Fri, Dec 18 (2h)
- [ ] Read `dsa_notes.md` §3 Union-Find (15m)
- [ ] DSA: #547 Number of Provinces, #684 Redundant Connection ⭐
- [ ] HLD: `hld_notes.md` §5 API design, §6 Idempotency keys. Then answer the §7 practice questions out loud (use the 4-part failure answer on Q8)

### Sat, Dec 19 (5h)
- [ ] Read `dsa_notes.md` §4 Dijkstra (15m)
- [ ] DSA block (2.5h): #417 Pacific Atlantic Water Flow, #743 Network Delay Time ⭐, #1631 Path With Minimum Effort, #721 Accounts Merge
- [ ] LLD block (2.5h): read `lld_notes.md` §4 Money, §5 Compute vs keep up to date (15m). Then `lld_exercise.md` **Part C**: Splitwise, **a full 90-minute round**, design included. Note what runs at 90 min, then finish. It must compile and print the expected demo output

### Sun, Dec 20 (5h)
- [ ] DSA: #787 Cheapest Flights Within K Stops, #1584 Min Cost to Connect All Points
- [ ] Stretch, only if you have energy: #778 Swim in Rising Water (H)
- [ ] LLD: `lld_notes.md` §6 Thread safety in a ledger, then `lld_exercise.md` **Part D** (PERCENT split, settle-up plan, `ConcurrencyDemo`) + review questions
- [ ] **Week 6 `test.md`**, closed book (45m). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 6 done, review my tracker"**, and say which backlog items you finished

### Job search this week (~1.5h, any day)
- [ ] **Resume fixes** (`Downloads/resume_todo.md`), then send it to me for one review pass. This has been carried since **Week 1** (six weeks now), and everything below waits on it. If you do only one job-search thing this week, do this one: it's about an hour
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / .NET", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get

---

## Backlog (do it whenever you have spare time; it isn't part of the plan above)

### Week 5 backlog (files in `phase1/week05/`)

Nothing from Week 5 is marked done in the tracker, so all of it is here, in the Week 5 README's order:

| Was due | Item | Done |
|---|---|---|
| Mon | `dsa_notes.md` §1 Heaps and Top-K, then #1046, #703 ⭐, #215 ⭐ | [ ] |
| Mon | HLD `hld_notes.md` §1 Why this is hard, §2 CAP | [ ] |
| Tue | #973 K Closest Points ⭐, #621 Task Scheduler | [ ] |
| Tue | LLD `lld_notes.md` §1–§3 machine-coding round + Parking Lot **Part A** (questions + classes + fields) | [ ] |
| Wed | #295 Find Median from Data Stream ⭐ (H) | [ ] |
| Wed | **Redo #560 Subarray Sum Equals K cold** (3 map comments first): Hint Dec 16, code 8 min | [x] |
| Later | **Redo #560 once more** (10 min): say the 3 comment lines first, with no trace from Claude, to make it a Solved | [ ] |
| Wed | HLD `hld_notes.md` §3 PACELC, §4 Consistency models + quorums | [ ] |
| Thu | `dsa_notes.md` §2 Intervals, then #56 ⭐, #57, #435 | [ ] |
| Thu | LLD `lld_notes.md` §4–§6 concurrency + Parking Lot **Part B** | [ ] |
| Thu | Right after §4–§6: Library review **Q4** (two members borrow the last copy at once) in `week02/library/review.md` | [ ] |
| Fri | `dsa_notes.md` §3 Greedy, then #452, #55 ⭐ | [ ] |
| Fri | HLD "quiz me on Week 2 HLD"; `hld_notes.md` §5 Consistent hashing, §6 practice Qs | [ ] |
| Sat | **Redo #567 Permutation in String cold** + the `matches` counter: Solved Dec 16, 19 min; `matches` rule worked out, coding it is optional | [x] |
| Sat | `dsa_notes.md` §4 Trie, then #45, #134, #763, #208 ⭐ | [ ] |
| Sat | LLD Parking Lot **Part C** (90-minute timer, must run) | [ ] |
| Sun | #211, #23 Merge k Sorted Lists ⭐ (H) (+ #212 stretch) | [ ] |
| Sun | LLD Parking Lot **Part D** + review questions | [ ] |
| Sun | Week 5 `test.md` (45m) | [ ] |

### Week 4 backlog (files in `phase1/week04/`)

Nothing from Week 4 is marked done in the tracker, so all of it is here, in the Week 4 README's order:

| Was due | Item | Done |
|---|---|---|
| Mon | `dsa_notes.md` §1 Tree basics + DFS, then #104 ⭐, #226 ⭐, #100 | [ ] |
| Mon | HLD `hld_notes.md` §1 SQL vs NoSQL (+ ACID) | [ ] |
| Tue | `dsa_notes.md` §2 BFS, then #102 ⭐, #199, #112 | [ ] |
| Tue | LLD `lld_notes.md` §1 State, §2 Decorator + café **Part A** (classes + fields) | [ ] |
| Wed | #543 Diameter ⭐, #110 Balanced Binary Tree | [ ] |
| Wed | **Redo #424 Longest Repeating Character Replacement cold**: Hint Dec 16, code clean. Still open: why a stale `maxFreq` is OK | [x] |
| Wed | HLD `hld_notes.md` §2 Indexes | [ ] |
| Thu | `dsa_notes.md` §3 BST, then #700, #98 ⭐ | [ ] |
| Thu | LLD `lld_notes.md` §3 Adapter, §4 Command, §5 Chain of Responsibility, §6 UML + café **Part B** | [ ] |
| Fri | #230 Kth Smallest in a BST, #235 LCA of a BST ⭐ | [ ] |
| Fri | HLD Week 3 flashcards ("quiz me"); `hld_notes.md` §3 Replication, §4 Sharding, §5 practice Qs | [ ] |
| Sat | **Redo #155 Min Stack cold** (pair-stack version, 10 min): Solved Dec 16, 5 min | [x] |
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
| Thu | Right after §3 Observer: Library review **Q3** (reserve a book, get notified when a copy comes back) in `week02/library/review.md` | [ ] |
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
| Sat | Library **review questions** in `library/review.md`: Q1, Q2, Q5 done Dec 16. Q3 and Q4 moved next to the topics they need (Week 3 and Week 5 backlog below) | [x] |
| Sun | #84 Largest Rectangle in Histogram ⭐ (H) (+ #239 stretch) | [x] |
| Sun | Week 1 `test.md` + Week 2 `test.md` (45m each) | [ ] |
| Wk 1 | Week 1 flashcards ("quiz me") | [ ] |

(Everything else from Week 2 is done: the Library runs, all the Saturday stack problems are logged.)

### Suggested order when you get spare time
To be straight with you: the backlog is now about **3½ weeks** of work, and the **midterm starts Jan 4** (19 days from today; it covers Weeks 1–8). Week 7 (Dec 21–27) is a lighter holiday week, so any free holiday hours are the best chance to cut this down. Here's what pays off most for the midterm, in order:
1. ~~Finish the Library review questions~~ Done Dec 16 (Q3, Q4 wait for their topics).
2. **The four overdue redos, cold** (~70 min total): ~~#155 Min Stack~~ (done Dec 16), ~~#560~~ (Hint Dec 16; one more 10-min redo in a few days), ~~#567~~ (done Dec 16), ~~#424~~ (Hint Dec 16; the stale-`maxFreq` question is still open). Redos are cheap and they're exactly the kind of "seen it before but can I do it alone?" problem the midterm DSA papers test.
3. **Week 5 Parking Lot, Parts A–C** (~4h). It's the most-asked machine-coding problem in India, and the midterm has a 90-minute machine-coding paper. If you build only **one** backlog design, build this one (it replaces last week's advice to pick the Café).
4. **Week 4 HLD §3 Replication, §4 Sharding, then Week 5 HLD (CAP, consistent hashing)** (~2½h). Every HLD design in Weeks 7–8 and the midterm HLD paper uses them.
5. **The ⭐ problems.** Week 5 first: #703, #215, #973, #295, #56, #55, #208, #23. Then Week 4 trees: #104, #226, #102, #543, #98, #235, #236, #105, #297. Then Week 3: #33, #875, #34, #206, #21, #19, #146. Then #84.
6. **Week 3 HLD (caching)**. It's in nearly every HLD design in Weeks 7–8.
7. Everything else, in table order (the Café and Stock Alert designs last).
