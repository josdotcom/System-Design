# Week 4 (Jan 4–10): Trees, BST + Databases + Patterns II

**DSA:** Binary trees (DFS, BFS), Binary Search Trees, Lowest Common Ancestor, building and serializing trees
**HLD:** Databases: SQL vs NoSQL, indexes, replication, sharding
**LLD:** Patterns II: State, Decorator, Adapter, Command, Chain of Responsibility · UML class diagrams · **new design: Café Ordering System**

**Job skills (new):** SQL joins · Spring Boot core · AI-code drill #1

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `job_skills.md` · `test.md`

---

## What's new this week

- **Job skills: SQL, Spring Boot and an AI-code drill, every week from now to Week 8** (`job_skills.md`). Added on Dec 31 after we checked the course against the job market: Java backend postings ask for Spring Boot and SQL, and some online tests now give you AI-written code to check. It costs about 2 extra hours: one SQL problem on Mon, Wed and Fri (15 min each), Spring Boot on Saturday (60 min, using your own SecureAuth repo), and the drill on Sunday (15 min). Nothing else was removed, so this week is about 22 hours.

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

### Mon, Jan 4 (2h)
- [ ] Read `dsa_notes.md` §1 Tree basics + DFS (15m)
- [ ] DSA: #104 Maximum Depth of Binary Tree ⭐, #226 Invert Binary Tree ⭐, #100 Same Tree
- [ ] HLD: `hld_notes.md` §1 SQL vs NoSQL (+ ACID)
- [ ] SQL (25m today): read `job_skills.md` §1 once (10m), then #584 Find Customer Referee

### Tue, Jan 5 (2h)
- [ ] Read `dsa_notes.md` §2 BFS / level order (10m)
- [ ] DSA: #102 Binary Tree Level Order Traversal ⭐, #199 Binary Tree Right Side View, #112 Path Sum
- [ ] LLD: `lld_notes.md` §1 State, §2 Decorator
- [ ] LLD: `lld_exercise.md` **Part A** on paper (classes + fields). Send it to me

### Wed, Jan 6 (2h)
- [ ] DSA: #543 Diameter of Binary Tree ⭐, #110 Balanced Binary Tree
- [ ] **Redo #424 Longest Repeating Character Replacement cold** (20 min). Comments for the 3 template steps first
- [ ] HLD: `hld_notes.md` §2 Indexes
- [ ] SQL (15m): #175 Combine Two Tables

### Thu, Jan 7 (2h)
- [ ] Read `dsa_notes.md` §3 Binary Search Trees (15m)
- [ ] DSA: #700 Search in a BST, #98 Validate Binary Search Tree ⭐
- [ ] LLD: `lld_notes.md` §3 Adapter, §4 Command, §5 Chain of Responsibility, §6 UML class diagrams
- [ ] LLD: `lld_exercise.md` **Part B**: the UML class diagram + which pattern goes where. Send it to me

### Fri, Jan 8 (2h)
- [ ] DSA: #230 Kth Smallest Element in a BST, #235 Lowest Common Ancestor of a BST ⭐
- [ ] HLD warm-up (10m): Week 3 flashcards. Say **"quiz me"**
- [ ] HLD: `hld_notes.md` §3 Replication, §4 Sharding. Then answer the §5 practice questions out loud
- [ ] SQL (15m): #181 Employees Earning More Than Their Managers

### Sat, Jan 9 (5h)
- [ ] **Redo #155 Min Stack cold** (10 min): the `stack<pair<int,int>>` version, `{value, minSoFar}`
- [ ] Read `dsa_notes.md` §4 LCA, building and serializing trees (15m)
- [ ] DSA block (2.5h): #236 Lowest Common Ancestor of a Binary Tree ⭐, #1448 Count Good Nodes, #105 Construct Binary Tree from Preorder and Inorder ⭐, #437 Path Sum III
- [ ] LLD block (2.5h): `lld_exercise.md` **Part C**: code the café system. **It must compile and run** with the expected demo output
- [ ] Spring Boot (60m): `job_skills.md` §2 (30m read), then the §2.5 task on your SecureAuth repo (30m). Send me the 5 answers

### Sun, Jan 10 (5h)
- [ ] DSA: #572 Subtree of Another Tree, #297 Serialize and Deserialize Binary Tree ⭐ (H)
- [ ] Stretch, only if you have energy: #124 Binary Tree Maximum Path Sum (H)
- [ ] LLD: `lld_exercise.md` **Part D** (2 new requirements, no edits to existing classes) + review questions
- [ ] AI-code drill #1 (15m): `job_skills.md` §3. Send me your bug list, then the fixed code
- [ ] **Week 4 `test.md`**, closed book (45m), then Part D: job skills (10m, scored separately). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` (+ the Wk4 confidence column on the Patterns sheet) + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 4 done, review my tracker"**

### Job search this week (~1.5h, any day)
- [ ] **Resume:** it was due in Week 2 (Sat Dec 26). If you still haven't sent it to me, it's overdue: do it first, before anything else in this list
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / .NET", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get
- [ ] **SecureAuth on the resume as your Spring Boot project** (stack named in the first line), and its README finished. Java postings filter on the words "Spring Boot"
