# Week 7 Test (closed book, 45 min, 20 marks + Part D: 10 min, 4 marks)

Write your answers on paper or in a separate file. Then open the answer key and self-grade honestly.

## Part A: DSA (8 marks)
1. (2) This is meant to solve #90 Subsets II (`nums` is sorted). Run it by hand on `[1, 2, 2]`: write every subset it outputs, in order. Which correct subsets are missing? Fix it by changing one thing.
```cpp
void backtrack(int start, vector<int>& nums) {
    result.push_back(path);
    for (int i = start; i < nums.size(); i++) {
        if (i > 0 && nums[i] == nums[i - 1]) continue;
        path.push_back(nums[i]);
        backtrack(i + 1, nums);
        path.pop_back();
    }
}
```
2. (2) #322 Coin Change with `coins = [1, 3, 4]`, `amount = 6`. Write `dp[0]` to `dp[6]`, and for `dp[6]` say which coin was used last. What does "always take the biggest coin" give here?
3. (2) #198 House Robber on `[2, 7, 9, 3, 1]`. (a) Say the state in one sentence, the transition, and the base cases. (b) Fill `dp[0..4]` and give the answer. (c) How do you get O(1) space, and why is it allowed?
4. (2) (a) How many results does #46 Permutations return for n = 8, and #78 Subsets for n = 20? Roughly how much work is each? (b) In #79 Word Search you put the letter back after the recursive calls. In Week 6 #200 Number of Islands you never "unmark" a cell. Why the difference?

## Part B: HLD (6 marks)
5. (2) A URL shortener gets **50 M new links/day**, read:write = **20:1**, links are kept **5 years**, ~**500 bytes** each. Estimate writes/s, reads/s, total links, total storage. How many base62 characters do the codes need? Show the arithmetic.
6. (1) 301 or 302 for the redirect? Give the cost of each, and pick one for a shortener that must show click counts.
7. (1) Your 20 URL servers must never hand out the same code. Explain the counter-range design in 3 lines, and what happens to the unused ids when a server crashes.
8. (2) (a) Token bucket, capacity B = 5, refill r = 1 token/s, full at t = 0. A user sends 8 requests at t = 0 and 3 more at t = 2.5 s. How many pass in each burst? (b) The limiter's Redis stops answering. Give the 4-part failure answer, including fail open vs fail closed.

## Part C: LLD / Java (6 marks)
9. (2) A classmate's BookMyShow has `class Seat { String id; SeatType type; boolean booked; }`, and every show in the theatre's screen shares the same `List<Seat>`. Describe exactly what goes wrong with a 6 pm and a 9 pm show of the same screen. Where should the status live instead?
10. (2) Find **three** problems in this `hold` method (it's called by many threads), and fix them.
```java
private int nextId = 0;
public Hold hold(String user, Show show, List<String> seatIds) {
    Hold h = new Hold("H" + (++nextId), user, seatIds, clock.now().plusMinutes(5));
    for (String id : seatIds) {
        if (!show.isFree(id, clock.now())) throw new BookingException("seat " + id + " is not available");
        show.markHeld(id, h);
    }
    return h;
}
```
11. (2) Another version gives each seat its own `ReentrantLock` and locks the requested seats **in the order the user listed them**, then checks and marks them, then unlocks. User 1 asks for `[A1, B1]`, user 2 for `[B1, A1]`, at the same moment. Show what can happen, step by step, and fix it with one line.

## Part D: Job skills (4 marks, 10 extra minutes, scored separately)
12. (2) SQL.
   (a) Four rows have the scores 90, 85, 85, 70. For each row, give the value of `ROW_NUMBER()`, `RANK()` and `DENSE_RANK()` with `OVER (ORDER BY score DESC)`.
   (b) Why is `SELECT … FROM results WHERE DENSE_RANK() OVER (ORDER BY score DESC) <= 2` not allowed? What do you write instead (describe it, no full query needed)?
13. (2) Spring Security.
   (a) A teammate stores passwords as `SHA-256(password)`. Name two things that are wrong with that, and say what to use.
   (b) A user logs out. An attacker stole that user's JWT a minute earlier, and it has 14 minutes left before `exp`. Can the attacker still use it? Why? Give one way to stop that.

---

<details><summary>🔑 Answer key (open only after you finish)</summary>

**1.** It prints `[]`, `[1]`, `[1,2]`, `[2]`. Missing: **`[1,2,2]`** and **`[2,2]`**. With `i > 0`, the second 2 (index 2) is skipped **everywhere**, even deeper in the tree, where it's needed to build `[1,2,2]` and `[2,2]`. Fix: `if (i > start && nums[i] == nums[i - 1]) continue;`, which skips a duplicate only as a **sibling** at the same level. The correct output has 6 subsets: `[] [1] [1,2] [1,2,2] [2] [2,2]`. (1 mark: trace + missing ones, 1 mark: fix + why.)

**2.** `dp = [0, 1, 2, 1, 1, 2, 2]` (for amounts 0..6). `dp[6] = dp[3] + 1` with a last coin of **3** (3 + 3). Greedy takes 4, then 1, then 1 = **3 coins**, worse than 2. (1 mark: table, 1 mark: last coin + greedy result.)

**3.** (a) `dp[i]` = the most money from houses `0..i`. `dp[i] = max(dp[i-1], dp[i-2] + nums[i])` (skip house i, or rob it and skip i−1). Base: `dp[0] = nums[0]`, `dp[1] = max(nums[0], nums[1])`. (b) `dp = [2, 7, 11, 11, 12]`, answer **12** (2 + 9 + 1). (c) `dp[i]` only uses the two previous values, so keep two variables (`prev2`, `prev1`) and roll them forward. (½ state + transition, ½ base, ½ table, ½ O(1).)

**4.** (a) 8! = **40,320** permutations, each of length 8 → about 3×10⁵ steps, fast. 2²⁰ = **1,048,576** subsets, each up to 20 long → about 2×10⁷, still fine. (Exponential is fine because n is tiny.) (b) In Word Search a cell is "used" only by the **current path**. When you back out, a different path may need that letter, so you restore it. In #200 a land cell belongs to exactly one island **forever**, so once it's counted it should never be visited again. (1 + 1.)

**5.** Writes: 50 M / 10⁵ s = **500/s** (peak ~1,500). Reads: 20 × 500 = **10,000/s** (peak ~30,000). Links: 50 M × 365 × 5 ≈ **9.1 × 10¹⁰**. Storage: 9.1 × 10¹⁰ × 500 B ≈ **4.6 × 10¹³ B ≈ 46 TB**. Codes: 62⁶ ≈ 5.7 × 10¹⁰ is **less** than 9.1 × 10¹⁰, so 6 characters aren't enough → **7** (62⁷ ≈ 3.5 × 10¹²). (½ each: QPS, links, storage, code length with the comparison.)

**6.** 301 (permanent): browsers cache it, so repeat clicks never reach you. Less load, but **you can't count them**. 302 (temporary): every click goes through you. More load, accurate counts. With click counts required → **302**. (½ costs, ½ choice.)

**7.** A range service (a DB row or Redis `INCRBY 1000`) hands each server a **block** of ids (e.g. 1,000) that no other server gets. The server takes ids from its block in memory and turns each into base62. Blocks never overlap, so codes are unique with no "does it exist?" check. A crashed server's unused ids are simply **skipped** forever; with 3.5 × 10¹² codes that doesn't matter. (½ + ½.)

**8.** (a) t = 0: 5 tokens → **5 pass, 3 rejected**. By t = 2.5 s, 2.5 tokens have refilled (whole tokens: 2) → **2 pass, 1 rejected**. (b) Failure: the gateway can't reach Redis. Impact: if every request waits for Redis, the **whole API is down**; the limiter has become a **SPOF**. Fix: **fail open** (allow, log, alert), optionally with a rough local in-memory limit; run Redis with a replica. **Fail closed** only for security limits (login attempts, OTP sends). How: a short timeout (~5 ms) on the Redis call; on timeout or error take the fail-open path; failover promotes the replica. (1 mark (a), 1 mark (b) with SPOF named.)

**9.** `booked` is on the **physical seat**, and both shows share the same `Seat` objects. Booking A1 for the 6 pm show sets `booked = true` on the one shared object, so A1 shows as **taken for the 9 pm show too** (and cancelling one frees both). Status belongs to the **(show, seat)** pair: the `Show` keeps a map of seat id → held/booked. (1 + 1.)

**10.** Any three (⅔ mark each):
- **Partial hold:** it marks seats while still checking. If the 2nd seat is taken, the 1st stays held by a hold that was never returned. Fix: check **all** seats first, then mark all.
- **No lock (check-then-act race):** two threads can both see a seat free and both mark it. Fix: `synchronized (show) { … }` around the checks and the marks.
- **`++nextId` isn't thread-safe:** two threads can get the same id. Fix: `AtomicInteger nextId` + `incrementAndGet()`.
- (Also accepted) `clock.now()` is called several times, so the hold's start and the checks may use different times. Read it once into a local variable.

Fixed:
```java
private final AtomicInteger nextId = new AtomicInteger();
public Hold hold(String user, Show show, List<String> seatIds) {
    synchronized (show) {
        LocalDateTime now = clock.now();
        for (String id : seatIds)
            if (!show.isFree(id, now)) throw new BookingException("seat " + id + " is not available");
        Hold h = new Hold("H" + nextId.incrementAndGet(), user, seatIds, now.plusMinutes(5));
        for (String id : seatIds) show.markHeld(id, h);
        return h;
    }
}
```

**11.** User 1 locks A1. User 2 locks B1. User 1 now waits for B1 (held by user 2); user 2 waits for A1 (held by user 1). Neither can continue, and neither will ever unlock: a **deadlock**. Both requests hang forever (and so does anyone who later wants A1 or B1). Fix: **lock in a fixed order**: sort the ids first, e.g. `List<String> ordered = seatIds.stream().sorted().toList();`, and lock in that order. Now both users go for A1 first; one waits, the other gets both seats and releases them. (Locking per **show** instead also fixes it and is full marks.) (1 mark: the deadlock trace, 1 mark: the fix.)

**12.** (a)

| score | `ROW_NUMBER()` | `RANK()` | `DENSE_RANK()` |
|---|---|---|---|
| 90 | 1 | 1 | 1 |
| 85 | 2 | 2 | 2 |
| 85 | 3 | 2 | 2 |
| 70 | 4 | 4 | 3 |

(1 mark, all three columns right.) (b) `WHERE` runs before `SELECT`, and window functions are computed in the `SELECT` step, so the rank doesn't exist yet when `WHERE` runs. Compute the rank in an inner query or a CTE (`WITH ranked AS (…)`) and filter `rnk <= 2` in the outer query. (1 mark.)

**13.** (a) Any two: it is **fast**, so an attacker with the stolen table can try billions of guesses; it has **no salt**, so equal passwords give equal hashes and precomputed tables work. Use a slow, salted password hash: **BCrypt** (or Argon2), through a `PasswordEncoder`. (1 mark.) (b) **Yes.** The server checks a JWT with the signing key alone and keeps no session, so logging out changes nothing on the server and the token is valid until `exp`. Stop it with a denylist of revoked token ids (in Redis, with a TTL equal to the token's remaining life), or with very short access tokens plus a server-side refresh token that logout deletes. (1 mark.)

</details>
