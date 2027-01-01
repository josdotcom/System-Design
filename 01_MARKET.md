# The SDE Interview Market: Jan → May 2027 (forecast)

> **This is a forecast.** It's based on hiring trends visible as of Nov 2026, from interview reports and industry write-ups. It is not official company policy. Always read recent interview experiences (LeetCode Discuss, Glassdoor, Taro, Blind) for the specific company **2–3 weeks before** your interview there.

## 1. What's changed (and what it means for you)

| Trend | Evidence | What we do about it |
|---|---|---|
| **DSA is still the gate.** Online tests and the first 1–2 rounds are still LeetCode-style. Mediums dominate, and speed matters. Pure puzzle rounds carry a little less weight at the onsite. | Commentary across 2026 reports: FAANG still uses LeetCode, but its weight is decreasing | ~50% of Phase 1 is DSA. Patterns over volume. Timed practice + weekly contests |
| **AI-assisted coding rounds exist now.** Meta replaced one onsite coding round with an AI-enabled one (late 2025, expanding through 2026). Startups adopt this faster than Big Tech. The skill being tested is **checking AI output**, not prompting. | Multiple 2026 write-ups on Meta's CoderPad + AI round | A 15-minute drill every Sunday in Weeks 4–8 (`job_skills.md` §3): get AI-written code, find its bugs, write the edge-case tests. Full block in Phase 2 Week 20 |
| **Debugging / code-review rounds.** "Here's a 200-line codebase, fix it / extend it." | Loops are described as 5–7 rounds incl. debugging and AI-tool fluency | Machine coding builds double as practice. Phase 2 has reading-unfamiliar-code drills |
| **Machine coding / LLD is *the* filter at Indian unicorns.** Flipkart, Swiggy and others run a 90-min "build a working system" round, often first. Many candidates who cleared DSA get rejected here. | Candidate reports for Flipkart SDE-2 (2024–2026); Swiggy prep guides | LLD in Java from Week 1, 5 timed builds by the midterm. **This is your edge from 0–2 yrs exp.** |
| **HLD at SDE-2, lighter at SDE-1.** SDE-1 loops may skip HLD or ask basics. SDE-2 expects a full 45-min design. | Standard loop structures | HLD fundamentals in Phase 1, full classic designs in Phase 2 |
| **AI system design questions.** Mostly at AI-first startups and product teams: "design a RAG chatbot over docs", "add LLM features without blowing up costs". | Growing in AI-engineer loops | Phase 2 Week 19 |
| **Junior hiring is tighter. Behavioral and projects matter more.** There are fewer entry-level slots and more candidates per slot, and cheating concerns are pushing companies toward judgment-based rounds. | 2026 market reports | Referrals from Week 6, a STAR story bank, and a real Java project (Phase 2) |

### Re-check on Dec 31, 2026

The table above still holds. Flipkart reports from 2026 still describe a loop weighted toward LLD and machine coding (90 minutes of code, then about 30 minutes of explanation), and DSA is still the first gate. The sources are mostly prep guides and anonymous candidate posts, so read this as a direction, not as data. Three gaps were found and fixed:

| Gap | Evidence | Fix |
|---|---|---|
| **Spring Boot came too late** (Weeks 21–22) while applications go out now | 2-year Java backend postings ask for Spring Boot, Hibernate/JPA, REST, SQL and basic microservices | 60 minutes every Saturday in Weeks 4–8, on your own SecureAuth repo; SecureAuth goes on the resume as the Spring Boot project |
| **No SQL query practice** | a backend prep guide (BharatPe) reports SQL in backend coding rounds | 2–3 LeetCode Database problems a week in Weeks 4–8 |
| **The weekly AI-code drill was promised but never written** | some 2026 Amazon candidates report AI-assisted debugging in the online assessment; Meta's AI-enabled round continues; Google is reported to be piloting one | 15 minutes every Sunday in Weeks 4–8 |

## 2. Typical loops you'll face

**Indian product unicorn (Flipkart/Swiggy/Zomato/Razorpay/CRED), SDE-1/2**
OA (2–3 DSA) → **Machine coding (90–120 min)** → DSA (2 mediums) → LLD/HLD discussion → Hiring manager.

**Big Tech (Amazon/Google/Microsoft/Meta), SDE-1/2**
OA → Phone screen (DSA) → Onsite: 2–3 DSA, 1 design (LLD at SDE-1, HLD at SDE-2), behavioral (Amazon puts LPs in *every* round). Meta may include the AI-assisted round.

**AI-first startup**
Take-home or live build (AI tools often *allowed*) → system design (often with an LLM component) → founder/culture chat.

## 3. Your positioning

- **.NET + Angular background:** you've built real backend APIs, so lead with that in HLD answers ("in my current system we…"). Moving to Java won't cost you much: C# and Java are close cousins (see `phase1/week01/lld_notes.md`).
- **Why Java for LLD:** interviewers at Indian product companies expect it, and Spring Boot opens up most backend roles.
- **Why C++ for DSA:** it's fast and the STL is strong. This is fine everywhere. Don't switch.

## Sources (Nov 2026)
- [We analyzed 2,500 tech interviews in 2026 (DEV)](https://dev.to/prachub/we-analyzed-2500-tech-interviews-in-2026-here-is-exactly-what-faang-is-asking-now-4a7l)
- [AI-Assisted Coding Interviews (2026) guide](https://pawankjha.substack.com/p/ai-assisted-coding-interviews-a-complete)
- [Meta now lets you use AI in coding interviews (DEV)](https://dev.to/klement_gunndu/meta-now-lets-you-use-ai-in-coding-interviews-most-candidates-use-it-wrong-5156)
- [Think the technical interview is dead? Think again (LeadDev)](https://zephrcf.leaddev.com/hiring/think-the-technical-interview-is-dead-think-again)
- [Coding interviews in 2026 are harder than ever](https://brianjenney.substack.com/p/coding-interviews-in-2026-are-harder)
- [Flipkart interview process 2026 (TechPrep)](https://www.techprep.app/blog/flipkart-interview-process)
- [Swiggy interview process 2026 (TechPrep)](https://www.techprep.app/blog/swiggy-interview-process)
- [Flipkart SDE-2 experience (LeetCode Discuss)](https://leetcode.com/discuss/interview-experience/5470072/)

## Sources (Dec 31, 2026 re-check)
- [Flipkart SDE-2 Interview Experience, Jan 2026 (LeetCode Discuss)](https://leetcode.com/discuss/post/8455829/flipkart-sde-2-interview-experience-jan-o8ngx/)
- [Flipkart interview review (Glassdoor)](https://www.glassdoor.co.in/Interview/Flipkart-Interview-E300494-RVW95488008.htm)
- [Multiple SDE 2 Interview Experiences (LeetCode Discuss)](https://leetcode.com/discuss/interview-experience/5761804/Multiple-SDE-2-Interview-Experiences/)
- [Amazon SDE-2 Interview Experiences 2026 (Codementee)](https://codementee.io/blog/amazon-sde-2-interview-experiences-2026)
- [SDE 2 Interview Rounds, Explained](https://www.assistedvoice.com/sde-2-interviews)
- [BharatPe interview process and preparation (CureBugs)](https://curebugs.com/learn/bharatpe-interview-process-and-preparation)
- [Which Companies Allow AI in Coding Interviews, Nov 2026 (DEV)](https://dev.to/extrabrain/which-companies-allow-ai-in-coding-interviews-a-sourced-list-november-2026-432l)
- [Java Spring Boot developer, 2 years experience jobs (Indeed India)](https://in.indeed.com/q-java-spring-boot-developer-2-year-experience-jobs.html)
