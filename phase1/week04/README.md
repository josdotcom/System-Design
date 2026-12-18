# Week 4 (Nov 30–Dec 6): Trees, BST + Databases + Patterns II

**DSA:** Binary trees (DFS, BFS), Binary Search Trees, Lowest Common Ancestor, building and serializing trees
**HLD:** Databases: SQL vs NoSQL, indexes, replication, sharding
**LLD:** Patterns II: State, Decorator, Adapter, Command, Chain of Responsibility · UML class diagrams · **new design: Café Ordering System**

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `test.md`

Unfinished Week 3 work (and what's still open from Week 2) is in the **Backlog** at the end of this file. It's separate from the daily plan below.

---

## What's new this week

- **Recursion is the whole game.** Almost every tree problem is "what does my function return for one node, given what it returns for the children?" Before coding a tree problem, say that sentence out loud. It's step 2 of the checklist for trees.
- **Your first UML class diagram.** Part B of the LLD exercise is a class diagram, the way you'd draw it on a whiteboard in a machine-coding round. From Week 5 (Parking Lot) every design starts with one.
- **Redo this week:** #424 Longest Repeating Character Replacement, cold, on Wednesday (Week 2 Hint). Write the 3 template steps as comments first. Then answer the question you left open: why is a `maxFreq` that never goes down still correct?
- Same stricter "Solved" as last week: steps 1–3 below happen **without me asking**, or it's a Hint.

### Before-you-code checklist (unprompted, every problem)
| # | Step | What it sounds like for a tree |
|---|---|---|
| 1 | Clarifying questions: **extremes + output** | "Can the root be null? One node? All on one side (a linked list)? Duplicate values? Negative values?" |
| 2 | Approach **and why it works** | "`height(node)` = 1 + max of the children's heights; a null node has height 0" |
| 3 | Complexity **with the number** | O(n) time, O(h) stack; h = n = 10⁴ for a skewed tree → recursion 10⁴ deep, fine |
| 4 | Overflow | path sums with values up to 10⁹ → `long long` |
| 5 | Code that follows your approach | if one input fails, find the cause. Don't add an `if` for that input |
| 6 | Trace the smallest input | null, one node, two nodes (left child only, then right child only) |

---

### Mon, Nov 30 (2h)
- [ ] Read `dsa_notes.md` §1 Tree basics + DFS (15m)
- [ ] DSA: #104 Maximum Depth of Binary Tree ⭐, #226 Invert Binary Tree ⭐, #100 Same Tree
- [ ] HLD: `hld_notes.md` §1 SQL vs NoSQL (+ ACID)

### Tue, Dec 1 (2h)
- [ ] Read `dsa_notes.md` §2 BFS / level order (10m)
- [ ] DSA: #102 Binary Tree Level Order Traversal ⭐, #199 Binary Tree Right Side View, #112 Path Sum
- [ ] LLD: `lld_notes.md` §1 State, §2 Decorator
- [ ] LLD: `lld_exercise.md` **Part A** on paper (classes + fields). Send it to me

### Wed, Dec 2 (2h)
- [ ] DSA: #543 Diameter of Binary Tree ⭐, #110 Balanced Binary Tree
- [ ] **Redo #424 Longest Repeating Character Replacement cold** (20 min). Comments for the 3 template steps first
- [ ] HLD: `hld_notes.md` §2 Indexes

### Thu, Dec 3 (2h)
- [ ] Read `dsa_notes.md` §3 Binary Search Trees (15m)
- [ ] DSA: #700 Search in a BST, #98 Validate Binary Search Tree ⭐
- [ ] LLD: `lld_notes.md` §3 Adapter, §4 Command, §5 Chain of Responsibility, §6 UML class diagrams
- [ ] LLD: `lld_exercise.md` **Part B**: the UML class diagram + which pattern goes where. Send it to me

### Fri, Dec 4 (2h)
- [ ] DSA: #230 Kth Smallest Element in a BST, #235 Lowest Common Ancestor of a BST ⭐
- [ ] HLD warm-up (10m): Week 3 flashcards. Say **"quiz me"**
- [ ] HLD: `hld_notes.md` §3 Replication, §4 Sharding. Then answer the §5 practice questions out loud

### Sat, Dec 5 (5h)
- [ ] **Redo #155 Min Stack cold** (10 min): the `stack<pair<int,int>>` version, `{value, minSoFar}`
- [ ] Read `dsa_notes.md` §4 LCA, building and serializing trees (15m)
- [ ] DSA block (2.5h): #236 Lowest Common Ancestor of a Binary Tree ⭐, #1448 Count Good Nodes, #105 Construct Binary Tree from Preorder and Inorder ⭐, #437 Path Sum III
- [ ] LLD block (2.5h): `lld_exercise.md` **Part C**: code the café system. **It must compile and run** with the expected demo output

### Sun, Dec 6 (5h)
- [ ] DSA: #572 Subtree of Another Tree, #297 Serialize and Deserialize Binary Tree ⭐ (H)
- [ ] Stretch, only if you have energy: #124 Binary Tree Maximum Path Sum (H)
- [ ] LLD: `lld_exercise.md` **Part D** (2 new requirements, no edits to existing classes) + review questions
- [ ] **Week 4 `test.md`**, closed book (45m). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` (+ the Wk4 confidence column on the Patterns sheet) + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 4 done, review my tracker"**, and say which backlog items you finished

### Job search this week (~1.5h, any day)
- [ ] **Resume fixes** (`Downloads/resume_todo.md`), then send it to me for one review pass. This has been carried since Week 1, and everything below waits on it
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / .NET", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get

---

## Backlog (do it whenever you have spare time; it isn't part of the plan above)

### Week 3 backlog (files in `phase1/week03/`)

Nothing from Week 3 is marked done in the tracker, so all of it is here, in the Week 3 README's order:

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
| Tue | LLD `lld_notes.md` §1 (the 4-step method) + Library **Part A** (next step: `Loan` fields) | [x] Dec 2 |
| Wed | #567 Permutation in String: **continue** from the 2 open questions in `week02/session_log.md` | [x] Dec 2 (Hint) |
| Wed | **Redo #560 Subarray Sum Equals K cold** | [x] Dec 2 (Hint, redo again) |
| Wed | HLD `hld_notes.md` §2 Load balancers | [x] Dec 2 |
| Thu | #209 Minimum Size Subarray Sum; `dsa_notes.md` §2 Stack, then #20 Valid Parentheses ⭐ | [x] Dec 3 (#209 Hint, #20 Solved) |
| Thu | LLD `lld_notes.md` §2 SOLID S, O, L + Library **Part B** (model code) | [x] Dec 3 |
| Fri | #155 Min Stack, #150 Evaluate Reverse Polish Notation | [x] Dec 3 (both Hint; #155 redo Sat Dec 5) |
| Fri | HLD `hld_notes.md` §3 Stateless services + the 1 → 1M users walkthrough | [x] Dec 3 |
| Sat | `dsa_notes.md` §3 Monotonic Stack, then #739 ⭐, #496, #503, #901 | [x] Dec 4 (#739 Solved, #496 Solved, #503 Hint, #901 Hint) |
| Sat | LLD `lld_notes.md` §2 SOLID I, D + Library **Part C** (service + demo, must run) + review questions | [~] Dec 4: I, D read; **Part C coding open** |
| Sun | #84 Largest Rectangle in Histogram ⭐ (H) (+ #239 stretch) | [ ] |
| Sun | Week 1 `test.md` + Week 2 `test.md` (45m each) | [ ] |
| Wk 1 | Week 1 flashcards ("quiz me") | [ ] |

(#424 is done as a Hint; its cold redo is in Wednesday's plan above.)

### Suggested order when you get spare time
The backlog is big now (about 2 weeks of work), so here is what pays off most, in order:
1. **Week 2 LLD §1, the 4-step method** (30 min). Every LLD exercise, this week's included, uses it.
2. **Week 3 LLD notes §1–§5 (Patterns I)**. This week's patterns are compared against them, and Week 5's Parking Lot uses Strategy + Factory.
3. **The ⭐ problems** from both tables (#33, #875, #34, #206, #21, #19, #146, #20, #739, #84). They're the ones most likely to come up.
4. **Week 3 HLD (caching)**. Week 4 HLD §3 builds on "read from a replica vs read from a cache".
5. Everything else, in table order.

If you only build **one** of the two backlog designs (Library or Stock Alerts), build the **Stock Alerts** one. It covers more patterns.
