# LLD Exercise: Machine Coding #5, LRU Cache (Tue → Thu) and Rate Limiter (Sat → Sun)

Two rounds this week. Java. Read `lld_notes.md` §1–§3 before Part A.

| Part | Day | What | Where |
|---|---|---|---|
| A | Tue | LRU cache: **12-minute** design drill on paper | send it to me |
| B | Thu | LRU cache: code it against a **60-minute** timer, then make it thread-safe | `phase1/week08/lru/` |
| C | Sat | Rate limiter: a full **90-minute** round, design included | `phase1/week08/ratelimiter/` |
| D | Sun | Rate limiter: a second algorithm, a concurrency test + review questions | same folder |

> **Don't read Part C before Saturday.** In a real round you see the problem when the timer starts, and the clarifying-questions step is part of what's being practised.

---

# LRU Cache

## Requirements
1. A cache with a fixed **capacity** (given when it's created; at least 1). Keys and values can be **any type** (a generic class `LRUCache<K, V>`).
2. `V get(K key)`: returns the value, or `null` if the key isn't in the cache. A successful `get` counts as **using** the key.
3. `K put(K key, V value)`: inserts the key, or updates its value if it's already there. Either way the key is now the most recently used. If inserting a **new** key makes the cache hold more than `capacity` keys, remove the **least recently used** key first, and **return it** (return `null` if nothing was removed).
4. `get` and `put` must be **O(1)**. No scanning, no sorting.
5. For the demo and for testing: `int size()` and `List<K> keys()`, which returns the keys from **most** to **least** recently used.
6. `capacity < 1` is refused when the cache is created, with an `IllegalArgumentException` and a clear message.
7. **Rule that comes later** (Part B step 2): many threads use the same cache at once.

You may **not** use `LinkedHashMap` (`lld_notes.md` §3 explains why the interviewer says that). `HashMap` is fine.

## Part A (Tue): 12-minute design drill, on paper

Set a timer for **12 minutes**.
1. **Clarify (3 min).** At least **3 questions** you'd ask the interviewer, each with the answer you'll assume. (Ideas: what `get` returns for a missing key; whether updating a key counts as "using" it; what happens with capacity 0.)
2. **Design (7 min).** The fields of `LRUCache` and of the node class. Then, in **numbered steps in English**, what `get` and `put` do (no code). Mark the step where something is **evicted** and the step where something is **removed from the map**.
3. **The pointers (2 min).** Draw `head ⇄ A ⇄ B ⇄ tail` and show, arrow by arrow, how you move `B` to the front. Number the 4 pointer changes in the order you'd write them.

When the timer rings, stop and send me what you have, plus how many minutes each step took.

## Part B (Thu): code it against a 60-minute timer

**Rules of the round:**
- Start a timer when you open the IDE. You may look at your Part A design, not at the notes.
- Compile after each method. At **60 minutes, stop** and write down what runs. Then finish without the timer.
- Run `javac` and `java` yourself before you send it. Send me: the time it took, the code, and the output.

**Step 1: `Main` demo.** Create an `LRUCache<Integer, String>` with capacity **3**. After every call, print the call, what it returned (and the evicted key, if any) and `keys()`:
```
put(1, "A"), put(2, "B"), put(3, "C"), get(1), put(4, "D"), get(2), put(3, "C2"), put(5, "E"), get(4)
then print size(), then try to create a cache with capacity 0
```
Expected output (wording and spacing can differ; the values and the order can't):
```
put(1, A)   keys: [1]
put(2, B)   keys: [2, 1]
put(3, C)   keys: [3, 2, 1]
get(1) = A   keys: [1, 3, 2]
put(4, D), evicted 2   keys: [4, 1, 3]
get(2) = miss   keys: [4, 1, 3]
put(3, C2)   keys: [3, 4, 1]
put(5, E), evicted 1   keys: [5, 3, 4]
get(4) = D   keys: [4, 5, 3]
size = 3
Setup failed: capacity must be at least 1
```
Check two lines by hand before you code: why `put(4, D)` evicts **2** and not 1, and why `put(3, C2)` evicts **nothing**.

**Step 2: thread safety** (after step 1 works; it's part of the round if you have time, otherwise do it without the timer). Make the cache safe for many threads (`lld_notes.md` §2). Then write `ConcurrencyDemo.java` (separate from `Main`), with the `CountDownLatch` pattern from Week 6 `lld_notes.md` §6:
- an `LRUCache<Integer, Integer>` with capacity **100**,
- **8 threads**; thread `t` (0 to 7) runs `i` from 0 to 999 and does `put(t * 1000 + i, t * 1000 + i)` followed by `get(t * 1000 + i / 2)`,
- wait for all of them, then print `size()` and `keys().size()`,
- repeat the whole thing **5 times** with a fresh cache.

Expected, on every run:
```
Run 1: size = 100, list length = 100
Run 2: size = 100, list length = 100
Run 3: size = 100, list length = 100
Run 4: size = 100, list length = 100
Run 5: size = 100, list length = 100
```
If you can, first run it **without** your fix and write down what happens. (When I ran it without locks, the list ended up in a loop and printing the keys crashed with `OutOfMemoryError`, every time. You may see that, a hang, or wrong numbers.)

**Follow-up questions** (answer in `lru/review.md` after it runs, 2–3 lines each; no code needed):
1. Which lock did you use and what exactly does it cover? Why isn't a `ConcurrentHashMap` for the map enough on its own?
2. "Make `get` faster under heavy load from 64 threads." Describe the striped/segmented version. What does "least recently used" mean after that change?
3. "Entries should also **expire** 10 minutes after they were written, even if they're used." What do you add to the node, where do you check it, and how do you test it without waiting 10 minutes?
4. "Evict the **least frequently** used key instead (LFU)." Why doesn't one linked list in usage order work any more? (Just the problem; you don't need the full LFU design.)

---

# Rate Limiter

**Stop here until Saturday.** Start the 90-minute timer, then read on.

&nbsp;

&nbsp;

&nbsp;

## Requirements
A small library that an API server calls before handling each request: `if (!limiter.tryAcquire(userId)) return 429;`.

1. **One interface:** `boolean tryAcquire(String key)`. `true` = allow this request, `false` = deny it. The key is usually a user id.
2. **Today's algorithm: token bucket, per key.** Every key has its own bucket. All buckets share the same two settings, given when the limiter is created: `capacity` (most tokens a bucket can hold) and `refillPerSecond` (tokens added per second). Both are whole numbers, at least 1.
3. A key seen for the **first time** starts with a **full** bucket.
4. **Refill is continuous:** after `t` milliseconds a bucket gains `t × refillPerSecond / 1000` tokens, **fractions included** (with 1 per second, 500 ms = half a token), but never more than `capacity`.
5. A request needs **one whole token**: if the bucket has at least 1, take 1 and allow; otherwise deny and take nothing.
6. **Time comes from outside.** The limiter gets a `Clock` (with `long nowMillis()`) in its constructor. The demo uses a fake clock that starts at **0** and only moves when you call `advance(ms)`.
7. **Bad settings are refused** when the limiter is created: `capacity < 1` or `refillPerSecond < 1` → `IllegalArgumentException` with a clear message.
8. **It will be called by many threads at once**, for the same key and for different keys. Requests for different keys shouldn't wait for each other more than necessary. (Sunday tests this; design for it now.)
9. **Rules that will change** (Sunday): other algorithms.

Required: a `Main` demo that prints the output below, every time.

## Part C (Sat): the 90-minute round

**Rules of the round:** the plan in Week 6 `lld_notes.md` §1. Minutes 0–20 on paper (questions + classes + public methods), then code. Compile after each file. **At 90 minutes, stop** and write down what runs; then finish without the timer. Send me: your paper design, how long each phase took, the code and the output.

**`Main` demo.** A token-bucket limiter with **capacity 3** and **refill 1 per second**, on a fake clock at 0. On each line, call `tryAcquire` the given number of times for that user and print the results on one line:
```
1. alice x4
2. bob x1
3. advance 500 ms, alice x1
4. advance 500 ms, alice x2
5. advance 2500 ms, alice x3
6. advance 10000 ms, alice x4
7. bob x3
8. try to create a limiter with capacity 0
```
Expected output (wording and spacing can differ; the results and the order can't):
```
== Part C: token bucket, capacity 3, refill 1 per second ==
t=0 alice: ALLOWED ALLOWED ALLOWED DENIED
t=0 bob: ALLOWED
t=500 alice: DENIED
t=1000 alice: ALLOWED DENIED
t=3500 alice: ALLOWED ALLOWED DENIED
t=13500 alice: ALLOWED ALLOWED ALLOWED DENIED
t=13500 bob: ALLOWED ALLOWED ALLOWED
Setup failed: capacity must be at least 1
```
Check three lines by hand before you code: why alice is denied at t=500 but allowed once at t=1000; why she gets exactly **2** at t=3500; and why she gets only **3** at t=13500 after 10 seconds away.

## Part D (Sun): a second algorithm, and the concurrency test

**1. Fixed window.** Add `FixedWindowLimiter(limit, windowMillis, clock)`: each key may make at most `limit` requests per window, where the window number is `now / windowMillis`; a new window starts a fresh count. **Don't edit** your token-bucket classes; the server code should only know the `RateLimiter` interface. Count the existing lines you had to change anywhere.

Add to the end of the demo, each part with a **new** fake clock starting at 0:
```
Fixed window, limit 3 per 1000 ms:
  advance 900, alice x4
  advance 100, alice x4
  advance 999, alice x1
  advance 1,   alice x1
Token bucket, capacity 3, refill 3 per second:
  advance 900, alice x4
  advance 100, alice x4
```
Expected:
```
== Part D: fixed window, 3 per 1000 ms ==
t=900 alice: ALLOWED ALLOWED ALLOWED DENIED
t=1000 alice: ALLOWED ALLOWED ALLOWED DENIED
t=1999 alice: DENIED
t=2000 alice: ALLOWED
== Part D: same burst on a token bucket, capacity 3, refill 3 per second ==
t=900 alice: ALLOWED ALLOWED ALLOWED DENIED
t=1000 alice: DENIED DENIED DENIED DENIED
```
Same settings on paper ("3 per second"), very different behaviour: the fixed window allowed **6 requests in 100 ms**. Be ready to explain why.

**2. `ConcurrencyDemo.java`** (separate from `Main`), with the `CountDownLatch` pattern. Use a **frozen** fake clock (never call `advance`). For each limiter, **8 threads**, each calls `tryAcquire("alice")` **100 times**; count allowed and denied with `AtomicInteger`s. Do it for a token bucket (capacity 50, refill 1/s) and a fixed window (limit 50 per 1000 ms), and repeat 3 times with fresh limiters.

Expected, on every run:
```
Run 1: token bucket allowed 50, denied 750 | fixed window allowed 50, denied 750
Run 2: token bucket allowed 50, denied 750 | fixed window allowed 50, denied 750
Run 3: token bucket allowed 50, denied 750 | fixed window allowed 50, denied 750
```
Run it 10 times. If you can, first run it without your locks and note the largest "allowed" you see.

## Review questions (Sun, after it runs). Write the answers in `ratelimiter/review.md`
1. Where are your locks, and what does each one cover? Do requests for alice and bob ever wait for each other? Could they, with your design?
2. How is a bucket created the first time a key is seen, and what would go wrong with `if (!map.containsKey(key)) map.put(key, new Bucket())` under many threads?
3. Explain the 6-in-100-ms result in Part D in two sentences. Which algorithm would you choose for a login endpoint (stop password guessing), and why?
4. The map of buckets grows forever: every user who ever called you has a bucket. How would you clean it up without breaking a user who's mid-burst? (Hint: when is a bucket the same as a brand-new one?)
5. Your library now runs inside 20 servers behind a load balancer. A user's limit is 100 per minute. What do they actually get, and what would you change (one or two sentences; Week 7 HLD)?
