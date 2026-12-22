# Week 3 (Jan 11–17): Binary Search, Linked List + Caching + Patterns I

**DSA:** Binary Search (classic, and "on the answer") · Linked List
**HLD:** Caching: why and where, read/write strategies, eviction, the 3 classic cache failures, CDN, Redis
**LLD:** Patterns I: Strategy, Factory, Observer, Singleton, Builder · **new design: Stock Price Alert System**

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `test.md`

---

## What's new this week

- **A stricter "Solved".** Steps 1–3 of the checklist below must happen **without me asking**. If I have to prompt for clarifying questions, the approach, or the complexity, log it as **Hint**. Your code is usually right the first time. What's missing is the talking, and interviewers score the talking too.
- **Heavier LLD.** From now on there's a new small design every week. This week's is a Stock Price Alert System, and it uses all 5 patterns. By Weeks 6–7 these become timed 90-minute rounds, like the midterm.
- **Redo this week:** #3 Longest Substring (Week 2 Hint: the `"abba"` trap), cold, on Wednesday.

### Before-you-code checklist (unprompted, every problem)
| # | Step | What it sounds like |
|---|---|---|
| 1 | Clarifying questions: **extremes + output** | "Empty? One element? All equal? Can it be not found? What do I return then?" |
| 2 | Approach in 2–3 lines, **and why it works** | "One half is always sorted, because…" |
| 3 | Complexity **with the number** | O(n log M), n = 10⁴, M = 10⁹ → 10⁴ × 30 = 3×10⁵ |
| 4 | Overflow | `lo + hi` with values up to 10⁹ → 2×10⁹ > 2.1×10⁹ ✗ |
| 5 | Code that follows your approach | if one input fails, find the cause. Don't add an `if` for that input |
| 6 | Trace the smallest input | n = 1, n = 2, target at either end |

---

### Mon, Jan 11 (2h)
- [ ] Read `dsa_notes.md` §1 Binary Search (15m)
- [ ] DSA: #704 Binary Search, #35 Search Insert Position, #74 Search a 2D Matrix
- [ ] HLD: `hld_notes.md` §1 Why cache, and where caches live

### Tue, Jan 12 (2h)
- [ ] DSA: #33 Search in Rotated Sorted Array ⭐, #153 Find Minimum in Rotated Sorted Array
- [ ] LLD: `lld_notes.md` §1 Strategy, §2 Factory
- [ ] LLD: `lld_exercise.md` **Part A** on paper (classes + fields). Send it to me

### Wed, Jan 13 (2h)
- [ ] Read `dsa_notes.md` §2 Binary search on the answer (15m)
- [ ] DSA: #875 Koko Eating Bananas ⭐, #1011 Capacity To Ship Packages Within D Days
- [ ] **Redo #3 Longest Substring Without Repeating Characters cold** (20 min). Trace `"abba"` before submitting
- [ ] HLD: `hld_notes.md` §2 Read/write strategies, §3 Eviction + the 3 classic cache failures

### Thu, Jan 14 (2h)
- [ ] DSA: #34 Find First and Last Position of Element ⭐, #162 Find Peak Element
- [ ] LLD: `lld_notes.md` §3 Observer, §4 Singleton, §5 Builder
- [ ] LLD: right after §3 Observer, Library review **Q3** (reserve a book, get notified when a copy comes back) in `week02/library/review.md`
- [ ] LLD: `lld_exercise.md` **Part B** on paper (who owns each action + which pattern goes where). Send it to me

### Fri, Jan 15 (2h)
- [ ] Read `dsa_notes.md` §3 Linked List (15m)
- [ ] DSA: #206 Reverse Linked List ⭐, #21 Merge Two Sorted Lists ⭐
- [ ] HLD warm-up (10m): flashcards from Weeks 1 and 2. Say **"quiz me"**
- [ ] HLD: `hld_notes.md` §4 CDN, §5 Redis. Then answer the §6 practice questions out loud

### Sat, Jan 16 (5h)
- [ ] DSA block (2.5h): #141 Linked List Cycle, #876 Middle of the Linked List, #19 Remove Nth Node From End ⭐, #143 Reorder List, #2 Add Two Numbers
- [ ] LLD block (2.5h): `lld_exercise.md` **Part C**: code the alert system. **It must compile and run** with the expected demo output

### Sun, Jan 17 (5h)
- [ ] DSA: #138 Copy List with Random Pointer, #146 LRU Cache ⭐ (the linked list from Friday + the eviction policy from Wednesday)
- [ ] Stretch, only if you have energy: #287 Find the Duplicate Number
- [ ] LLD: `lld_exercise.md` **Part D** (2 new requirements, no edits to existing classes) + review questions
- [ ] **Week 3 `test.md`**, closed book (45m). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 3 done, review my tracker"**

### Job search this week (~1.5h, any day)
- [ ] **Resume:** it was due in Week 2 (Sat Jan 9). If you still haven't sent it to me, it's overdue: do it first, before anything else in this list
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / Go / Node.js", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies** (ones you'd accept but aren't your dream). Log any interview questions you get
