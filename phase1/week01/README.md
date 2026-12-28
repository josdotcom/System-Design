# Week 1 (Dec 28 – Jan 3): Foundations

**DSA:** Arrays & Hashing · Prefix Sum · Two Pointers
**HLD:** How a request travels · Numbers every engineer knows · Back-of-envelope estimation
**LLD:** Go / JavaScript → Java bridge · OOP in Java · Library Management model (first build)

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `test.md`

**Before Monday (30 min):** install JDK 21 or 25 (LTS) + IntelliJ IDEA Community. Check `java -version` works in the terminal, and run `java templates/dsa_template.java` from the repo folder (type `3` then `1 2 3`; it should print `6`). Set the language to **Java** on LeetCode. Make sure your LeetCode account is set up.

---

### Mon, Dec 28 (2h)
- [x] Read `dsa_notes.md` §1 Hashing (15m) *(done early, Dec 24, taught in chat)*
- [x] DSA: #1 Two Sum, #217 Contains Duplicate, #242 Valid Anagram (warm-ups, aim for 10 min each) *(3/3: #1 🟡 ~6 min Dec 24, re-solved Dec 28 in 6 min · #217 🟡 5 min · #242 🟡 11 min)*
- [x] HLD: `hld_notes.md` §1 How a request travels. Then close the notes and draw it from memory *(done Dec 28, 36 min: flow right, one-liners need a second pass; see `day1/RequestFlow.md`)*

### Tue, Dec 29 (2h)
- [ ] DSA: #49 Group Anagrams, #347 Top K Frequent Elements
- [ ] LLD: `lld_notes.md` §1–2 (what changes when you come from Go / JavaScript; spend most of your time on the ⚠️ Trap column: `==` vs `equals`, `Integer` caching, `null` from a map). Write + run `Hello.java` with a class, an interface, and a `List<>`.

### Wed, Dec 30 (2h)
- [ ] DSA: #238 Product of Array Except Self, #128 Longest Consecutive Sequence
- [ ] HLD: `hld_notes.md` §2 Numbers to know. Make flashcards for the latency table

### Thu, Dec 31 (2h)
- [ ] DSA: #36 Valid Sudoku, #169 Majority Element (also learn Boyer–Moore voting)
- [ ] LLD: `lld_notes.md` §3–4 (4 OOP pillars, interface vs abstract class, composition over inheritance). Type out the examples yourself

### Fri, Jan 1 (2h)
- [ ] Read `dsa_notes.md` §2 Prefix Sum (10m)
- [ ] DSA: #724 Find Pivot Index, #303 Range Sum Query, #560 Subarray Sum Equals K ⭐
- [ ] HLD: `hld_notes.md` §3 Estimation. Do the 2 practice estimates on paper

### Sat, Jan 2 (5h)
- [ ] Read `dsa_notes.md` §3 Two Pointers (15m)
- [ ] DSA block (2.5h): #125, #167, #26, #283, #88, #75, #523
- [ ] LLD block (2.5h): `lld_exercise.md`, the Library Management System, in Java. It must compile and run

### Sun, Jan 3 (5h)
- [ ] LeetCode Weekly Contest, 8:00 AM IST (90m). Upsolve 1 problem (30m)
- [ ] DSA: #15 3Sum, #11 Container With Most Water, #53 Maximum Subarray
- [ ] Stretch (only if you have energy): #42 Trapping Rain Water
- [ ] `test.md`, closed book (45m). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 1 done, review my tracker"**

### Job search this week (~1.5h, any day)
- [ ] Polish the resume. The numbers are already strong, so fix these:
  - Skills: write "Spring Boot" (two words). Add what your bullets already use but the list doesn't: TypeScript, Python (FastAPI), Valkey, ArangoDB, WebSocket. Drop Excel and Canva
  - Frameworks: put Node.js and Echo before Spring Boot. The first one listed gets the hardest questions, and no bullet shows Spring Boot yet (the Phase 2 project will)
  - Be ready to say how each percentage was measured, above all "improving user safety by 20%". If you can't, reword it to what you built
  - Be ready for one question each on gRPC, TDD and CI/CD: they're in Skills but not in any bullet
- [ ] Update Naukri + LinkedIn: headline "Backend Engineer, Java / Go / Node.js", open to work (recruiters only)
- [ ] List 15–20 people you could ask for a referral (college seniors, ex-colleagues, LinkedIn 2nd-degree at target companies)
