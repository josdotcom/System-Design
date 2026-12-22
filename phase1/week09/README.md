# Week 9 (Mar 8–14, 2027): 🎯 MIDTERM

Five papers, one week. They cover everything in Weeks 1–8: DSA, machine coding (LLD), HLD and behavioral. The midterm tests one thing: **can you pass an SDE-1/SDE-2 loop at an Indian product company today?**

Files: `paper1_dsa1.md` · `paper2_dsa2.md` · `paper3_machine_coding.md` · `paper4_hld.md` · `paper5_behavioral.md`

> ### ⛔ Don't open a paper before its day
> Every paper is **unseen**: that's the whole test. Reading a problem the night before turns a 45-minute interview into a memory exercise, and the result stops telling you anything.
>
> **The best way to sit a paper: tell Claude "start midterm paper N".** I'll give you the problem, start the clock, and play the interviewer: you talk me through your questions, approach and complexity, just like a real round. This matters most for **DSA-1**, where the spoken explanation is part of the mark.
>
> If you sit a paper alone, open its file only when the timer starts, and open the answer key only after you've stopped writing.

---

## The papers

| # | Paper | Day | Time | What it is | Pass bar |
|---|---|---|---|---|---|
| 1 | DSA-1 | Mon, Mar 8 | 45 min | 2 unseen mediums, **explained out loud** | Both solved, optimal complexity, checklist steps 1–3 said without being asked |
| 2 | DSA-2 | Wed, Mar 10 | 60 min | 1 medium + 1 medium-hard | **1.5 / 2** |
| 4 | HLD | Fri, Mar 12 | 45 min | one design, using the framework from Week 7 | All 7 framework steps reached, incl. **2 deep dives** with numbers |
| 3 | Machine coding | Sat, Mar 13 | 90 min | an unseen problem, Java, design inside the timer | **Runs** with the expected output, extensible, patterns justified |
| 5 | Behavioral | Sun, Mar 14 | ~20 min | 5 questions, STAR answers | Each answer **under 2 minutes** with a clear result (a number if possible) |

(Paper numbers follow the syllabus; the days are ordered so the long machine-coding round lands on Saturday.)

### Rules for every paper
- **Closed book.** No notes, no LeetCode, no AI, no old code. You may use a blank page and (for paper 3) your IDE and the Java docs.
- **Real timer.** Start it when you read the problem. When it rings, **stop**, write down where you got to, then (optionally) finish without the timer. Only what you had at the bell counts for the mark; finishing afterwards is still worth doing for practice.
- **Java for everything**, DSA and machine coding. Same as always.
- **Same "Solved" rule as Weeks 3–8:** checklist steps 1–3 (questions, approach + why, complexity with the number) **without being asked**. In paper 1 those steps are part of the mark.
- **Grade honestly.** Each paper's file has a rubric inside the answer key. If something is borderline, mark it down, not up: a too-kind midterm hides the gaps the remedial weeks are meant to fix.

---

## Daily plan

Days without a paper are **light review only: no new topics.** Re-reading what you've already learned is fine; starting a new pattern three days before a paper isn't.

### Mon, Mar 8 (2h)
- [ ] **Paper 1: DSA-1** (45 min). Tell Claude "start midterm paper 1" (or open `paper1_dsa1.md` when the timer starts)
- [ ] Review it with the answer key / with me (15 min). Fill your row in the results table below
- [ ] Light review (1h): redo **two ⭐ problems you marked 🟡 or R** in earlier weeks, cold, 20 min each

### Tue, Mar 9 (2h)
- [ ] Light review: read the cheat sheets at the end of `week04/lld_notes.md`, `week05/lld_notes.md`, `week06/lld_notes.md` and `week07/lld_notes.md` (30m)
- [ ] Light review: one 45-minute HLD you've already done (URL Shortener or Rate Limiter from Week 7), out loud, with the framework (`templates/hld_framework.md`) next to you
- [ ] Light review: say your 4-part failure answer (failure → impact / SPOF → fix → how) for "the cache dies" and "the DB primary dies"

### Wed, Mar 10 (2h)
- [ ] **Paper 2: DSA-2** (60 min). Tell Claude "start midterm paper 2"
- [ ] Review it (20 min). Fill the results table
- [ ] Light review (40m): the "Which tool?" tables at the end of `week06/dsa_notes.md`, `week07/dsa_notes.md` and `week08/dsa_notes.md`

### Thu, Mar 11 (2h)
- [ ] Light review: `week08/behavioral_notes.md`. Write the **5 STAR stories** (one line each for S, T, A, R) and time each one out loud: under 2 minutes (1h)
- [ ] Light review: re-read `week08/hld_notes.md` (News Feed, Chat, Notifications) and the Week 7 framework section (1h)

### Fri, Mar 12 (2h)
- [ ] **Paper 4: HLD** (45 min). Tell Claude "start midterm paper 4" and I'll be the interviewer (I'll push on the deep dives)
- [ ] Review it against the rubric (30 min). Fill the results table
- [ ] Rest of the evening off. Tomorrow is the long one

### Sat, Mar 13 (5h)
- [ ] **Paper 3: Machine coding** (90 min). Tell Claude "start midterm paper 3", or open `paper3_machine_coding.md` and start the timer as you open it
- [ ] At 90 minutes: stop, write down what runs. Then finish it without the timer (up to 1h)
- [ ] Part 2 (the change request) + the review questions in the paper (45m)
- [ ] Send me the code, the output and your times. I'll grade it with the rubric

### Sun, Mar 14 (5h)
- [ ] **Paper 5: Behavioral** (~20 min). Tell Claude "start midterm paper 5"; I'll ask the 5 questions and time your answers
- [ ] Fill the results table and the **Weekly Log row for Week 9** in `Prep_Tracker.xlsx` (Test score column: the number of papers passed, e.g. 3/5)
- [ ] Tell Claude: **"Midterm done"**, with the results table. I'll write Weeks 10–11 from your results

### Job search this week (~1h, any day)
- [ ] Keep the practice-tier applications going (5 this week). After a **Pass**, the syllabus opens dream-tier applications from Week 10.

---

## How the result works

| Result | What it means | What happens next |
|---|---|---|
| **Pass** | all 5 papers at their pass bar | Start applying to **dream-tier** companies (FAANG, top unicorns). Phase 2 becomes "level up while interviewing"; Weeks 10–11 become a buffer (redo anything weak + an early start on the Java project) |
| **Partial** | 1 or more papers below the bar | Weeks 10–11 are **remedial weeks** built around the failed papers only. Then one re-sit of each failed paper (a new unseen problem) at the end of Week 11 |

### To be straight with you
The midterm covers Weeks 1–8, all of it, because real interviews do. Even with every week done on time, a **Partial is a normal, useful result**, not a failure of the course: it tells us exactly which two weeks of work matter most. The remedial weeks exist for this.

What *would* waste the midterm: peeking at the papers, stretching the timer, or grading generously. A clean "Partial: DSA-2 and machine coding below the bar" is worth far more than a fake Pass.

---

## Results table (fill in as you go)

| Paper | Date | Time used | Score / result | Pass? | What went wrong (1 line) |
|---|---|---|---|---|---|
| 1 DSA-1 | | / 45 min | Q1: · Q2: | | |
| 2 DSA-2 | | / 60 min | __ / 2 | | |
| 4 HLD | | / 45 min | __ / 14 | | |
| 3 Machine coding | | / 90 min | __ / 20 | | |
| 5 Behavioral | | | __ / 5 stories | | |
| **Overall** | | | **__ / 5 papers** | **Pass / Partial** | |
