# Week 6 (Jan 18–24): Graphs + Queues, Kafka & API Design + Machine Coding #2 and #3

**DSA:** graphs: DFS/BFS (grids, multi-source), topological sort, Union-Find, Dijkstra (+ a first look at minimum spanning trees)
**HLD:** message queues and Kafka, async processing, delivery guarantees and idempotent consumers, API design (REST, gRPC), idempotency keys
**LLD:** **two timed rounds with the design inside the timer**: Snake & Ladder (Thu, 60 min) and Splitwise (Sat, 90 min) · injecting time/randomness · money in Java (no `double`)

**Job skills:** SQL subqueries · Spring validation, DTOs and error handling · AI-code drill #3

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `job_skills.md` · `test.md`

---

## What's new this week

- **Job skills continue** (`job_skills.md`, about 2 extra hours): one SQL problem on Mon, Wed and Fri, Spring validation and error handling on Saturday with your SecureAuth repo, and an AI-code drill on Sunday (a wallet service: money and retries, both from this week).

- **The design goes inside the timer.** Last week you had two days to design the Parking Lot on paper. Real rounds don't give you that. Tuesday is a 12-minute design drill; Thursday and Saturday are full rounds where the clock starts when you read the problem. `lld_notes.md` §1 has the minute-by-minute plan and the rule that saves rounds: **start coding by minute 20 even if the design isn't perfect**.
- **Don't read the Splitwise requirements before Saturday.** Reading the problem cold is part of the practice.
- **Graphs need two extra sentences before you code:** what are the nodes and edges, and is it directed / weighted? That decides BFS vs Dijkstra, and how you fill the adjacency list.
- **HLD is about things going wrong twice.** A message processed twice, a payment request sent twice. The answer is the same idea both times: **a unique id per operation, recorded in the same transaction as the work** (`hld_notes.md` §4, §6). The 4-part failure answer (failure → impact / SPOF → fix → how) is still required on every "what if X fails?".
- **No redo this week.**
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

### Mon, Jan 18 (2h)
- [ ] Read `dsa_notes.md` §1 Graph basics, DFS and BFS (20m)
- [ ] DSA: #733 Flood Fill, #200 Number of Islands ⭐, #695 Max Area of Island
- [ ] HLD: `hld_notes.md` §1 Why async, §2 Message queues
- [ ] SQL (25m today): read `job_skills.md` §1 once (10m), then #183 Customers Who Never Order

### Tue, Jan 19 (2h)
- [ ] DSA: #994 Rotting Oranges ⭐, #133 Clone Graph ⭐
- [ ] LLD: `lld_notes.md` §1 The round with the design inside, §2 Inject the outside world, §3 Game-loop problems
- [ ] LLD: `lld_exercise.md` **Part A**: Snake & Ladder, **12-minute** design drill on paper. Send it to me

### Wed, Jan 20 (2h)
- [ ] DSA: #130 Surrounded Regions, #127 Word Ladder ⭐ (H)
- [ ] HLD: `hld_notes.md` §3 Kafka, §4 Delivery guarantees and idempotent consumers
- [ ] SQL (15m): #176 Second Highest Salary

### Thu, Jan 21 (2h)
- [ ] Read `dsa_notes.md` §2 Topological sort (10m)
- [ ] DSA: #207 Course Schedule ⭐, #210 Course Schedule II ⭐
- [ ] LLD: `lld_exercise.md` **Part B**: code Snake & Ladder **against a 60-minute timer**. It must compile and print the expected demo output. Then the 4 follow-up questions in `snakeladder/review.md`

### Fri, Jan 22 (2h)
- [ ] Read `dsa_notes.md` §3 Union-Find (15m)
- [ ] DSA: #547 Number of Provinces, #684 Redundant Connection ⭐
- [ ] HLD: `hld_notes.md` §5 API design, §6 Idempotency keys. Then answer the §7 practice questions out loud (use the 4-part failure answer on Q8)
- [ ] SQL (15m): #184 Department Highest Salary

### Sat, Jan 23 (5h)
- [ ] Read `dsa_notes.md` §4 Dijkstra (15m)
- [ ] DSA block (2.5h): #417 Pacific Atlantic Water Flow, #743 Network Delay Time ⭐, #1631 Path With Minimum Effort, #721 Accounts Merge
- [ ] LLD block (2.5h): read `lld_notes.md` §4 Money, §5 Compute vs keep up to date (15m). Then `lld_exercise.md` **Part C**: Splitwise, **a full 90-minute round**, design included. Note what runs at 90 min, then finish. It must compile and print the expected demo output
- [ ] Spring Boot (60m): `job_skills.md` §2 Requests in, errors out (30m read), then the §2.6 task on your SecureAuth repo (30m). Send me the 5 answers

### Sun, Jan 24 (5h)
- [ ] DSA: #787 Cheapest Flights Within K Stops, #1584 Min Cost to Connect All Points
- [ ] Stretch, only if you have energy: #778 Swim in Rising Water (H)
- [ ] LLD: `lld_notes.md` §6 Thread safety in a ledger, then `lld_exercise.md` **Part D** (PERCENT split, settle-up plan, `ConcurrencyDemo`) + review questions
- [ ] AI-code drill #3 (15m): `job_skills.md` §3 (a wallet service), after `lld_notes.md` §6. Send me your bug list, then the fixed code
- [ ] **Week 6 `test.md`**, closed book (45m), then Part D: job skills (10m, scored separately). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 6 done, review my tracker"**

### Job search this week (~1.5h, any day)
- [ ] **Resume:** it was due in Week 2 (Sat Dec 26). If you still haven't sent it to me, it's overdue: do it first, before anything else in this list
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / .NET", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get
