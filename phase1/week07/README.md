# Week 7 (Feb 8–14): Backtracking + 1-D DP · URL Shortener & Rate Limiter · Machine Coding #4 BookMyShow

**DSA:** backtracking (subsets, combinations, permutations, grid search) and 1-D dynamic programming
**HLD:** the 45-minute interview framework, used for real on two full designs: **URL Shortener** and **Rate Limiter**
**LLD:** **BookMyShow**: seat holds that expire, all-or-nothing booking, seat locking with many threads

Files: `dsa_notes.md` · `dsa_problems.md` · `hld_notes.md` · `lld_notes.md` · `lld_exercise.md` · `test.md`

This is a **lighter week** (14 problems), the last one before Buffer 1 (Feb 15–21).

> **Don't open the midterm paper files** (`phase1/week09/paper1_…` to `paper5_…`). Only the midterm `README.md` is for reading now.

---

## What's new this week

- **DSA has a new step 2.** For backtracking, say *what one decision is, when a path is finished, and what you undo*. For DP, say *the state in one sentence, the transition, the base case and the order* **before** you code. The table in `dsa_notes.md` §2 is exactly what an interviewer wants to hear.
- **HLD becomes full designs.** From now on every HLD session follows the 7 steps in `templates/hld_framework.md`. Sunday is your first **45-minute timed design, out loud** (Pastebin). If your Week 3/4/6 HLD feels rusty, `hld_notes.md` §2 has a one-screen refresher of the parts this week uses.
- **"SPOF?" on paper before every failure answer.** The SPOF part of the 4-part answer is the easiest to forget. Write the word down first.
- **LLD is one problem built over the week** (design Tue, core Thu, threads Sat, review Sun) instead of two rounds. That gives you a lighter week, and BookMyShow's concurrency is the part interviewers push hardest on.
- **No redo is scheduled.**
- Same rules as before: **compile and run before you send**, and "Solved" means checklist steps 1–3 happened **without me asking**.

### Before-you-code checklist (unprompted, every problem)
| # | Step | What it sounds like this week |
|---|---|---|
| 1 | Clarifying questions: **extremes + output** | "Can `nums` have duplicates? Can it be empty? Does the order of the output matter? Can a coin be used more than once? What do I return if the amount can't be made?" |
| 2 | Approach **and why it works** | Backtracking: "one decision = take or skip `nums[i]`; done when i == n; undo with `path.remove(path.size() - 1)`." DP: "`dp[i]` = the most money from houses 0..i; rob i or skip it; base `dp[0]`, `dp[1]`; loop up." |
| 3 | Complexity **with the number** | Subsets n = 10: 2¹⁰ × 10 ≈ 10⁴. Permutations n = 6: 720 × 6. Coin Change: amount 10⁴ × 12 coins ≈ 1.2×10⁵. LIS O(n²): 2,500² ≈ 6×10⁶ |
| 4 | Overflow | #322: "unreachable" = `amount + 1`, never `Integer.MAX_VALUE` (`Integer.MAX_VALUE + 1` goes negative). #70 fits in `int` up to n = 45; say why |
| 5 | Code that follows your approach | if one input fails, find the cause. Don't add an `if` for that input |
| 6 | Trace the smallest input | `[]`, one element, `amount = 0`, a string starting with `'0'` (#91), `[1,2,2]` (#90) |

---

### Mon, Feb 8 (2h)
- [ ] Read `dsa_notes.md` §1 Backtracking (25m)
- [ ] DSA: #78 Subsets ⭐, #46 Permutations ⭐
- [ ] HLD: `hld_notes.md` §1 The framework, used for real, + §2 Refresher (and open `templates/hld_framework.md` next to it)

### Tue, Feb 9 (2h)
- [ ] DSA: #39 Combination Sum ⭐, #90 Subsets II
- [ ] LLD: `lld_notes.md` §1 The shape of a booking problem, §2 Holds that expire, §3 All-or-nothing
- [ ] LLD: `lld_exercise.md` **Part A**: BookMyShow, **12-minute** design drill on paper. Send it to me

### Wed, Feb 10 (2h)
- [ ] DSA: #17 Letter Combinations ⭐, #79 Word Search ⭐
- [ ] HLD: `hld_notes.md` §3 **Design: URL Shortener**. Read it once, then close it and redo Steps 1–2 (requirements + estimates) from memory on paper

### Thu, Feb 11 (2h)
- [ ] Read `dsa_notes.md` §2 1-D DP (20m)
- [ ] DSA: #70 Climbing Stairs ⭐, #198 House Robber ⭐ (write the 4-question table before coding)
- [ ] LLD: `lld_exercise.md` **Part B**: code the core against a **60-minute timer**. It must compile and print the expected output

### Fri, Feb 12 (2h: 1h of work, then 1h to catch up anything left from Mon–Thu)
- [ ] DSA: #213 House Robber II
- [ ] HLD: `hld_notes.md` §4 **Design: Rate Limiter** (read; the practice questions are on Sunday)

### Sat, Feb 13 (5h)
- [ ] Read `dsa_notes.md` §3 Coin Change, LIS, Word Break, Decode Ways (20m)
- [ ] DSA block (2.5h): #322 Coin Change ⭐, #300 Longest Increasing Subsequence ⭐, #139 Word Break ⭐
- [ ] LLD block (2.5h): read `lld_notes.md` §4 Seat locking, §5 Many servers (30m). Then `lld_exercise.md` **Part C**: cancel + thread safety + `ConcurrencyDemo` (Runs 1–3 print the expected lines 10 times in a row)

### Sun, Feb 14 (5h)
- [ ] DSA: #91 Decode Ways, #131 Palindrome Partitioning
- [ ] Stretch, only if you have energy: #51 N-Queens (H)
- [ ] LLD: `lld_notes.md` §6 questions out loud, then `lld_exercise.md` **Part D** review questions in `bookmyshow/review.md`
- [ ] HLD: `hld_notes.md` §5 practice questions out loud, then the **45-minute Pastebin drill** (timer, paper, out loud). Send me your paper and the minutes each step took
- [ ] **Week 7 `test.md`**, closed book (45m). Self-grade
- [ ] Fill the Weekly Log row in `Prep_Tracker.xlsx` + copy `templates/weekly_review.md` → `review.md` here
- [ ] Tell Claude: **"Week 7 done, review my tracker"**

### Job search this week (~1.5h, any day)
- [ ] **Resume:** it was due in Week 2 (Sat Jan 9). If you still haven't sent it to me, it's overdue: do it first, before anything else in this list
- [ ] Update Naukri + LinkedIn (headline "Backend Engineer, Java / Go / Node.js", open to work, recruiters only). Refresh Naukri once a week
- [ ] Send 3–5 referral requests
- [ ] Apply to **5 practice-tier companies**. Log any interview questions you get
