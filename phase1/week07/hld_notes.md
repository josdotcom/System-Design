# Week 7 HLD Notes: The Interview Framework + Design a URL Shortener + Design a Rate Limiter

Weeks 1–6 gave you parts: load balancers, caches, databases, sharding, queues, idempotency. This week you **assemble them into a full design, in 45 minutes, out loud**. That's what an HLD round is.

The two designs this week are the classic "first" interview questions. Both are small enough to finish in 45 minutes, and both reuse almost everything you've learnt.

> **If Week 3 (caching), Week 4 §3–§4 (replication, sharding) or Week 6 (Kafka) feels rusty:** §2 below has a one-screen refresher of exactly what this week uses. It's enough to follow the designs. Read the full notes later.

---

## 1. The framework, used for real

The full table is in `templates/hld_framework.md`. Open it next to this file. Here's how to *drive* it in the room.

| Minute | Step | What you actually say / draw |
|---|---|---|
| 0–5 | **Requirements** | "Let me make sure I understand what we're building." 3–5 functional features, then **"out of scope: …"** out loud. Then non-functional: how many users, read-heavy or write-heavy, latency, what matters more when things break (available or consistent?) |
| 5–10 | **Estimates** | QPS (average and peak), storage for a few years. Round hard: 1 day ≈ 10⁵ s. Write the numbers on the board; you'll use them later to justify choices |
| 10–15 | **API** | 3–5 endpoints with inputs and outputs. One line each |
| 15–20 | **Data model** | Tables / keys, and **the access pattern** ("we always look up by short code"). Then the database choice, *because of* that pattern |
| 20–30 | **Diagram** | Boxes left to right: client → load balancer → service → cache → database (+ queue). Walk **one write and one read** through it |
| 30–42 | **Deep dives** | Pick 2 real problems and solve them properly. Often the interviewer picks. Use the **4-part failure answer** (failure → impact / SPOF → fix → how) for every "what if X fails?" |
| 42–45 | **Wrap-up** | Monitoring, the trade-offs you made, what you'd do next |

### Rules that make the difference
1. **Never start drawing before the requirements.** "Design X" is vague on purpose. Asking is part of the score.
2. **Say your numbers out loud, then use them.** "12k reads per second at peak; one Redis node does ~100k, so one cache node plus a replica is enough." An estimate you never use is wasted time.
3. **Simple first, then scale.** First draw one server and one DB that works. Then ask "what breaks at our numbers?" and fix that. Don't open with 14 boxes.
4. **Name the trade-off every time you pick.** "I'm choosing X over Y because Z; the cost is W."
5. **If you're stuck, go back to the access pattern.** "What do we read, by what key, how often?" decides the database, the cache and the shard key.

### The 4-part failure answer (reminder from Weeks 2–6)
Every "what happens if X dies?":
1. **Failure:** what exactly fails.
2. **Impact:** what users see; is it a **single point of failure (SPOF)**?
3. **Fix:** what you add (a replica, a second instance, a fallback).
4. **How:** how the fix actually kicks in (health check, failover, retry, timeout).

You've skipped step 2 ("is it a SPOF?") several times in earlier weeks. This week, write "SPOF?" on your paper before every failure answer.

---

## 2. Refresher: the parts this week uses

**Cache-aside (Week 3 §2).** Read: look in the cache → on a miss, read the DB and put the value in the cache with a TTL. Write: write the DB, then **delete** the cache entry. Redis keeps it in memory, ~0.5 ms per call inside a data centre, roughly 100k operations/s per node.

**Redis `INCR` (Week 3 §5).** Redis runs commands one at a time, so `INCR key` from 10 app servers never loses a count. `EXPIRE key 60` deletes the key after 60 s. A short **Lua script** runs several commands as one atomic step.

**Replication (Week 4 §3).** A primary takes writes; replicas copy it and serve reads. If the primary dies, a replica is promoted (failover). Replicas lag a little, so a read right after a write may be stale.

**Sharding (Week 4 §4).** Split the data across several databases by a **shard key** (e.g. `hash(key) % N`, or consistent hashing from Week 5). A lookup by the shard key goes to one shard; a query by anything else has to ask all of them.

**Kafka (Week 6 §3).** An append-only log. Producers write events; consumer groups read them later at their own pace. Use it when work can happen **after** the response ("count this click later").

---

## 3. Design: URL Shortener (like bit.ly / tinyurl)

### Step 1: Requirements
**Functional:**
1. Given a long URL, return a short one: `https://sho.rt/aZ3kQ9b`.
2. Opening the short URL redirects to the long one.
3. Optional custom alias (`sho.rt/my-sale`) and an optional expiry date.
4. Click count per link (simple analytics).

**Out of scope (say it):** user accounts and login, editing a link after creation, spam/malware checks, a dashboard UI.

**Non-functional:**
- **100 M new links per day**, **read:write ≈ 10:1** (people click far more than they create).
- Redirect latency: **< 50 ms**. It's in the path of every click.
- **Highly available** for redirects. A broken short link is very visible; a click count that's a few seconds late is not. So: availability over strong consistency for reads and analytics.
- A short code, once given out, must **never** point to a different URL (uniqueness is a hard rule).

### Step 2: Estimates
| What | Calculation | Result |
|---|---|---|
| Writes/s | 100 M / 10⁵ s | **~1,000/s** avg, ~3,000/s peak |
| Reads/s | 10 × writes | **~10,000/s** avg, ~30,000/s peak |
| Links in 10 years | 100 M × 365 × 10 | **~3.65 × 10¹¹** |
| Storage | 3.65 × 10¹¹ × ~500 bytes (URL + code + dates) | **~180 TB** |
| Code length | base62 (a–z, A–Z, 0–9): 62⁶ ≈ 5.7 × 10¹⁰ (too few), 62⁷ ≈ **3.5 × 10¹²** | **7 characters** |

What the numbers tell you: 180 TB doesn't fit in one database → **sharding**. 30k reads/s with a tiny value per key → a **cache** will take most of it. 3k writes/s is modest.

### Step 3: API
```
POST /v1/urls            { longUrl, customAlias?, expiresAt? }   → 201 { shortUrl, code }
GET  /{code}                                                       → 302 Location: <longUrl>   (404 if unknown/expired)
GET  /v1/urls/{code}/stats                                         → 200 { clicks }
```
**301 or 302?** A **301 (permanent)** lets the browser cache the redirect, so repeat clicks never reach you: less load, but **you can't count them**. A **302 (temporary)** sends every click through you: more load, accurate analytics. Since analytics is a requirement, say **302**, and name the trade-off.

### Step 4: Data model
```
urls:  code (PK, 7 chars) | long_url | created_at | expires_at | (owner, if accounts existed)
```
**Access pattern:** almost every request is "**given a code, get the long URL**", a single-key lookup. No joins, no range queries.
→ A **key-value / wide-column store** (DynamoDB, Cassandra) fits naturally and shards by key on its own. A **sharded SQL** database with `code` as the shard key also works. Either is a fine answer **if you say why**: "the only query is by code, so the shard key is the code and every lookup hits one shard."

### Step 5: High-level diagram
```mermaid
flowchart TD
    C[Client / browser] --> LB[Load balancer]
    LB --> S1[URL service 1]
    LB --> S2[URL service 2]
    S1 --> R[(Redis cache: code → longUrl)]
    S2 --> R
    S1 --> DB[(URL store, sharded by code)]
    S2 --> DB
    S1 -. click events .-> K[Kafka topic: clicks]
    S2 -. click events .-> K
    K --> A[Analytics consumer] --> AS[(Click counts)]
    S1 --> IDS[ID range service]
    S2 --> IDS
```
**Write path:** `POST /v1/urls` → service takes the next id from its range → turns it into a 7-char base62 code → writes `(code, longUrl)` to the store → returns the short URL.
**Read path:** `GET /aZ3kQ9b` → service checks Redis → hit: 302 immediately (~1 ms) → miss: read the store, put the result in Redis with a TTL, 302 → publish a "clicked" event to Kafka **without waiting** for analytics.

The service is **stateless** (Week 2), so you add servers behind the load balancer as traffic grows.

### Step 6: Deep dives

**Deep dive A: generating unique short codes** (this is the one every interviewer asks about)
| Option | How | Problem |
|---|---|---|
| Hash the URL | MD5(longUrl), take the first 7 base62 chars | **collisions**: two URLs can share 7 chars → check the DB and retry with a salt. Extra reads on every write |
| Random 7 chars | generate, check "exists?", retry | same check on every write; gets slower as the space fills |
| **Counter + base62** | a unique number per link, converted to base62 | unique by construction, no checks. But a single counter is a **SPOF** and a bottleneck, and codes are guessable (in order) |

The usual answer: **counter in ranges**. An ID range service (a small DB table, or Redis `INCRBY 1000`) hands each URL server a block of 1,000 ids at a time. The server uses its block from memory, so it talks to the range service once per 1,000 links (3k writes/s → 3 calls/s in total). Codes are unique because blocks never overlap.
- Server crashes with half a block unused → those ids are simply skipped. 3.5 × 10¹² codes, losing a few hundred is irrelevant. Say so.
- Guessable codes? If that matters, shuffle the bits of the id with a fixed reversible function before encoding, so consecutive ids don't look consecutive.

Base62 encoding, the whole thing:
```
alphabet = "0-9a-zA-Z" (62 chars)
while id > 0:  code = alphabet[id % 62] + code;  id = id / 62
pad on the left to 7 chars
```

**Custom aliases** don't come from the counter: insert with a **unique constraint** on `code`, and if the insert fails, reply "alias taken" (409).

**Deep dive B: a link goes viral (hot key)**
One code gets 50k clicks/s. The cache absorbs it (one Redis node, ~100k ops/s), but all of them hit **one Redis node** (the one holding that key). Fixes, in order: (1) a small **in-process cache** on each URL server for the hottest codes (a few thousand entries, short TTL), so most clicks never leave the server; (2) Redis read replicas. A 302 can also carry a short `Cache-Control` so a CDN can answer repeats, at the cost of some click counts. Say the trade-off.

**Deep dive C: analytics without slowing the redirect**
Counting with `UPDATE clicks = clicks + 1` in the redirect path adds a DB write to every click (30k writes/s on hot rows). Instead, publish a click event to **Kafka** and let a consumer aggregate counts every few seconds. The redirect stays fast; counts are **eventually consistent** (a few seconds late), which the requirements allow.

**Failure (4-part), the range service:**
1. Failure: the ID range service is down.
2. Impact: **new** links can't get ids once a server's current block runs out; **redirects keep working** (they never touch it). It's a SPOF for writes.
3. Fix: run it with a replica (or as a Redis primary + replica), and let servers fetch the next block early (when 20% of the current block is left).
4. How: servers retry the replica on timeout; failover promotes the replica; prefetching hides a short outage completely.

### Step 7: Wrap-up
Monitor redirect latency (p99), cache hit ratio, 404 rate, Kafka consumer lag. Expired links: delete them lazily (when read) plus a nightly cleanup job. Next steps: malware scanning, per-user rate limits on `POST` (that's §4).

### Interview answer (4 lines)
"It's read-heavy, 10:1, ~30k redirects/s at peak and ~180 TB over 10 years. Codes are 7-char base62 from a counter handed out in ranges, so they're unique without checking. Redirects go cache-first through Redis to a key-value store sharded by code, and return 302 so we can count clicks; counting is async through Kafka so it never slows a redirect. The range service is the write-path SPOF, so it has a replica and servers prefetch blocks."

---

## 4. Design: Rate Limiter

"Limit each user to 100 requests per minute on our API." Asked on its own, or as a deep dive inside another design (you'll also build one in Java next week).

### Step 1: Requirements
**Functional:**
1. Limit requests per **client key** (user id, API key, or IP for logged-out traffic) per time window, with **different rules** per endpoint (`POST /login`: 5/min; `GET /feed`: 300/min).
2. Over the limit → **HTTP 429 Too Many Requests**, with headers: `X-RateLimit-Limit`, `X-RateLimit-Remaining`, `Retry-After`.
3. Rules can change without a deploy.

**Out of scope:** billing / paid quotas, DDoS protection at the network level (that's the CDN's / cloud provider's job).

**Non-functional:**
- **Very low overhead:** it runs on every request, so it must add **< 2–3 ms**.
- **Works across many API servers:** a user hitting 20 servers must still get 100/min **in total**, not 100 per server.
- If the limiter itself breaks, the API should keep working (more on that in the failure dive).
- Approximate is OK: letting through 101 instead of 100 sometimes is fine; blocking real users isn't.

### Step 2: Estimates
1 M active users, 10 k requests/s at peak → **10 k limiter checks/s**. One counter per (user, rule): 1 M × 3 rules × ~50 bytes ≈ **150 MB**. Fits in one Redis node's memory; one node handles ~100k ops/s, so even with 2 commands per check there's room.

### Where does it live?
Not inside each service's business code. Put it in the **API gateway** (or a shared middleware), before requests reach services, so every service gets it for free and bad traffic is dropped early.

```mermaid
flowchart TD
    C[Clients] --> GW[API gateway + rate limiter]
    GW -->|allowed| LB[Load balancer] --> SVC[Services]
    GW -->|over limit| X[429 + Retry-After]
    GW --> R[(Redis: counters / buckets)]
    CFG[(Rules config)] -. loaded every 30 s .-> GW
```

### The algorithms (the heart of this question)
**1. Fixed window counter.** One counter per user per clock minute: key `rl:u42:10:05`. `INCR` it; if the result > 100, reject. `EXPIRE` it after 60 s.
- Simple, tiny memory.
- **Flaw:** bursts at the edge. 100 requests at 10:05:59 and 100 at 10:06:00 → **200 in 2 seconds**, both windows "within the limit".

**2. Sliding window log.** Keep the **timestamp of every request** in the last 60 s (a Redis sorted set). On a request: drop timestamps older than 60 s, count the rest, allow if < 100.
- Exact.
- **Flaw:** memory: one entry per request. 100/min × 1 M users = 10⁸ entries.

**3. Sliding window counter** (the practical middle). Keep only this minute's and last minute's counts, and estimate:
`estimate = current + previous × (fraction of the previous window still inside the last 60 s)`.
Example: limit 100; at 10:06:15 the current window has 30, the previous had 80; 45 of the last 60 s fall in the previous window → 30 + 80 × 45/60 = **90** → allowed. Two counters per user, nearly exact.

**4. Token bucket** (what AWS and Stripe describe using). Each user has a bucket of up to **B tokens**; it refills at **r tokens per second**. Each request takes one token; empty bucket → 429.
- Allows **short bursts** up to B, while holding the long-run rate at r. Most APIs want exactly this.
- Stored as just **(tokens, lastRefillTime)** per user. You don't need a timer. On each request, refill lazily: `tokens = min(B, tokens + (now − lastRefill) × r)`, then try to take one.

**5. Leaky bucket.** Requests join a queue that's drained at a fixed rate. Output is perfectly smooth; bursts **wait** (or are dropped when the queue is full). Good in front of something fragile that needs a steady rate.

| Algorithm | Memory per user | Bursts | Accuracy | Pick it when |
|---|---|---|---|---|
| Fixed window | 1 counter | up to 2× at window edges | rough | simplest possible, internal tools |
| Sliding log | 1 entry per request | none | exact | low limits where exactness matters (login attempts) |
| Sliding window counter | 2 counters | small | ~exact | a good default for "N per minute" |
| **Token bucket** | 2 numbers | **allowed up to B, on purpose** | exact rate | public APIs (the usual interview answer) |
| Leaky bucket | a queue | smoothed out | exact output rate | protecting a slow downstream |

### Deep dive A: many gateway servers, one limit
Each gateway keeping its own counters in memory would allow 100 × (number of servers). So the state lives in **Redis**, shared by all gateways.

The trap is **read-then-write**: two gateways both read `tokens = 1`, both allow the request, both write `0`. Two requests got through on one token. (It's the same race as the Week 5 `count++` and the Week 6 ledger.) Fixes:
- Fixed window: `INCR` is atomic; check its **return value** (don't `GET` first).
- Token bucket: do "refill + take" in a **Lua script**, which Redis runs as one atomic step.

Latency: one Redis round trip ≈ 0.5–1 ms. Fine for the < 3 ms budget.

### Deep dive B: Redis is down (4-part failure answer)
1. **Failure:** the limiter can't reach Redis.
2. **Impact:** every request would fail if we waited for Redis → the limiter becomes a **SPOF for the whole API**. That's worse than no limiter.
3. **Fix:** **fail open**: allow the request and log/alert, possibly with a rough **local in-memory limit** per gateway as a backstop. Run Redis with a replica so this is rare. (Exception: a limit that protects money or security, e.g. login attempts or OTP sends, may **fail closed**. Say which you'd choose per rule.)
4. **How:** a short timeout on the Redis call (e.g. 5 ms); on timeout or error, take the fail-open path. Sentinel/cluster failover promotes the replica.

### Deep dive C: being nice to clients
Return `Retry-After` so well-behaved clients wait instead of hammering. Clients retry with **exponential backoff + jitter** (Week 6 §6), or a thousand clients all retry at the same second.

### Interview answer (4 lines)
"A token bucket per user and rule, checked in the API gateway before requests reach services. Bucket state is two numbers in Redis, refilled lazily on each request, and the refill-and-take runs as one Lua script so concurrent gateways can't both spend the last token. Over the limit returns 429 with Retry-After. If Redis is unreachable we fail open with a local fallback limit, except for security limits like login, which fail closed."

---

## 5. Practice questions (answer out loud, 2–4 lines each)

1. Why 7 characters for the short code? Show the arithmetic. What if traffic were 10× higher?
2. 301 or 302 for the redirect? What does each one cost you?
3. Two URL servers start at the same moment. How does your design guarantee they never hand out the same code? What happens to ids when a server crashes?
4. Why does the URL store suit a key-value database? What query would make you regret that choice?
5. A link gets 50,000 clicks per second. Walk through what happens in your design, and what you'd add.
6. Explain the fixed-window edge problem with numbers. Which algorithm fixes it, and at what cost?
7. Token bucket with B = 10, r = 1 token/s. A user sends 15 requests in the same second after being idle for a minute. How many pass? Then they send one request per second. How many pass?
8. Two gateways check the same user at the same moment and the bucket has 1 token left. Show the race, then the fix.
9. The rate limiter's Redis is down. Give the 4-part failure answer, including whether you fail open or closed, and for which endpoints you'd choose differently.

### The full drill (Sunday)
Set a 45-minute timer and design **Pastebin** ("users paste text, get a short link, anyone with the link can read it; pastes can expire") using the framework, on paper, **out loud**. It's close to the URL shortener on purpose, so you can focus on the *process*: did you do requirements before drawing? Did you use your numbers? Did each failure answer say SPOF? One new part: a paste can be up to 1 MB, much bigger than a URL. Here's what you need for it (Week 8 covers it properly): big values usually go in an **object store** (S3-style storage: cheap, huge, you put and get a file by its key). The database row keeps only the small metadata (code, object key, expiry). Decide what goes in the cache: all pastes, or only small or hot ones?
