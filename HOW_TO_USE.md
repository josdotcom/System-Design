# How to Use This Course (with Claude as Your Tutor)

This repo is a 26-week interview-prep course (DSA, HLD, LLD/machine coding, behavioral). It was built and run **with Claude as a personal tutor**: Claude writes each week, sets the problems, gives hints, reviews code like an interviewer and keeps the tracker up to date.

You can use it the same way. This page explains how to get started, and gives you **prompts you can paste into your own Claude** (Claude Code or claude.ai) so it can set everything up for you.

---

## 1. What you get, and what you don't

**In the repo:**
| Path | What it is |
|---|---|
| `00_SYLLABUS.md` | the 26-week plan: topics per week, midterm and final formats, pass bars |
| `01_MARKET.md` | why the syllabus looks the way it does (what SDE interviews ask today) |
| `phase1/week01` … `week08` | the 8 teaching weeks of Phase 1: daily checklist, notes, problems, exercise, test |
| `phase1/week09` | the **midterm**: 5 papers (don't open them until their day, see §6) |
| `templates/` | the HLD interview framework, a weekly review template, a C++ starter |
| `pdf/` | a PDF of every file, for offline reading |

**Not in the repo:**
- **Phase 2 (weeks 10–26).** It's written one week at a time, based on how the previous weeks went. Your Claude can write it for you from `00_SYLLABUS.md`, in the same format (§5).
- **A progress tracker.** The original was a personal Excel file. Your Claude can build you one in a minute (§3).
- **Personal logs and answers.** They're kept out on purpose.

**The dates in the files belong to the original learner** (Week 1 started Nov 9, 2026, then the plan was re-dated). Ignore them, or ask your Claude to re-date everything to your own start (§3).

---

## 2. Before you start

- **Time:** the plan assumes **~20 hours/week**: about 2 h on weekdays, 5 h on Saturday and Sunday. If you have less, say so in the setup prompt and Claude will stretch the plan. Don't silently skip things.
- **Languages:** DSA in **C++**, LLD in **Java**. You can switch (e.g. DSA in Java or Python) — say so in the setup prompt.
- **Tools:** a LeetCode account, a C++ compiler (g++) and a JDK (21+) with an IDE.
- **Level:** written for engineers with 0–2 years of experience, starting from **zero in system design**.

---

## 3. Setup: paste this into your Claude

If you use **Claude Code**, clone the repo and open Claude Code in that folder:
```
git clone https://github.com/josdotcom/System-Design.git
cd System-Design
claude
```
If you use **claude.ai**, create a Project and upload `00_SYLLABUS.md`, `templates/` and the week folder you're working on.

Then paste this (fill in the brackets):

```text
I want to follow the 26-week interview-prep course in this repo, with you as my tutor.
Read README.md, HOW_TO_USE.md and 00_SYLLABUS.md first.

About me:
- Experience: [e.g. 1 year, backend .NET]
- Target roles: [e.g. SDE-1/SDE-2 at product companies]
- Hours per week: [e.g. 15] — weekdays [x h], weekends [y h]
- Languages: DSA in [C++], LLD in [Java]
- Start date (a Monday): [YYYY-MM-DD]
- Dates I can't study: [e.g. a holiday month]
- What I already know well / not at all: [...]

Please:
1. Make a timetable from my start date: Weeks 1–8, the midterm (Week 9), Phase 2, the final.
   Add a buffer week before the midterm, and skip my unavailable dates.
2. Re-date the week READMEs and 00_SYLLABUS.md to my timetable.
3. Create a progress tracker (an Excel file, or a TRACKER.md if you can't make Excel) with:
   a weekly log (hours, problems solved alone / attempted, test score, biggest weakness),
   every problem of each week (status: Solved / Hint / Solution, time, re-solve date),
   and a checklist row for each day's tasks.
4. Remember the tutoring rules in HOW_TO_USE.md §4 for every session.
Then tell me exactly what to do on my first day.
```

---

## 4. The tutoring rules (tell your Claude to follow these)

These are what made the course work. Paste them into your Claude's memory / project instructions:

```text
Tutoring rules for this course:
- Hints only, never full solutions, while I'm solving a problem. Give the smallest nudge:
  a small input to trace by hand, or one question. If I say a question is unclear, rephrase it more concretely; don't answer it.
- Time-box: Easy 15 min, Medium 25 min, Hard 40 min. At 20 min stuck → one hint. At 40 min → explain, I code it,
  and schedule a re-solve from scratch 2 days later.
- "Solved" only counts if I did checklist steps 1–3 WITHOUT being asked: (1) clarifying questions (edge cases + output),
  (2) the approach AND why it works, (3) the complexity with a real number. Otherwise it's "Hint".
- Review every solution like an interviewer: verdict → ask for time + space complexity if I skipped them →
  code review (naming, redundant work) → at most ONE short follow-up question. Don't chain boundary questions.
- LLD exercises must compile and run before I say "done". The design goes inside the timer (90-min rounds).
- HLD: explain from first principles; every "what if X fails?" answer has 4 parts: failure → impact (is it a SPOF?) → fix → how.
- Exercises and tests only ask about things already taught. Anything ahead of the syllabus is labelled "preview, optional".
- When I assign a task, show only what's due that day, but describe it fully (what to build, what's required).
- Accountability: dates are fixed. Start every session with today's date, what's due and what's overdue.
  Overdue work comes first. A missed day is caught up inside the same week, never pushed to a "backlog".
  Be direct and firm, but respectful.
- After each session, when I say "update what we did today": log it in the tracker and in phase1/weekNN/session_log.md.
```

---

## 5. A normal week

| When | What you do | What to say to Claude |
|---|---|---|
| Each study day | Open `phase1/weekNN/README.md`, do that day's list in order | `"start"` (Claude says what's due) · paste your solution for review · `"hint"` when stuck |
| Each problem | Say steps 1–3 out loud **before** coding. Write the time and status down | `"review this: <code>"` |
| HLD sessions | Read the section, then answer the practice questions **out loud** (type them) | `"quiz me on hld §3"` |
| LLD exercises | Code it, compile, run, compare with the expected output | `"review my <exercise> part B"` + code + output |
| End of day | — | `"update what we did today"` |
| Sunday | `test.md` closed book (45 min), self-grade, fill the weekly log | `"Week N done, review my tracker"` |

When you say **"Week N done"**, Claude reads your tracker and review, and writes or adjusts the next week around your weak spots. For Phase 2 (weeks 10+), ask:

```text
Week N is done. Generate Week N+1 in phase1/ (or phase2/) using the same format as the earlier weeks
(README daily checklist, dsa_notes, dsa_problems, hld_notes, lld_notes, lld_exercise, test with a hidden answer key),
following 00_SYLLABUS.md for its topics and adapting to my weak spots in the tracker.
Every LLD demo output must come from code you actually compiled and ran.
```

---

## 6. The midterm (Week 9) and the final

The midterm has 5 papers: DSA-1 (spoken), DSA-2, machine coding (90 min), HLD (45 min), behavioral. Pass bars are in `00_SYLLABUS.md` and `phase1/week09/README.md`.

**Don't open the paper files early.** On the day, say:
```text
start midterm paper 1
```
and Claude presents the paper and plays the interviewer. Grade honestly: a clear "Partial" tells you what to fix in the two remedial weeks that follow, while a too-kind Pass hides it.

If you've already seen the papers (they're in a public repo), ask Claude to **write you fresh, unseen papers** in the same format before your Week 9.

---

## 7. Tips from running it

- **Don't let a backlog form.** The most common failure is falling 1–2 weeks behind, carrying a growing "backlog", and never catching up. Catch up inside the same week. If life gets in the way for longer, re-plan the dates with Claude instead of piling up.
- **Track real hours.** If you're getting 10 hours a week instead of 20, tell Claude and resize the plan.
- **Re-solve, don't re-read.** A problem you needed a hint for isn't done until you've solved it cold a few days later.
- **Start the job search in Week 1** (resume, LinkedIn/Naukri, referral list), not after the course. It takes months.
- **Say it out loud.** Interviews grade how you explain. Typing your reasoning to Claude before you code is the practice.

---

## 8. Building the PDFs yourself (optional)

The PDFs in `pdf/` are up to date. If you change the markdown and want new PDFs, ask your Claude to convert them (any markdown-to-PDF tool that renders Mermaid diagrams works). On GitHub the `.md` files render directly, diagrams included.
