# HLD Interview Framework (45 minutes)

Use this exact skeleton for every design from Week 7 onward. Before that, just read it so the steps feel familiar.

| Step | Time | What you do | What the interviewer is checking |
|---|---|---|---|
| 1. Requirements | 5 min | **Functional:** 3–5 core features, then explicitly park the rest ("out of scope: …"). **Non-functional:** scale (DAU), latency, availability vs consistency, durability | Do you clarify before building? |
| 2. Estimates | 3–5 min | QPS (avg + peak), storage per year, bandwidth. Round aggressively | Can you size the problem? |
| 3. API | 5 min | 3–5 endpoints: `POST /urls {longUrl} → {shortUrl}`. Mention pagination and idempotency keys | Clean contracts |
| 4. Data model | 5 min | Entities, key fields, **access patterns**, then pick SQL/NoSQL *because of* those patterns | Justified storage choice |
| 5. High-level diagram | 10 min | Client → LB → services → cache → DB / queue / blob store. Walk through 1 write path and 1 read path | Can you assemble the parts? |
| 6. Deep dives | 10–15 min | Pick 2 bottlenecks: hot keys, fan-out, consistency, failure of X, scaling the DB | Depth and trade-offs (this is where SDE-2 is decided) |
| 7. Wrap-up | 2 min | Monitoring/alerts, what you'd do next, trade-offs you made | Maturity |

## Phrases that score
- "The read:write ratio is about 100:1, so I'll optimize for reads with a cache."
- "I'm choosing availability over consistency here because a stale like-count is harmless."
- "This is a single point of failure, so I'll add a replica and failover."
- "If I had more time I'd look at X, but for now Y is good enough because Z."

## Numbers to have memorized
- 1 day ≈ **86,400 s ≈ 10^5 s**. 1M requests/day ≈ **12 QPS**. 100M/day ≈ **1,200 QPS**.
- Peak ≈ **2–3× average**.
- One app server: roughly **1k–10k simple req/s**. One Postgres primary: roughly **few k–10k writes/s** (simple rows). Redis: roughly **100k ops/s**.
- See `phase1/week01/hld_notes.md` for the latency table.
