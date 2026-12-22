# Midterm Paper 1: DSA-1 (45 minutes, 2 mediums, spoken)

> ## ⛔ STOP: open this only on **Mon, Mar 8**, when the timer starts.
> Better: tell Claude **"start midterm paper 1"** and I'll give you the problems one at a time and play the interviewer.

&nbsp;

&nbsp;

&nbsp;

&nbsp;

&nbsp;

## Rules
- **45 minutes for both problems.** Aim for ~20 minutes each, plus a few minutes of slack.
- **Java.** Write real code, not pseudocode.
- **Explain out loud** (to me in chat, or record yourself / talk to the wall if you sit it alone). For each problem, in this order and **without being asked**:
  1. clarifying questions: extremes + what to return,
  2. approach **and why it works**,
  3. complexity **with the number** from the constraints,
  4. then code, then trace the smallest input.
- At 45 minutes, stop. Write down where you got to on each problem.

---

## Problem 1: Car Pooling (LeetCode #1094, Medium)

A car has `capacity` empty seats. It only drives **east** (it can't turn around).

You're given `trips`, where `trips[i] = [numPassengers, from, to]`: that group of `numPassengers` people gets in at kilometre `from` and gets out at kilometre `to`. Kilometres are measured from the car's starting point.

Return `true` if the car can pick up and drop off every passenger in every trip without ever having more than `capacity` people in it, otherwise `false`.

```
Example 1: trips = [[2,1,5],[3,3,7]], capacity = 4  → false
Example 2: trips = [[2,1,5],[3,3,7]], capacity = 5  → true
```
Constraints: `1 <= trips.length <= 1000`, `1 <= numPassengers <= 100`, `0 <= from < to <= 1000`, `1 <= capacity <= 10^5`.

```java
boolean carPooling(int[][] trips, int capacity)
```

---

## Problem 2: As Far from Land as Possible (LeetCode #1162, Medium)

You're given an `n x n` grid containing only `0` (water) and `1` (land).

Find a **water** cell whose distance to the **nearest land** cell is as large as possible, and return that distance. Distance here is the **Manhattan distance**: between `(r0, c0)` and `(r1, c1)` it is `|r0 - r1| + |c0 - c1|`.

If the grid has **no land or no water**, return `-1`.

```
Example 1: grid = [[1,0,1],
                   [0,0,0],
                   [1,0,1]]   → 2     (the centre cell is 2 away from every corner)

Example 2: grid = [[1,0,0],
                   [0,0,0],
                   [0,0,0]]   → 4     (the bottom-right corner)
```
Constraints: `1 <= n <= 100`, `grid[i][j]` is `0` or `1`.

```java
int maxDistance(int[][] grid)
```

---

**Seen one of these before?** Say so (honesty is part of the test). Claude will swap in the backup for that slot, from the answer key.

---

<details><summary>🔑 Answer key + rubric (open only after the 45 minutes)</summary>

## Rubric (per problem, 5 marks)

| Marks | For |
|---|---|
| 1 | **Clarifying questions, unprompted**: at least 2 that matter (see each problem below) |
| 1 | **Approach + why it works**, said before coding |
| 1 | **Complexity with the number** from the constraints |
| 1.5 | **Code**: correct on the examples and the edge cases below, optimal complexity |
| 0.5 | **Trace** of a small input before saying "done" |

**A problem counts as Solved** with ≥ 4 / 5 **and** the 1.5 code marks **and** optimal complexity.
**Paper 1 passes** when **both** problems are Solved. (One Solved = Partial on this paper.)

If you needed a hint from me, take off 1 mark for each hint (that's the 🟡 rule from the weekly problems).

---

## Problem 1: Car Pooling

**Good questions:** Is a drop-off at kilometre 5 done before a pick-up at kilometre 5? (**Yes**: at `to` they've already left, so `[[2,1,5],[3,5,7]]` with capacity 3 is `true`.) Can trips be unsorted? (Yes.) Can `from == to`? (No, `from < to`.) Can one group alone be bigger than the capacity? (Yes → `false`.)

**Approach (difference array, Week 1 prefix sums):** Only the **change** in passengers matters at each kilometre. For each trip, add `num` at `from` and subtract `num` at `to`. Then walk kilometres 0 → 1000 with a running sum: that running sum is the number of people in the car at that point. If it ever goes above `capacity`, return `false`.

**Why it works:** the running sum at kilometre `k` = (everyone who got in at or before `k`) − (everyone who got out at or before `k`) = exactly who's in the car just after the stop at `k`. Doing the `-num` at `to` (not `to + 1`) is what makes "drop-off before pick-up at the same kilometre" come out right.

**Complexity:** O(T + K) time, with T = 1000 trips and K = 1001 kilometres → about 2×10³ steps. O(K) space. Overflow: at most 1000 × 100 = 10⁵ people, `int` is fine.

```java
boolean carPooling(int[][] trips, int capacity) {
    int[] change = new int[1001];           // kilometres 0..1000
    for (int[] t : trips) {
        change[t[1]] += t[0];               // they get in at 'from'
        change[t[2]] -= t[0];               // and out at 'to'
    }
    int inCar = 0;
    for (int km = 0; km <= 1000; km++) {
        inCar += change[km];
        if (inCar > capacity) return false;
    }
    return true;
}
```
Trace example 1: change[1] = +2, change[3] = +3, change[5] = −2, change[7] = −3. Running: km1 → 2, km3 → 5 > 4 → `false`. ✓

**Also full marks:** sort events (kilometre, change) with drop-offs before pick-ups at the same kilometre, sweep: O(T log T). Or sort trips by `from` + a min-heap of drop-off times (Week 5): O(T log T). Say why it's correct and get the same-kilometre order right.

**Common mistakes:** subtracting at `to + 1` (counts people who already left); sorting events with pick-ups first at equal kilometres; a heap version that pops with `<` instead of `<=`.

**Interviewer follow-up:** "Kilometres go up to 10⁹." → the array is too big; use the sorted-events sweep or a `TreeMap<Integer, Integer>` of changes, O(T log T).

**Backup (if you've seen #1094):** #1109 Corporate Flight Bookings (Medium). Same difference-array idea: `bookings[i] = [first, last, seats]`, return the seats booked on each of the `n` flights. Add at `first`, subtract at `last + 1` (here `last` is included), prefix-sum. Example: `[[1,2,10],[2,3,20],[2,5,25]], n = 5` → `[10,55,45,25,25]`.

---

## Problem 2: As Far from Land as Possible

**Good questions:** What if it's all land or all water? (`-1`, the statement says so; ask anyway if you missed it.) Is it 4-directional? (Manhattan distance = 4-directional steps.) Can I change the grid? (Say what you'll do.)

**Approach (multi-source BFS, Week 6 #994 Rotting Oranges):** Put **every land cell** in the queue at distance 0, then BFS outwards over water. BFS reaches each water cell first from its **nearest** land cell, so the distance it's given is the distance to the nearest land. The answer is the **largest** distance BFS hands out (the last level).

**Why it works:** BFS from many sources at once is the same as BFS from one imaginary "super source" joined to every land cell. Cells come off the queue in order of distance, so the first time a cell is reached is by a shortest path. With only 4-directional steps and no obstacles, the shortest step count **is** the Manhattan distance.

**Why not "BFS from each water cell to the nearest land"?** That's up to 10⁴ BFS runs × 10⁴ cells = 10⁸: too slow, and it's the answer an interviewer expects you to reject out loud.

**Complexity:** O(n²) time and space: 10⁴ cells, each pushed once, 4 neighbours → about 4×10⁴ steps.

```java
int maxDistance(int[][] grid) {
    int n = grid.length;
    int[][] dist = new int[n][n];
    for (int[] row : dist) Arrays.fill(row, -1);
    Queue<int[]> q = new ArrayDeque<>();
    for (int r = 0; r < n; r++)
        for (int c = 0; c < n; c++)
            if (grid[r][c] == 1) { dist[r][c] = 0; q.offer(new int[]{r, c}); }
    if (q.isEmpty() || q.size() == n * n) return -1;      // no land, or no water

    int[] dr = {-1, 1, 0, 0}, dc = {0, 0, -1, 1};
    int best = 0;
    while (!q.isEmpty()) {
        int[] cell = q.poll();
        int r = cell[0], c = cell[1];
        for (int k = 0; k < 4; k++) {
            int nr = r + dr[k], nc = c + dc[k];
            if (nr < 0 || nr >= n || nc < 0 || nc >= n) continue;
            if (dist[nr][nc] != -1) continue;             // already reached, by a closer land
            dist[nr][nc] = dist[r][c] + 1;                // mark when you PUSH
            best = Math.max(best, dist[nr][nc]);
            q.offer(new int[]{nr, nc});
        }
    }
    return best;
}
```
Trace example 2: land (0,0) at 0 → (0,1),(1,0) at 1 → … → (2,2) at 4. ✓

**Common mistakes:** BFS from one land cell only; marking visited on pop (cells pushed many times, the Week 6 test Q1 bug); forgetting the all-water case (the loop returns 0 instead of −1).

**Interviewer follow-up:** "Return the cell, not the distance." → remember the last cell you set `best` from. "Some cells are rocks you can't cross." → BFS still works; distances are no longer Manhattan, but BFS step counts are still shortest.

**Backup (if you've seen #1162):** #542 01 Matrix (Medium). Return, for **every** cell, the distance to the nearest `0`. Same multi-source BFS, starting from all the `0`s.

</details>
