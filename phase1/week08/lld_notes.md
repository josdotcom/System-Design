# Week 8 LLD Notes: LRU Cache, Thread-Safe Data Structures, Rate Limiters in Code

This week's machine coding is two **small, very common** problems: an **LRU cache** (Thursday, 60 minutes) and a **rate limiter** (Saturday, 90 minutes). They're asked at nearly every Indian product company, often as "LLD + concurrency" in one round. Unlike Splitwise, there are few classes; what's graded is that the core is **O(1) and correct**, and that it stays correct with **many threads**.

> **Haven't done Weeks 5–6 LLD yet?** You need three ideas from them.
> - **Check-then-act races (Week 5 §4–§6):** two threads that both "read, decide, write" the same data can both pass the check. Fix: one lock (`synchronized`) around the **whole** read-decide-write, or one atomic call (`merge`, `computeIfAbsent`).
> - **The `CountDownLatch` test (Week 6 §6):** start N threads, make them all wait on one latch, release them together, wait for all to finish, then check the result is exactly right. Run it several times.
> - **Inject the clock (Week 6 §2):** never call `System.currentTimeMillis()` deep inside your logic. Pass a `Clock` interface in through the constructor, so the demo can use a fake clock that you move forward by hand, and the output is the same on every run.

---

## 1. LRU cache: what and why

A cache holds at most `capacity` items. When it's full and a new item comes, it throws one out. **LRU = Least Recently Used**: throw out the item that was used (read or written) longest ago. The bet is that what you used recently, you'll use again soon.

Both operations must be **O(1)**:
- `get(key)`: return the value (or "missing"), and mark the key as **just used**.
- `put(key, value)`: insert or update, mark it as just used; if that makes the cache too big, remove the least recently used key.

### Why one structure isn't enough
| Try | `get` | Order of use | Evict the LRU |
|---|---|---|---|
| `HashMap` only | O(1) | not kept | O(n): scan for the oldest timestamp |
| a list in usage order only | O(n): find the key | kept | O(1): the end of the list |
| **`HashMap` + doubly linked list** | O(1): map → node | the list **is** the order | O(1): remove the last node |

The map stores **key → node**. The list holds the nodes in order of use: **most recent at the front, least recent at the back**. Because the map gives you the node itself, you can **unlink it from the middle in O(1)**. That's why the list must be **doubly** linked: to unlink a node you need its `prev` as well as its `next`.

### Sentinels: the trick that removes the `if`s
Put two dummy nodes at the ends, `head` and `tail`, that are never removed. The list is never "empty" from the code's point of view, so there are no `if (head == null)` cases.

```
head ⇄ [3] ⇄ [1] ⇄ [2] ⇄ tail
       most            least
       recent          recent  ← evict tail.prev
```
The two helpers are all the pointer work in the problem:
```java
private void unlink(Node<K, V> n) {          // take n out of the list
    n.prev.next = n.next;
    n.next.prev = n.prev;
}
private void addFront(Node<K, V> n) {        // put n right after head
    n.next = head.next;
    n.prev = head;
    head.next.prev = n;
    head.next = n;
}
```
In the 4 lines of `addFront`, **order matters**: if you set `head.next = n` first, you've lost the old first node. Draw the 4 arrows on paper before you code them. That's the one place this problem bites.

### The operations, in words
- **`get(key)`:** look up the node in the map. Not there → "missing". There → `unlink` it, `addFront` it, return its value.
- **`put(key, value)`:**
  - key already there → update the value, move the node to the front. **No eviction** (the size didn't change).
  - new key and the cache is full → the LRU is `tail.prev`: unlink it **and remove its key from the map**. (That's why the node stores its **key** as well as the value: so you know which map entry to delete.)
  - then create the node, put it in the map, `addFront` it.

Classic bugs: evicting when you **update** an existing key; forgetting to remove the evicted key from the map (the map grows forever, and `get` returns a node that isn't in the list); checking `size() == capacity` **after** adding (off by one).

### Generics, quickly
The interviewer will want any key and value type, so write it as a generic class:
```java
public class LRUCache<K, V> {
    private static class Node<K, V> {          // static: a Node doesn't need a reference to the cache
        K key; V value;
        Node<K, V> prev, next;
        Node(K key, V value) { this.key = key; this.value = value; }
    }
    private final Map<K, Node<K, V>> map = new HashMap<>();
    private final Node<K, V> head = new Node<>(null, null);
    private final Node<K, V> tail = new Node<>(null, null);
    // constructor: head.next = tail; tail.prev = head;
}
// use: LRUCache<Integer, String> cache = new LRUCache<>(3);
```
`K` and `V` are placeholders filled in by whoever creates the cache. You can't use primitives (`int`), only classes (`Integer`), which is why `get` can return `null` for "missing". Say that choice out loud: "`get` returns `null` for a miss; if `null` were a valid value I'd return `Optional<V>` instead."

---

## 2. Making the LRU cache thread-safe

### Why `get` is a write
In most structures, reads can run in parallel. **Not here:** `get` moves the node to the front, so it changes four pointers. Two threads doing `get` at the same time can both rewire `head.next` and leave the list broken: a node pointing at itself, or a loop. A loop means the next "walk the list" never ends. (When this week's reference code was run **without** locks, the list ended up in a loop every time, and printing the keys crashed with `OutOfMemoryError`.)

So a `ReadWriteLock` ("many readers or one writer") **doesn't help**: there are no pure readers. Say this sentence in the interview; it's exactly what they're checking.

### The options
| Option | How | Cost |
|---|---|---|
| **`synchronized` methods** | add `synchronized` to `get`, `put`, `size`, and anything that reads the list | one thread at a time on the whole cache. Simple and correct: **start here** |
| `ReentrantLock` | `lock.lock(); try { ... } finally { lock.unlock(); }` | same as above, plus `tryLock` with a timeout and fairness options. Mention it; use it if you need those |
| `ConcurrentHashMap` alone | | **not enough**: the map is safe, but the list next to it isn't, and the two must change together |
| **Striping / segments** | N separate small LRU caches; key goes to `caches[hash(key) % N]`, each with its own lock | N threads can work at once; but the LRU is now "LRU within a segment", not exact. This is the follow-up answer for "it's too slow under load" |

**What the lock must cover:** the map **and** the list, for the whole operation. Locking the map update but not the list (or the other way round) is the same half-applied bug as Splitwise last week.

### Testing it
`CountDownLatch` again: 8 threads, each puts 1,000 different keys into a cache of capacity 100 and calls `get` in between. At the end, `size()` must be **100**, and walking the list from `head` to `tail` must also give **100** nodes. If the two numbers differ, or the walk never ends, the lock is wrong.

---

## 3. `LinkedHashMap`: the 5-line answer (and why it's usually banned)

Java already has an LRU cache, almost:
```java
class LruShortcut<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;
    LruShortcut(int capacity) {
        super(16, 0.75f, true);          // true = keep entries in ACCESS order, not insertion order
        this.capacity = capacity;
    }
    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;        // called after each put; true = drop the oldest
    }
}
```
Knowing it is a plus: **mention it first**, then ask "do you want me to build the list myself?". The answer is almost always **yes**, because the round is about the map + list design. (And it isn't thread-safe either: `Collections.synchronizedMap(...)` around it would be the quick fix.)

---

## 4. Rate limiters in code

Last week's HLD notes explained *where* a rate limiter sits and the algorithms on a whiteboard. This week you write one as a **Java class** that a server would call: `if (!limiter.tryAcquire(userId)) return 429;`.

### Token bucket (Saturday's core)
Each key (user) has a bucket that holds at most `capacity` tokens and gains `refillPerSecond` tokens per second. A request takes one token; no token → denied. A full bucket allows a **burst** of `capacity` requests, then a steady `refillPerSecond`.

**Don't run a timer thread that adds tokens every second.** With 1M users that's 1M timers. Instead, **refill lazily**: when a request arrives, compute how many tokens would have been added since the last time you looked.

**Don't use `double` for tokens either.** At 1 token per second, 500 ms is half a token, and doubles drift (Week 6). Count in **milli-tokens** (1 token = 1,000 milli-tokens), then the maths is exact with `long`:
```java
// inside one bucket; now and lastRefill are in milliseconds
long elapsed = now - lastRefill;
milliTokens = Math.min(capacity * 1000, milliTokens + elapsed * refillPerSecond);
lastRefill = now;
if (milliTokens >= 1000) { milliTokens -= 1000; /* allowed */ } else { /* denied */ }
```
Check it: `refillPerSecond = 1`, 500 ms later → `+500` milli-tokens = half a token. Another 500 ms → a full token. `elapsed × refillPerSecond` gains exactly `refillPerSecond × 1000` milli-tokens per second, i.e. `refillPerSecond` tokens. And `Math.min` caps the bucket, so a user who was away for an hour gets a burst of `capacity`, not 3,600.

A brand-new user starts with a **full** bucket.

### Fixed window
Count requests per key in windows of `W` ms: window number = `now / W`. A new window resets the count to 0. Allow while `count < limit`.
- **Simple and tiny** (one counter per key).
- **The boundary burst:** with "3 per second", a user can send 3 at 0.9 s and 3 more at 1.0 s: **6 requests in 100 ms**, because they fall in two windows. A token bucket with the same rate doesn't allow that: after the first 3, the bucket is empty and refills slowly.

### Sliding window log
Keep a queue (`ArrayDeque<Long>`) of the timestamps of each key's allowed requests. On a request: drop timestamps older than `now - W` from the front; if fewer than `limit` remain, allow and add `now`.
- **Exact:** no boundary burst.
- **Memory:** up to `limit` timestamps per user. Fine for "10 per minute", heavy for "10,000 per hour".

### Sliding window counter (say it, rarely coded)
Keep the counts of the current and previous fixed windows and estimate: `previous × (fraction of the previous window still inside the last W ms) + current`. Nearly as smooth as the log, with only two counters.

| Algorithm | Memory per key | Bursts | Pick it when |
|---|---|---|---|
| token bucket | 2 numbers | allows a controlled burst of `capacity` | APIs (the usual answer) |
| fixed window | 2 numbers | up to 2× at the boundary | simplest, rough limits |
| sliding log | up to `limit` timestamps | exact | small limits that must be exact |
| sliding counter | 3 numbers | approximately smooth | big limits, little memory |

### One interface, many algorithms (Strategy, Week 3)
```java
public interface RateLimiter {
    boolean tryAcquire(String key);
}
```
`TokenBucketLimiter` and `FixedWindowLimiter` both implement it; the server code only knows `RateLimiter`. Adding an algorithm = a new class, no edits (Open/Closed). Each class gets its numbers and the `Clock` through the constructor.

---

## 5. Many keys, many threads

A limiter holds one bucket per key in a map. Two problems with threads:

**1. Creating the bucket.** "If there's no bucket for alice, create one" is check-then-act: two threads can both create one and one request's token is lost. Use the atomic call:
```java
TokenBucket b = buckets.computeIfAbsent(key, k -> new TokenBucket(capacity, refillPerSecond, now));
```
`ConcurrentHashMap.computeIfAbsent` runs the creation at most once per key, even with many threads.

**2. Using the bucket.** Refill-check-take is read-decide-write on the bucket's two fields. Make the bucket's method `synchronized` (the lock is **that bucket**). Then:
- two requests for **alice** run one at a time (correct),
- a request for **alice** and one for **bob** run in parallel (fast), because they lock different buckets.

That's **per-key locking**, and it's the answer interviewers like better than one lock around the whole limiter. Say the comparison: "one global lock is correct but makes every user wait for every other user".

**Testing it:** a **frozen** fake clock (never advanced), a bucket of capacity 50, 8 threads × 100 `tryAcquire("alice")` each. With the clock frozen, no tokens are added, so exactly **50** must be allowed and **750** denied, on every run. Without the lock you'll sometimes see more than 50: two threads both saw "1 token left".

> **Distributed?** This week's limiter lives inside one server's memory. With 20 servers behind a load balancer, each would allow the full limit, so a user gets 20×. Last week's HLD answer (counters in Redis, updated atomically with a Lua script or `INCR`) is the fix. Mention it at the end of the round; don't build it.

---

## 6. Interview questions to practise (out loud)

1. Why a **doubly** linked list in an LRU cache, and why does the node store the key?
2. Your LRU cache uses `ConcurrentHashMap` for the map. Is it thread-safe now? Why not?
3. Why doesn't a `ReadWriteLock` speed up an LRU cache?
4. The interviewer says "use any built-in". What do you write, and what do you ask before you do?
5. "Our LRU cache is the bottleneck with 64 threads." What do you change, and what do you give up?
6. Token bucket vs fixed window: give the request pattern where they disagree, with numbers.
7. Why refill lazily instead of with a background thread? Why milli-tokens instead of `double`?
8. Your limiter runs on 20 servers. A user is limited to 100/minute. What do they actually get, and how do you fix it?

## Cheat sheet
- LRU = `HashMap<K, Node>` + doubly linked list with **sentinel** head/tail. Front = most recent, `tail.prev` = evict.
- `get` moves the node, so **every** operation is a write: one lock around map + list together.
- Update an existing key = move to front, **no eviction**. Evict = unlink + `map.remove(node.key)`.
- Token bucket: lazy refill, `min(cap, tokens + elapsed × rate)`, count in milli-tokens with `long`, new key = full bucket.
- Fixed window: `now / W` is the window number; boundary = up to 2× the limit.
- Per-key: `computeIfAbsent` to create, `synchronized` on the bucket to use.
- Test with a fake clock: frozen for concurrency, advanced by hand for refills.
