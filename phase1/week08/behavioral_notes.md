# Week 8 Behavioral Notes: STAR Stories (for the midterm's behavioral paper)

Every loop has at least one round, or 10 minutes at the end of a technical round, with questions like "Tell me about a time you…". At Amazon it's a full round per interviewer. In India, hiring managers use it to decide between two candidates with similar coding scores, and to decide **SDE-1 vs SDE-2**.

The midterm's behavioral paper asks for **5 stories, each under 2 minutes, each with a clear result**. This file teaches the format and gives you the 5 prompts. You write the stories this week, from your own work, and rehearse them out loud with a timer.

---

## 1. STAR: the shape of every answer

| Letter | What | How long | Sounds like |
|---|---|---|---|
| **S**ituation | where, when, what was going on: just enough to follow | 15–20 s | "Last year our team owned the order-export API used by about 40 client companies." |
| **T**ask | **your** job in it: the problem you had to solve | 10–15 s | "I was on call when exports started timing out for the biggest client." |
| **A**ction | what **you** did, step by step: the longest part | 50–60 s | "First I … then I … I chose X over Y because …" |
| **R**esult | what changed, with a **number** if possible, and what you learned | 15–20 s | "Export time went from 90 s to 6 s and the timeouts stopped. Since then I …" |

Total: **about 1.5–2 minutes**. Longer than 2 minutes and the interviewer stops listening; shorter than 1 minute and it sounds like you didn't do much.

### The four rules that decide the score
1. **"I", not "we".** The interviewer is hiring you, not your team. "We fixed it" tells them nothing. Say what **you** did, and give the team credit in one short phrase ("with help from the DBA, I …").
2. **Actions are most of the answer.** Situation and Task are the setup. Don't spend a minute on the company's history.
3. **End with a result, ideally a number.** Time saved, errors reduced, users affected, money, tickets closed, days early. If there's no number, give a concrete outcome ("the client renewed", "the process became the team standard").
4. **Say what you learned or changed.** Especially in failure stories. "Since then I always …" is the sentence that turns a mistake into a strength.

### What a weak answer sounds like, and the fix
| Weak | Why | Fix |
|---|---|---|
| "We had a lot of issues with the API, so the team worked hard and we fixed them." | no "I", no specifics, no result | one specific issue, your steps, the number afterwards |
| 4 minutes on the architecture of the project | too long, too much S | 20 s of setup, then straight to what you did |
| "It was a success." | no result anyone can check | "p95 latency went from 2 s to 300 ms" |
| a failure story that blames someone else | sounds like you'll blame your next team too | own your part, say what you changed |
| a story that's really about a tool ("I used Redis") | the interviewer asked about you | the tool is part of the Action; the story is your decision and its result |

---

## 2. A worked example (generic: build your own, don't copy this one)

**Prompt:** "Tell me about a difficult bug or production issue you fixed."

> **S:** "In my team we maintain a .NET backend that generates monthly invoices for business customers. One morning support reported that some customers had received their invoice twice."
> **T:** "I was asked to find the cause and stop it before the next billing run, which was three days later."
> **A:** "First I checked the logs for the duplicated invoices and saw that each pair had been created about 30 seconds apart. That pointed to a retry. I found that the job calling our invoice API had a 30-second timeout, but on large customers the API took longer, so the caller retried while the first request was still running, and both finished. I had two options: raise the timeout, or make the endpoint safe to retry. A bigger timeout would only hide it, so I added an idempotency key: the caller sends one key per customer per month, and the API stores it with a unique constraint, so a retry returns the first invoice instead of creating a new one. I wrote a test that sends the same request twice in parallel, and I also added an alert on the API's p95 latency."
> **R:** "The next billing run had zero duplicates, and support stopped getting those tickets. I also wrote a short note for the team on making POST endpoints retry-safe, and we used the same pattern on two other endpoints."

About 1 minute 40 seconds out loud. Notice: one specific problem, every step is "I", one decision with a reason ("a bigger timeout would only hide it"), a result you can check, and something that spread to the team.

**Use your real work.** You know your projects (APIs, Angular screens, SQL queries, production issues, AI-assisted coding at work). A small, true story told well beats a big story you can't answer follow-up questions about, and interviewers always ask follow-ups: "Why did you choose that?", "What would you do differently?", "How did you measure it?".

---

## 3. The 5 prompts the midterm draws from

Write one story for each. You may reuse one project for two stories, but not the same events.

| # | Prompt | What they're really checking | Story ideas |
|---|---|---|---|
| 1 | "Tell me about the hardest bug or production issue you fixed." | how you debug: evidence, hypotheses, not guessing | a slow query, a duplicate/missing record, a memory leak, a bug only in production |
| 2 | "Tell me about a disagreement with a teammate or your lead." | you disagree with data, respectfully, and commit to the decision | a design choice, a code review comment, an estimate, a process |
| 3 | "Tell me about a time you had a tight deadline, or took ownership of something nobody owned." | prioritising, cutting scope sensibly, raising risks early | a release, a client demo, an outage nobody was handling, flaky tests nobody fixed |
| 4 | "Tell me about a mistake you made or something that failed." | honesty, ownership, what you changed afterwards | a bug you shipped, a wrong estimate, a misunderstanding of requirements |
| 5 | "Tell me about a time you learned something new quickly, or the work you're proudest of." | learning speed, impact | a new framework/language in days, a feature that saved time or money |

**Two traps for #2 (disagreement):** don't pick a story where you were simply right and the other person was foolish, and don't pick one with no resolution. The best ending: "we agreed on X because of the data", or "I disagreed, explained why, the lead chose Y, I committed to Y, and here's what happened".

**One trap for #4 (failure):** don't pick a fake failure ("I work too hard"). Pick a real, moderate one (not one that hurt a customer badly unless you fixed it well), and spend most of the time on what you did about it.

---

## 4. Template: fill one in per story

```
Prompt #: ___
One-line title (for your own memory): ______________________

S (1–2 sentences): ______________________________________________
T (1 sentence, "I was asked to / I had to"): ______________________
A (3–5 bullets, each starting with "I"):
  - I ___________________________________________________________
  - I ___________________________________________________________ (a decision + why)
  - I ___________________________________________________________
R (a number or a concrete outcome): ________________________________
Learned / changed since: _____________________________________________

Likely follow-ups and my one-line answers:
  - Why did you choose ___?  ___________________________________________
  - What would you do differently? ______________________________________
```

Write them as bullets, **not** full scripts. Memorised scripts sound memorised. Bullets keep it natural.

---

## 5. How to rehearse

1. Read your bullets once, then put them away.
2. Start a **2-minute** timer, say the story out loud (record it on your phone if you can).
3. Listen back and check the list below. Fix the bullets, not a script.
4. Do each story **3 times** on different days. By the third time it should be 1.5–2 minutes without looking.

### Self-check after each recording
- [ ] Under 2 minutes, over 1 minute
- [ ] Situation + Task under ~35 seconds together
- [ ] Every action sentence starts with "I" (count the "we"s; more than 2 is too many)
- [ ] At least one decision with a "because"
- [ ] A result I could prove (a number, or something someone else can confirm)
- [ ] What I learned or changed
- [ ] No blaming, no company secrets, no customer names

### Also have ready (not graded at the midterm, but asked everywhere)
- **"Tell me about yourself"** (60–90 s): current role and stack → one or two things you've built or fixed, with a number → what you're looking for and why ("I want to work on Java backend systems at scale").
- **"Why are you looking to move?"**: positive and forward-looking ("I want to grow in X"), never complaining about your current employer.

---

## 6. "How do you use AI tools in your work?"

Interviewers now ask this in most loops, often right after "Tell me about yourself". It is not graded at the midterm, but prepare it like a sixth story.

**What they're really checking:** that you stay the engineer. They want to hear that you use the tools, that you check what they produce, and that you can still do the work without them. Both extremes fail: "I don't use AI" sounds out of date, and "AI writes my code" sounds like you can't.

### The 4 parts (about 90 seconds in total)

| Part | What to say | Time |
|---|---|---|
| 1. Where I use it | 2–3 concrete tasks from your real work | ~20 s |
| 2. Where I don't | 1–2 limits, each with a reason | ~15 s |
| 3. How I check it | the steps you do every time before the code is yours | ~20 s |
| 4. One true story | a time the AI output was wrong and you caught it: what it was, how you caught it, what you did | ~35 s |

Part 4 is a small STAR story, so the §1 rules apply: "I", one decision with a reason, a result.

### A worked example (generic: build your own, don't copy this one)

> **Where:** "I use an AI assistant daily for three things: the first draft of repetitive code like DTOs and mappers, unit-test cases for a method I've already written, and getting a quick summary of a module I haven't seen before."
> **Where not:** "I don't let it decide a design, and I don't paste customer data or secrets into it. For security code such as login or payments I write the logic myself and use it only to review."
> **How I check:** "Whatever it gives me, I read every line before it goes into my branch. I run the existing tests, add tests for the edges like empty input and the last page, and if I can't explain a line in code review, I don't commit it."
> **Story:** "Last month I asked it for a paging helper for a report screen. The code looked clean, but when I tested the last page it threw an exception, and page 1 skipped the first ten rows, because it treated the page number as starting from 0. I fixed the index, added tests for the first page, the last page and a page past the end, and now I always test those three cases on any paging code."

About 1 minute 20 seconds out loud. Notice that the story is small and that it names the exact bug, how it was caught and what changed afterwards.

### Where your material comes from

- **Your job:** you already use AI-assisted coding at work. Pick tasks you really did.
- **The Sunday drills:** by this week you have done AI-code drills #1–#4 (`job_skills.md` §3 in Weeks 4–7). The checking steps you used there are your part 3. If you have no work story for part 4 yet, be honest about the source: "When I practise reviewing AI-written code, the most common problem I find is …".

### Template

```
1. Where I use it (2–3 real tasks):
   - ___________________________________________________________
   - ___________________________________________________________
2. Where I don't, and why (1–2):
   - ___________________________________________________________
3. How I check it (the steps I do every time):
   - ___________________________________________________________
   - ___________________________________________________________
4. One true story:
   What I asked for: ____________________________________________
   What was wrong:   ____________________________________________
   How I caught it:  ____________________________________________
   What I did / what I do differently now: ______________________

Likely follow-ups and my one-line answers:
  - Which tools do you use? ___________________________________________
  - Has it made you faster? At what? ___________________________________
  - What would you do if the tool were not available? ____________________
  - Would you trust it to write code you don't understand? _______________
```

### Rules

- **Only true things.** Follow-ups come fast ("show me the prompt", "what was the bug exactly?"), and an invented story falls apart on the second question.
- **Name the checking steps.** "I review it carefully" says nothing. "I read every line, run the tests and add edge cases" is an answer.
- **Follow your company's rules and say so.** If your employer limits which tools or what code you may share, mention it. It shows judgement.
- **No company secrets**, same as every other story.

### Task (20 minutes, Friday)

Fill in the template as bullets, then say it once out loud against a **90-second** timer. Send me the bullets. On Sunday, rehearse it once together with the five stories.
