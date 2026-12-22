# Week 7 DSA Notes: Backtracking + 1-D Dynamic Programming

Two topics that look different but start from the same picture: a **tree of decisions**.
- **Backtracking** walks the whole tree and collects every path that works ("list all subsets").
- **Dynamic programming** notices that many branches ask the **same smaller question** again, answers each question once, and keeps only the best answer ("the fewest coins").

You already know the tools: recursion from Week 4 trees, and a "remember what you've already computed" array, like the prefix sums in Week 1.

---

## 1. Backtracking

### The picture
"List all subsets of [1, 2, 3]." At each number you make one decision: **take it or skip it**.

```mermaid
flowchart TD
    R["[ ]"] -->|take 1| A["[1]"]
    R -->|skip 1| B["[ ]"]
    A -->|take 2| C["[1,2]"]
    A -->|skip 2| D["[1]"]
    B -->|take 2| E["[2]"]
    B -->|skip 2| F["[ ]"]
    C -->|take 3| G["[1,2,3]"]
    C -->|skip 3| H["[1,2]"]
    D -->|take 3| I["[1,3]"]
    D -->|skip 3| J["[1]"]
    E -->|take 3| K["[2,3]"]
    E -->|skip 3| L["[2]"]
    F -->|take 3| M["[3]"]
    F -->|skip 3| N["[ ]"]
```
The 8 leaves are the 8 subsets. Backtracking = a DFS over this tree, where you **build the path in one shared list**, add a choice before going down, and **remove it when you come back up**. That last step is the "back" in backtracking.

### The template (learn this one by heart)
```java
List<List<Integer>> result = new ArrayList<>();
List<Integer> path = new ArrayList<>();        // the choices made so far

void backtrack(/* where we are */) {
    if (/* the path is complete */) {
        result.add(new ArrayList<>(path));     // COPY the path into the answer
        return;
    }
    for (/* each choice available here */) {
        if (/* choice not allowed */) continue;    // pruning
        path.add(choice);                      // 1. choose
        backtrack(/* next position */);        // 2. explore
        path.remove(path.size() - 1);          // 3. un-choose
    }
}
```
Three steps, always in pairs: **choose → explore → un-choose**. Most backtracking bugs are a missing un-choose (the path keeps growing) or un-choosing the wrong thing.

### The three shapes you'll meet
| Shape | One decision is | Path is done when | Problems |
|---|---|---|---|
| **Subsets** | take or skip `nums[i]` | `i == n` | #78, #90 |
| **Combinations** | which number from `start` onward comes next | a target or size is reached | #39, #17 |
| **Permutations** | which **unused** number comes next (any position) | `path.size() == n` | #46 |

**Subsets, take/skip version (#78):**
```java
void backtrack(int i, int[] nums) {
    if (i == nums.length) { result.add(new ArrayList<>(path)); return; }
    path.add(nums[i]);                  // take nums[i]
    backtrack(i + 1, nums);
    path.remove(path.size() - 1);       // undo
    backtrack(i + 1, nums);             // skip nums[i]
}
```

**Subsets, "start index" version** (same answer, different tree, and the one #90 and #39 need):
```java
void backtrack(int start, int[] nums) {
    result.add(new ArrayList<>(path));  // every node is a subset, not just the leaves
    for (int i = start; i < nums.length; i++) {
        path.add(nums[i]);
        backtrack(i + 1, nums);         // later numbers only → no [2,1] after [1,2]
        path.remove(path.size() - 1);
    }
}
```
The `start` index is what stops you producing the same set twice in a different order: after choosing `nums[i]`, you only look **to the right** of i.

**Permutations (#46):** order matters, so any unused number can come next. Keep a `used[]` array instead of a start index.
```java
void backtrack(int[] nums, boolean[] used) {
    if (path.size() == nums.length) { result.add(new ArrayList<>(path)); return; }
    for (int i = 0; i < nums.length; i++) {
        if (used[i]) continue;
        used[i] = true;  path.add(nums[i]);
        backtrack(nums, used);
        path.remove(path.size() - 1); used[i] = false;   // undo BOTH
    }
}
```

### Duplicates in the input (#90, and #40 later)
`nums = [1, 2, 2]`. The "start index" version would produce `[1,2]` twice (once with the first 2, once with the second). Fix in two steps:
1. **Sort**, so equal numbers sit next to each other.
2. At one level of the tree (one run of the `for` loop), **use only the first copy** of each value:
```java
for (int i = start; i < nums.length; i++) {
    if (i > start && nums[i] == nums[i - 1]) continue;   // same value already tried at THIS level
    ...
}
```
Why `i > start` and not `i > 0`: the second 2 is allowed **deeper** in the tree (that's how `[1,2,2]` is made). It's only skipped as a **sibling** of the first 2. Trace `[1,2,2]` by hand once and you'll see it.

### Reuse allowed (#39)
"Each candidate may be used any number of times." After choosing `candidates[i]`, recurse with **`i`**, not `i + 1`, so the same number can be chosen again. Stop when the remaining target is 0 (save the path) or below 0 (dead end). If you sort first, you can `break` as soon as a candidate is bigger than what's left, since every later one is bigger too. That's **pruning**: cutting a branch you know can't work.

### Grids (#79 Word Search)
Same template on a grid: the "choice" is which neighbour to step to next, and the "path" is the cells you're standing on. **Mark** the cell when you step on it (so you don't reuse it in the same word) and **unmark** it when you step back:
```java
boolean dfs(char[][] b, String w, int r, int c, int k) {
    if (k == w.length()) return true;                     // matched every letter
    if (r < 0 || r >= b.length || c < 0 || c >= b[0].length || b[r][c] != w.charAt(k)) return false;
    char saved = b[r][c];
    b[r][c] = '#';                                        // choose: mark as used
    boolean found = dfs(b, w, r+1, c, k+1) || dfs(b, w, r-1, c, k+1)
                 || dfs(b, w, r, c+1, k+1) || dfs(b, w, r, c-1, k+1);
    b[r][c] = saved;                                      // un-choose: put the letter back
    return found;
}
```
Compare with Week 6 #200 Number of Islands: there you **never** unmark, because a cell belongs to one island for good. Here a cell can be part of a different path later, so you must unmark. Say that difference out loud in the interview.

### Complexity: count the leaves, times the work per leaf
| Problem | Number of results | Cost to copy one | Total |
|---|---|---|---|
| Subsets | 2ⁿ | up to n | O(n · 2ⁿ) |
| Permutations | n! | n | O(n · n!) |
| Letter combinations | up to 4ᵈ (d digits) | d | O(d · 4ᵈ) |
| Word search | each start cell, then ≤ 3 choices per letter (not back where you came from) | | O(R · C · 3ᴸ) |

Numbers to say: n = 10 → 2¹⁰ = 1,024 subsets but 10! = 3,628,800 permutations. n = 20 → 2²⁰ ≈ 10⁶ subsets (fine), 20! ≈ 2.4×10¹⁸ (never). That's why permutation problems keep n ≤ 8 or so. **The constraint on n tells you exponential is expected.**

Space: the recursion depth (n) plus the path (n), **not counting the output**. Say "O(n) extra, plus the output".

### Common mistakes
- **`result.add(path)` without a copy.** In Java this adds a *reference* to the one shared list. You keep changing that list, so at the end every entry in `result` is the same empty list. Always write `result.add(new ArrayList<>(path))`. This is the #1 backtracking bug in Java.
- `path.remove(x)` with an `int` removes the element **at index x**, not the value x. To undo, always use `path.remove(path.size() - 1)`.
- Forgetting to undo a second thing (`used[i]`, the grid letter).
- Using `i > 0` instead of `i > start` when skipping duplicates.
- Making a new list for every call (`new ArrayList<>(path)` as an argument): it works, but copies at every call. Use one shared list with add/remove, and copy only when you save an answer.

---

## 2. Dynamic programming, 1-D

### From a slow recursion to DP, in 3 steps
**#70 Climbing Stairs:** n steps, you climb 1 or 2 at a time. How many ways?

**Step 1: write the recursion.** The last move onto step n was either a 1-step (from n−1) or a 2-step (from n−2), so
`ways(n) = ways(n-1) + ways(n-2)`, with `ways(0) = 1` (standing at the bottom, one way: do nothing) and `ways(1) = 1`.

```mermaid
flowchart TD
    A["ways(5)"] --> B["ways(4)"]
    A --> C["ways(3)"]
    B --> D["ways(3)"]
    B --> E["ways(2)"]
    C --> F["ways(2)"]
    C --> G["ways(1)"]
    D --> H["ways(2)"]
    D --> I["ways(1)"]
```
`ways(3)` is computed twice, `ways(2)` three times. For n = 45 the plain recursion makes over a **billion** calls (it grows like 1.6ⁿ).

**Step 2: memoize (top-down).** Same recursion, plus an array that remembers answers:
```java
long[] memo;                                 // memo = new long[n + 1]; Arrays.fill(memo, -1);
long ways(int i) {
    if (i <= 1) return 1;
    if (memo[i] != -1) return memo[i];       // answered before
    return memo[i] = ways(i - 1) + ways(i - 2);
}
```
Each `i` is computed once → O(n).

**Step 3: tabulate (bottom-up).** Fill the array from small to big, no recursion:
```java
long[] dp = new long[n + 1];                 // n >= 1
dp[0] = 1; dp[1] = 1;
for (int i = 2; i <= n; i++) dp[i] = dp[i - 1] + dp[i - 2];
return dp[n];
```
And since `dp[i]` only looks back 2 places, two variables are enough → O(1) space. **Mention that in the interview after the array version works**, not before.

Both memo and table are "DP". Use whichever you can write correctly. Top-down is often easier to get right first; bottom-up avoids deep recursion.

### When is a problem DP?
Two signs, both needed:
1. **Overlapping subproblems:** the recursion asks the same smaller question many times (the tree above).
2. **Optimal substructure:** the best answer for the big problem is built from best answers to smaller ones.

Word clues: "**number of ways**", "**minimum / maximum** cost", "**is it possible**", "**longest / shortest** …", **and** the choices at one step depend only on a small amount of state (an index, an amount left).
If the question says "**list all** …", it's usually backtracking, not DP: you can't skip work when you must output every answer.

### The 4 questions (step 2 of the checklist)
| Question | #198 House Robber |
|---|---|
| 1. **State:** what does `dp[i]` mean, in one sentence? | `dp[i]` = the most money from houses `0..i` |
| 2. **Transition:** what are the choices at i? | rob house i (then i−1 is off-limits): `dp[i-2] + nums[i]`; or skip it: `dp[i-1]`. Take the max |
| 3. **Base cases** | `dp[0] = nums[0]`, `dp[1] = max(nums[0], nums[1])` |
| 4. **Order + answer** | i from 2 up to n−1; answer `dp[n-1]` |

Writing this table **before** coding is what interviewers mean by "explain your approach". It's also how you catch most bugs before they happen.

### #213 House Robber II: the circle trick
Houses in a circle: the first and the last are neighbours. You can't rob both, so the answer is the better of two straight-line problems:
- rob from houses `0..n-2` (the last one is excluded), or
- rob from houses `1..n-1` (the first one is excluded).
Run the #198 code twice. Edge case: n = 1 (both ranges are empty; the answer is `nums[0]`).

---

## 3. 1-D DP with a choice inside: Coin Change, LIS, Word Break, Decode Ways

In §2 each step had 2 choices. Here each step loops over **many** choices.

### #322 Coin Change: fewest coins to make an amount
- **State:** `dp[a]` = the fewest coins that add up to exactly `a`.
- **Transition:** the last coin used was some coin `c`: `dp[a] = min over c of dp[a - c] + 1` (only where `a - c >= 0` and `dp[a - c]` is reachable).
- **Base:** `dp[0] = 0`. Everything else starts at "unreachable".
- **Order:** a from 1 up to amount. **Answer:** `dp[amount]`, or −1 if it's unreachable.
```java
int INF = amount + 1;                      // more coins than could ever be needed
int[] dp = new int[amount + 1];
Arrays.fill(dp, INF);
dp[0] = 0;
for (int a = 1; a <= amount; a++)
    for (int c : coins)
        if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
return dp[amount] > amount ? -1 : dp[amount];
```
Why `amount + 1` and not `Integer.MAX_VALUE`: `Integer.MAX_VALUE + 1` **overflows** to a negative number and wins every `min`. Checklist step 4 in action.
Why greedy fails: coins `[1, 3, 4]`, amount 6. Greedy takes 4 + 1 + 1 = 3 coins; the best is 3 + 3 = 2.
Complexity: O(amount × coins) time, O(amount) space. amount = 10⁴, 12 coins → 1.2×10⁵ steps.

### #300 Longest Increasing Subsequence
A **subsequence** keeps the order but can skip elements: in `[10, 9, 2, 5, 3, 7, 101, 18]`, `[2, 3, 7, 18]` is one of length 4.
- **State:** `dp[i]` = the length of the longest increasing subsequence that **ends exactly at index i**.
  ("ends at i" is the trick. "The best among the first i" doesn't tell you the last value, so you can't tell whether the next number may be added.)
- **Transition:** `dp[i] = 1 + max(dp[j])` over every `j < i` with `nums[j] < nums[i]` (or just 1 if there's none).
- **Answer:** the **max over all** `dp[i]`, not `dp[n-1]`. The best one doesn't have to end at the last element.
- O(n²): n = 2,500 → about 3×10⁶ steps, fine.

| i | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|---|
| nums | 10 | 9 | 2 | 5 | 3 | 7 | 101 | 18 |
| dp | 1 | 1 | 1 | 2 | 2 | 3 | 4 | 4 |

*Optional, only if the interviewer asks for faster:* there's an O(n log n) version with a sorted "tails" array and binary search (Week 3). Mentioning that it exists is enough this week.

### #139 Word Break
"Can the string be cut into dictionary words?"
- **State:** `dp[i]` = true if the first `i` letters (`s[0..i-1]`) can be split into words.
- **Transition:** `dp[i]` is true if there's some `j < i` with `dp[j]` true **and** `s.substring(j, i)` in the dictionary (Java's second argument is the **end index**, exclusive, not a length).
- **Base:** `dp[0] = true` (the empty prefix splits trivially). **Answer:** `dp[n]`.
- Put the words in a `HashSet`. Complexity: O(n²) pairs × O(n) per substring ≈ O(n³); n = 300 → 2.7×10⁷, fine. Better: only try `i - j` up to the longest word's length.

Note the shift: `dp` has n + 1 entries, and `dp[i]` is about the first i letters. That "size n + 1, with an empty-prefix base case" pattern comes back every time the input is a string. It's also next week's 2-D DP on two strings.

### #91 Decode Ways
'A' = 1 … 'Z' = 26. How many ways to decode "226"? (BBF, BZ, VF → 3.)
It's #70 with conditions: the last step used either **one digit** (allowed if it's not '0') or **two digits** (allowed if they form 10–26).
- `dp[i]` = ways to decode the first i characters, `dp[0] = 1`.
- `dp[i] = (s[i-1] != '0' ? dp[i-1] : 0) + (the two digits s[i-2..i-1] are between 10 and 26 ? dp[i-2] : 0)`.
- Traps (clarifying questions!): a leading '0' → 0 ways. "06" isn't 6. "100" → 0 ways (the last 0 can't stand alone and "00" isn't valid).

---

## Backtracking or DP? (say this in step 2)
| The question asks for | Use | Why |
|---|---|---|
| **every** answer ("list all subsets / combinations / palindrome cuts") | backtracking | you must output each one, so there's nothing to skip |
| a **count**, a **min/max**, or **yes/no** | DP | equal subproblems can be answered once |
| a yes/no on a **grid path that can't reuse cells** (#79) | backtracking | the state includes "which cells are used", too big to memoize |
| "min/max" but n ≤ 15–20 and the choices interact in complex ways | backtracking with pruning (or bitmask DP, Phase 2) | |

---

## Cheat sheet
- Backtracking = DFS on the decision tree: **choose → explore → un-choose**. One shared `path`.
- Subsets: take/skip, or a `start` index. Permutations: a `used[]` array. Reuse allowed: recurse with `i`, not `i+1`.
- Duplicates: **sort**, then `if (i > start && nums[i] == nums[i-1]) continue;`.
- Grid backtracking: mark on the way in, **unmark on the way out**.
- Exponential is expected when n ≤ ~20. 2¹⁰ = 1,024; 2²⁰ ≈ 10⁶; 10! ≈ 3.6×10⁶.
- DP = recursion + "never answer the same question twice". Memo (top-down) or table (bottom-up).
- Before DP code: **state in one sentence → transition → base case → order → answer**.
- Strings: `dp` of size n + 1, `dp[i]` = about the first i characters, `dp[0]` = the empty prefix.
- "Unreachable" = a big value you can add 1 to safely (`amount + 1`), not `Integer.MAX_VALUE`.
- LIS: `dp[i]` = best **ending at i**; the answer is the max over all i.
