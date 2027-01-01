# Week 8 Test (closed book, 45 min, 20 marks + Part D: 10 min, 4 marks)

Write your answers on paper or in a separate file. Then open the answer key and self-grade honestly.

## Part A: DSA (8 marks)
1. (2) Edit Distance (#72) from `"sea"` to `"eat"`. Draw the full `(n+1) × (m+1)` table with its row 0 and column 0, fill it, and give the answer. Then say which neighbour of a cell means **insert** and explain why in one sentence.
2. (2) A classmate's #416 Partition Equal Subset Sum passes the examples but fails some tests:
```cpp
bool canPartition(vector<int>& nums) {
    int total = 0;
    for (int x : nums) total += x;
    if (total % 2) return false;
    int target = total / 2;
    vector<bool> dp(target + 1, false);
    dp[0] = true;
    for (int x : nums)
        for (int s = x; s <= target; s++)
            dp[s] = dp[s] || dp[s - x];
    return dp[target];
}
```
Give an input with 3 numbers where it returns the wrong answer, say what it returns and what's correct, explain why, and fix it by changing one line.

3. (2) Coin Change II (#518), `amount = 3`, `coins = [1, 2]`. (a) What's the correct answer? List the ways. (b) A classmate puts the amount loop **outside** and the coin loop inside. What does their code return, and what is it counting? (c) Why does "coins outside" count each combination once?
4. (2) This #5 Longest Palindromic Substring returns `"c"` for `"cbbd"` instead of `"bb"`. What's missing? Fix it, and give the time and space complexity of the fixed version. How many centers does a string of length n have?
```cpp
string longestPalindrome(string s) {
    int bestL = 0, bestLen = 1;
    for (int i = 0; i < (int)s.size(); i++) {
        int l = i, r = i;
        while (l >= 0 && r < (int)s.size() && s[l] == s[r]) { l--; r++; }
        if (r - l - 1 > bestLen) { bestLen = r - l - 1; bestL = l + 1; }
    }
    return s.substr(bestL, bestLen);
}
```

## Part B: HLD (6 marks)
5. (2) In your chat design, Bharat's phone is off for 3 days while 4 friends send him messages in 2 chats. When he turns it on: how does he get every missed message, **in order**, with **no duplicates**, and how did he hear about them while the phone was off? Name the ids/numbers that make this work.
6. (2) News feed: a film star with 40M followers posts a photo. (a) What happens with pure fan-out on write, with a number? (b) What do you do instead, and what changes on the **read** path for a follower? (c) Where does the photo itself go, and how does a follower's phone download it?
7. (2) 4-part failure answer: "The only SMS provider your notification system uses goes down for 20 minutes." (failure → impact / SPOF → fix → how). Also: how do you make sure the SMS that failed during those 20 minutes still go out, but never twice?

## Part C: LLD / Java / Behavioral (6 marks)
8. (2) An LRU cache with capacity **2**. Write the keys (most → least recent) after each call, and every eviction:
`put(1,"a")`, `put(2,"b")`, `get(1)`, `put(3,"c")`, `get(2)`, `put(1,"z")`, `put(4,"d")`, `get(3)`, `get(1)`. What do the last two `get`s return?
9. (2) A teammate makes their LRU cache "thread-safe" like this: the map is a `ConcurrentHashMap`, `get` runs under a `ReadWriteLock`'s **read** lock, and `put` under its **write** lock. (a) What can go wrong, and with which two calls at the same moment? (b) What's the correct, simple fix?
10. (1) Token bucket, capacity **5**, refill **2 per second**, new user. At t = 0 ms they send 5 requests; at t = 1200 ms they send 4; at t = 1500 ms they send 1. How many are allowed at each moment? Show the token count.
11. (1) Behavioral. Here's an answer to "Tell me about a hard bug you fixed": *"Our system had lots of performance problems, so we looked into it as a team and found the database was slow. We optimized it and it was a success."* Name **three** things wrong with it, using the STAR rules.

## Part D: Job skills (4 marks, 10 extra minutes, scored separately)
12. (2) SQL. Table `sales(day, amount)` has these rows: `(1, 100)`, `(2, 50)`, `(3, 200)`, `(4, 200)`.
   (a) Write a query that returns the days whose amount is higher than the day before. Which days does it return?
   (b) Give the four values of `SUM(amount) OVER (ORDER BY day)`.
13. (2) Spring Boot testing.
   (a) Which kind of test would you write for each: (i) a business rule in a service, with the repository faked; (ii) "the controller returns 400 for a blank email"; (iii) a custom query method in a repository?
   (b) In a Mockito test, what does `when(repo.findById(9L)).thenReturn(Optional.empty())` do, and what does `verify(repo).findById(9L)` do?

---

<details><summary>🔑 Answer key (open only after you finish)</summary>

**1.**

| | "" | e | a | t |
|---|---|---|---|---|
| "" | 0 | 1 | 2 | 3 |
| s | 1 | 1 | 2 | 3 |
| e | 2 | 1 | 2 | 3 |
| a | 3 | 2 | 1 | **2** |

Answer **2** (delete `s`, insert `t`). **Insert = the cell to the left, `dp[i][j-1]`:** after inserting `b[j-1]` at the end, the last letter of `b` is matched, and what's left is turning all `i` letters of `a` into the first `j-1` letters of `b`. (1 mark: correct table + answer, 1 mark: insert + reason.)

**2.** Input `[1, 1, 4]`: total 6, target 3. It returns **true**; correct is **false** (the possible subset sums are 0, 1, 2, 4, 5, 6). With `s` going **up**, `dp[s - x]` has already been updated for this same `x`, so one number can be used many times: the first `1` alone makes 1, 2 and 3. Fix: `for (int s = target; s >= x; s--)`. Going down, `dp[s - x]` still means "without this `x`". (Any input where re-using a number reaches the target is full marks; 1 mark: input + both answers, 1 mark: why + fix.)

**3.** (a) **2**: 1+1+1 and 1+2. (b) It returns **3**: it counts **ordered sequences** (1+1+1, 1+2, 2+1), i.e. permutations, not combinations. (c) With coins outside, all the 1s are placed before any 2 is considered, so every combination is built in one fixed coin order (non-decreasing), and 1+2 and 2+1 are the same build. (½ + ½ + 1.)

**4.** It only expands around **single letters** (odd-length palindromes). `"bb"` has its center **between** the two b's, so it's never found. Fix: for each `i`, also expand from `l = i, r = i + 1` (move the expand into a helper and call it twice). Time **O(n²)**, space **O(1)** (apart from the returned string). A string of length n has **2n − 1** centers (n letters + n − 1 gaps). (1 mark: cause + fix, 1 mark: complexity + count.)

**5.** Every message was **stored** (in the message store partitioned by chat id) before the senders got their tick, each with the chat's next **sequence number** (`seq`). While the phone was off, Bharat had no WebSocket, so the session registry had no server for him: each message was turned into a **push notification** through Kafka and APNs/FCM. When the app reconnects it sends, for each chat, the **last `seq` it has**, and gets everything after it, sorted by `seq`. No duplicates: it asks only for `seq` greater than what it has, and each message has a unique `messageId` (the sender's `clientMsgId` also stopped duplicate sends). Then the app sends `delivered up to seq N` per chat, so the senders see two ticks. (½ store-first, ½ push while offline, ½ last-seq sync, ½ order + no duplicates.)

**6.** (a) Fan-out on write = **40M** writes to followers' feed lists for one post (at ~100k writes/s that's minutes of work, and it delays everyone else's posts). (b) **Hybrid:** don't fan out accounts above a threshold (say 10k followers). On the read path, the feed service reads the follower's pre-built list **and** pulls the recent posts of the few celebrities they follow, then merges them by post id (time-sortable), newest first. (c) The photo goes to **object storage** (the app uploads it directly with a **pre-signed URL**; workers make resized copies). The post stores only the media key; the follower's phone downloads the right size through the **CDN**. (½ + 1 + ½.)

**7.**
- **Failure:** the SMS provider returns errors/timeouts for every request.
- **Impact / SPOF?** All SMS fail, including **OTPs**, so users can't log in. With one provider it **is** a single point of failure. Push and email still work, because each channel has its own topic and workers.
- **Fix:** add a second SMS provider and fail over to it.
- **How:** a circuit breaker in the SMS workers: after a high error rate it opens and routes to provider B, then periodically tests A and switches back when it recovers.

Failed messages still go out: workers commit the Kafka offset only after a successful send (at-least-once), and retry with exponential backoff; messages that keep failing go to the dead-letter queue to be replayed. Never twice: each notification has an id; the worker records `notificationId → SENT` and checks it before sending, and passes the id as the provider's idempotency key where supported. (1 mark: the 4 parts, with "OTP / SPOF" named; 1 mark: retries + dedupe.)

**8.**
- `put(1)` → [1]
- `put(2)` → [2, 1]
- `get(1)` = "a" → [1, 2]
- `put(3)` → **evicts 2** → [3, 1]
- `get(2)` = **null** (miss) → [3, 1]
- `put(1,"z")` → update, no eviction → [1, 3]
- `put(4)` → **evicts 3** → [4, 1]
- `get(3)` = **null** → [4, 1]
- `get(1)` = **"z"** → [1, 4]

(1 mark: both evictions right, 1 mark: the last two results.)

**9.** (a) `get` **moves the node to the front**, so it changes the list: it's a write. Under a read lock, two `get`s (say `get(1)` and `get(2)`) run at the same time and both rewire `head.next` and the neighbours' pointers; the list can lose a node or form a loop (walking it never ends; eviction removes the wrong node). The `ConcurrentHashMap` doesn't help, because the map and the list must change **together**. (b) One exclusive lock for every operation: make `get`, `put` (and `size`/`keys`) `synchronized`, or use one `ReentrantLock` in all of them. (1 + 1.)

**10.** t = 0: bucket starts full (5) → **5 allowed**, 0 left. t = 1200: +1200 × 2 / 1000 = **2.4** tokens → **2 allowed**, 2 denied, 0.4 left. t = 1500: +300 × 2 / 1000 = 0.6 → 1.0 → **1 allowed**, 0 left. (Full mark only with the fractions carried over.)

**11.** Any three (⅓ each): says **"we"**, not what **I** did; **no specific** problem or steps (what was slow, how did you find it?); **no decision with a reason**; **no measurable result** ("a success" isn't one: give a number like "the report went from 40 s to 3 s"); no situation (which system, when) and no task (what was your job); no learning.

**12.** (a)
```sql
WITH with_prev AS (
    SELECT day, amount, LAG(amount) OVER (ORDER BY day) AS prev_amount
    FROM sales
)
SELECT day FROM with_prev WHERE amount > prev_amount;
```
It returns **day 3** only (200 > 50). Day 1 has no previous row, and day 4 is equal, not higher. (1 mark: query + day 3. A self join on `s.day = p.day + 1` is also full marks.) (b) **100, 150, 350, 550.** (1 mark.)

**13.** (a) (i) A plain JUnit + Mockito unit test, with no Spring started. (ii) `@WebMvcTest` with `MockMvc`. (iii) `@DataJpaTest`. (1 mark, all three; ½ for two.) (b) `when(…).thenReturn(…)` tells the fake repository what to answer when that method is called with that argument. `verify(…)` checks afterwards that the method really was called on the fake. (1 mark.)

</details>
