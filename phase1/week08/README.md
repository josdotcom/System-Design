# Week 8 (Mar 8–14): 2-D DP + Chat, News Feed & Notifications + Machine Coding #5 (LRU Cache, Rate Limiter)

**DSA:** 2-D DP: grids, two strings (LCS, edit distance), knapsack (0/1 and unbounded), palindromes + **two mixed timed sets** (unseen problems, topic not given)
**HLD:** three full designs with the framework: **chat (WhatsApp)**, **news feed with photos**, **notification system**
**LLD:** **LRU cache** (Thu, 60 min) and **rate limiter** (Sat, 90 min), both thread-safe · **Behavioral:** your 5 STAR stories for the midterm

**Job skills:** SQL `LAG`, `LEAD` and running totals · Spring Boot testing + the interview question bank · AI-code drill #5

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `behavioral_notes.md` · `job_skills.md` · `test.md`

**This is the last teaching week before the midterm.** Next comes Buffer 2 (Mar 15–21), then the midterm from **Mon, Mar 22** (`phase1/week09/`).

---

## What's new this week

- **Job skills, last block** (`job_skills.md`, about 1 hour 45 minutes): one SQL problem on Mon and Wed, Spring Boot testing on Saturday (you add a real test to SecureAuth), and an AI-code drill on Sunday. §2.4 is the bank of 18 Spring Boot interview questions from Weeks 4–8: say **"quiz me on Spring Boot"** any time.

- **DP gets a second dimension.** Same four questions as Week 7 (state, transition, base case, order), but the state is now `dp[r][c]` or `dp[i][j]`. Say the state **in one English sentence** before writing any code. If you can't, you're not ready to code.
- **Mixed timed sets (Sat and Sun).** Two unseen problems, 60 minutes, no notes, and nobody tells you the topic. That's the midterm DSA format, so treat them as a rehearsal: full checklist out loud, timer running.
- **Behavioral starts.** The midterm has a behavioral paper: 5 stories, under 2 minutes each, each with a result. `behavioral_notes.md` teaches the STAR format; you write one story on most days (about 20 minutes each) and rehearse them on Sunday.
- **HLD: three real designs.** Each one follows the seven framework steps. The goal by Sunday: you can do any of them in 45 minutes on paper, which is exactly the midterm HLD paper.
- **LLD: small problems, graded on correctness under threads.** The LRU cache and the rate limiter have few classes. What's graded is O(1) operations, no off-by-one in eviction/refill, and a lock that covers the right thing.
- **Friday is short** (1 hour of work); use the second hour to catch up anything left from Mon–Thu.
- **Compile before you send.** Run `javac` + `java` yourself before saying "done".
- Same "Solved" rule: checklist steps 1–3 happen **without me asking**, or it's a Hint.

### Before-you-code checklist (unprompted, every problem)
| # | Step | What it sounds like this week |
|---|---|---|
| 1 | Clarifying questions: **extremes + output** | "Can the grid be 1 × 1? Can either string be empty? Can a number be 0 (#494)? What do I return if it's impossible: 0, -1, false?" |
| 2 | Approach **and why it works** | "`dp[i][j]` = LCS of the first `i` letters of `a` and the first `j` of `b`. If the last letters match they extend up-left; if not, one of them is unused, so take the max of up and left." |
| 3 | Complexity **with the number** | #1143: 1000 × 1000 = 10⁶ cells. #416: 200 numbers × target 10⁴ = 2×10⁶. #312: 300³ = 2.7×10⁷, fine |
| 4 | Overflow | #64: path sum ≤ 200 × 200 × 100 = 4×10⁶ → `int`. #518: the answer fits in `int`, but middle values of `dp` may not → `long long` / `unsigned long long` for the array |
| 5 | Code that follows your approach | if one input fails, find the cause. Don't add an `if` for that input |
| 6 | Trace the smallest input | a 1 × 1 grid, an empty string, a single number, the example's first row of the table |

---

### Mon, Mar 8 (2h)
- [ ] Read `dsa_notes.md` §1 Grid DP (15m)
- [ ] DSA: #62 Unique Paths ⭐, #64 Minimum Path Sum
- [ ] HLD: `hld_notes.md` intro + §1 Design a chat app. Then close the notes and redraw the diagram and the "Bharat offline" path from memory
- [ ] Behavioral: read `behavioral_notes.md` §1–§3 (15m)
- [ ] SQL (25m today): read `job_skills.md` §1 once (10m), then #180 Consecutive Numbers

### Tue, Mar 9 (2h)
- [ ] Read `dsa_notes.md` §2 Two strings, one table (15m)
- [ ] DSA: #1143 Longest Common Subsequence ⭐, #72 Edit Distance ⭐
- [ ] LLD: `lld_notes.md` §1 LRU cache, §2 Thread safety, §3 `LinkedHashMap`
- [ ] LLD: `lld_exercise.md` **Part A**: LRU cache, **12-minute** design drill on paper. Send it to me
- [ ] Behavioral: story **#1** (hardest bug / production issue), bullets in the §4 template (20m)

### Wed, Mar 10 (2h)
- [ ] Read `dsa_notes.md` §3 Knapsack (15m)
- [ ] DSA: #416 Partition Equal Subset Sum ⭐, #494 Target Sum
- [ ] HLD: `hld_notes.md` §2 Design a news feed with photos. Then explain the fan-out table and the upload flow out loud without the notes
- [ ] Behavioral: story **#2** (disagreement) (20m)
- [ ] SQL (15m): #1204 Last Person to Fit in the Bus

### Thu, Mar 11 (2h)
- [ ] DSA: #518 Coin Change II (and say out loud why the loops can't be swapped)
- [ ] LLD: `lld_exercise.md` **Part B**: code the LRU cache **against a 60-minute timer**. It must compile and print the expected demo output. Then step 2 (thread safety + `ConcurrencyDemo`) and the 4 follow-up questions in `lru/review.md`
- [ ] Behavioral: story **#3** (tight deadline / ownership) (20m)

### Fri, Mar 12 (2h: 1h of work, then 1h to catch up anything left from Mon–Thu)
- [ ] Read `dsa_notes.md` §4 Palindromes (10m)
- [ ] DSA: #5 Longest Palindromic Substring ⭐
- [ ] HLD: `hld_notes.md` §3 Notification system, steps 1–4 (requirements → data model). Just read; the rest is on Sunday
- [ ] Behavioral: `behavioral_notes.md` §6 "How do you use AI tools in your work?" Fill in the template, say it once against a 90-second timer, send me the bullets (20m)

### Sat, Mar 13 (5h)
- [ ] Read `dsa_notes.md` §5 States per step, §6 Saving space (15m)
- [ ] DSA block (2.5h): #647 Palindromic Substrings, #221 Maximal Square, #97 Interleaving String. Then **Mixed set A** (60 minutes, no notes, both together): #438, #103. Write down your time for each
- [ ] LLD block (2.5h): read `lld_notes.md` §4 Rate limiters in code, §5 Many keys, many threads (20m). Then `lld_exercise.md` **Part C**: rate limiter, **a full 90-minute round**, design included. Note what runs at 90 min, then finish. It must compile and print the expected demo output
- [ ] Behavioral: story **#4** (a mistake / failure) (20m)
- [ ] Spring Boot (60m): `job_skills.md` §2 Tests, running it, question bank (30m read), then the §2.5 task (30m): one real unit test pushed to SecureAuth with a green CI run

### Sun, Mar 14 (5h)
- [ ] DSA: #309 Best Time to Buy and Sell Stock with Cooldown
- [ ] **Mixed set B** (60 minutes, no notes): #394, #1091
- [ ] Stretch, only if you have energy: #312 Burst Balloons (H) (`dsa_notes.md` §7)
- [ ] LLD: `lld_exercise.md` **Part D** (fixed window, `ConcurrencyDemo`) + review questions in `ratelimiter/review.md`
- [ ] HLD: finish `hld_notes.md` §3 (steps 5–7), then §4 and the §5 practice questions out loud (use the 4-part failure answer on Q8)
- [ ] Behavioral: story **#5** (learning fast / proudest work). Then rehearse **all five** out loud with a 2-minute timer (`behavioral_notes.md` §5), plus the §6 AI answer once (90 seconds)
- [ ] AI-code drill #5 (15m): `job_skills.md` §3 (a database report method). Send me your list, then the rewritten method
- [ ] **Week 8 `test.md`**, closed book (45m), then Part D: job skills (10m, scored separately). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] **Midterm on Mar 22 (after Buffer 2):** read `phase1/week09/README.md` (the rules and the timetable **only**, not the papers)
- [ ] Tell Claude: **"Week 8 done, review my tracker"**

### Job search this week (~1.5h, any day)
- [ ] **Resume:** it was due in Week 2 (Sat Dec 26). If you still haven't sent it to me, it's overdue: do it first, before anything else in this list
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / .NET", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get
