# Week 8 DSA Notes: 2-D DP, DP on Strings, Knapsack, Palindromes

Last week's 1-D DP had one changing thing (the index `i`, or the amount). This week the answer depends on **two** things at once: a row and a column, a position in each of two strings, or "items used so far" and "capacity left". The method doesn't change. The table just gets a second dimension.

> **Haven't done Week 7 DP yet?** You need the four questions from it. For every DP problem, say them **before** you code:
> 1. **State:** what does `dp[...]` mean, in one English sentence? ("`dp[i]` = the most money I can rob from the first `i` houses.")
> 2. **Transition:** how is one cell built from smaller ones? ("rob house `i` or skip it: `dp[i] = max(dp[i-1], dp[i-2] + nums[i-1])`")
> 3. **Base case:** the smallest cells you can fill without the formula (`dp[0] = 0`).
> 4. **Order:** fill the cells so that whatever a cell needs is already filled (left to right, here).
>
> Recursion + memo (top-down) and a table (bottom-up) are the same answer. Write whichever you can explain; the table is usually shorter and has no recursion-depth risk.

---

## 1. Grid DP (#62, #64, #221)

### The shape
"A robot moves only **right or down** from the top-left to the bottom-right. Count the paths / find the cheapest path."

- **State:** `dp[r][c]` = the answer for reaching cell `(r, c)`.
- **Transition:** you can enter `(r, c)` only from above `(r-1, c)` or from the left `(r, c-1)`.
  - Count paths (#62): `dp[r][c] = dp[r-1][c] + dp[r][c-1]`
  - Cheapest path (#64): `dp[r][c] = grid[r][c] + min(dp[r-1][c], dp[r][c-1])`
- **Base case:** the first row and the first column have only one way in (all from the left, or all from above).
- **Order:** row by row, left to right. Both cells you need (above, left) are already done.

```java
// #64 Minimum Path Sum
int minPathSum(int[][] grid) {
    int R = grid.length, C = grid[0].length;
    int[][] dp = new int[R][C];
    for (int r = 0; r < R; r++) {
        for (int c = 0; c < C; c++) {
            if (r == 0 && c == 0)  dp[r][c] = grid[0][0];
            else if (r == 0)       dp[r][c] = dp[r][c-1] + grid[r][c];   // only from the left
            else if (c == 0)       dp[r][c] = dp[r-1][c] + grid[r][c];   // only from above
            else                   dp[r][c] = Math.min(dp[r-1][c], dp[r][c-1]) + grid[r][c];
        }
    }
    return dp[R-1][C-1];
}
```
Trace `[[1,3,1],[1,5,1],[4,2,1]]`:

| | c=0 | c=1 | c=2 |
|---|---|---|---|
| r=0 | 1 | 4 | 5 |
| r=1 | 2 | 7 | 6 |
| r=2 | 6 | 8 | **7** |

Answer 7 (1 → 3 → 1 → 1 → 1). Time and space O(R × C).

**Why not BFS or Dijkstra from Week 6?** Dijkstra works too, but it's O(RC log RC). Because moves only go right/down, there are **no cycles**, so a simple fill order exists and DP is cheaper. Say this sentence in the interview; it shows you know why DP applies: **DP needs an order with no cycles.**

### #62 Unique Paths, a number to check
A 3 × 7 grid has **28** paths. (Every path is 2 downs and 6 rights in some order: C(8, 2) = 28. Nice for checking your table, not needed for the code.) For m, n ≤ 100 the answer fits in `int` by the problem's promise (≤ 2×10⁹).

### #221 Maximal Square: the "min of three" cell
- **State:** `dp[r][c]` = the side of the biggest all-`'1'` square whose **bottom-right corner** is `(r, c)`.
- **Transition:** if the cell is `'1'`: `dp[r][c] = 1 + min(dp[r-1][c], dp[r][c-1], dp[r-1][c-1])`. If it's `'0'`: 0.
- **Why the min:** a square of side `k` ending here needs a square of side `k-1` ending above, one ending to the left, and one ending diagonally up-left. The smallest of the three limits you.

```
matrix          dp
1 0 1 0 0       1 0 1 0 0
1 0 1 1 1       1 0 1 1 1
1 1 1 1 1       1 1 1 2 2
1 0 0 1 0       1 0 0 1 0
```
Biggest side 2 → return the **area**, 4. (Classic slip: returning the side.)

---

## 2. Two strings, one table (#1143, #72, #97)

### The shape
Any problem that compares or combines **two strings** `a` (length n) and `b` (length m):
- **State:** `dp[i][j]` = the answer for the **first `i` letters of `a`** and the **first `j` letters of `b`**.
- The table is `(n+1) × (m+1)`. Row 0 and column 0 mean "an empty prefix". **That extra row and column are the base case**, and they remove all the `i-1 < 0` special cases.
- `a[i-1]` (in Java: `a.charAt(i - 1)`) is the `i`-th letter (the table is shifted by one from the string). Say this out loud; it's the most common bug.
- **Order:** row by row, left to right. Every cell looks only at up, left, and up-left.

### #1143 Longest Common Subsequence
- **Transition:**
  - last letters equal (`a[i-1] == b[j-1]`): they can be the last letter of the common subsequence → `dp[i][j] = dp[i-1][j-1] + 1`
  - different: one of them is not used → `dp[i][j] = max(dp[i-1][j], dp[i][j-1])`
- **Base:** row 0 and column 0 are 0 (nothing in common with an empty string).

`a = "abcde"`, `b = "ace"`:

| | "" | a | c | e |
|---|---|---|---|---|
| "" | 0 | 0 | 0 | 0 |
| a | 0 | 1 | 1 | 1 |
| b | 0 | 1 | 1 | 1 |
| c | 0 | 1 | 2 | 2 |
| d | 0 | 1 | 2 | 2 |
| e | 0 | 1 | 2 | **3** |

```java
int longestCommonSubsequence(String a, String b) {
    int n = a.length(), m = b.length();
    int[][] dp = new int[n + 1][m + 1];          // starts as all zeros: the base case is done
    for (int i = 1; i <= n; i++)
        for (int j = 1; j <= m; j++)
            dp[i][j] = (a.charAt(i-1) == b.charAt(j-1)) ? dp[i-1][j-1] + 1
                                                        : Math.max(dp[i-1][j], dp[i][j-1]);
    return dp[n][m];
}
```
O(n × m) time and space. n, m ≤ 1000 → 10⁶ cells, fine.

### #72 Edit Distance: three operations = three neighbours
Turn `a` into `b` with the fewest **insert / delete / replace** operations.
- **State:** `dp[i][j]` = fewest operations to turn the first `i` letters of `a` into the first `j` letters of `b`.
- **Base:** `dp[i][0] = i` (delete all `i` letters), `dp[0][j] = j` (insert all `j` letters).
- **Transition:**
  - last letters equal: nothing to do for them → `dp[i][j] = dp[i-1][j-1]`
  - otherwise `1 +` the smallest of:
    - `dp[i-1][j-1]`: **replace** `a[i-1]` with `b[j-1]`
    - `dp[i-1][j]`: **delete** `a[i-1]`
    - `dp[i][j-1]`: **insert** `b[j-1]` at the end

`"horse"` → `"ros"`:

| | "" | r | o | s |
|---|---|---|---|---|
| "" | 0 | 1 | 2 | 3 |
| h | 1 | 1 | 2 | 3 |
| o | 2 | 2 | 1 | 2 |
| r | 3 | 2 | 2 | 2 |
| s | 4 | 3 | 3 | 2 |
| e | 5 | 4 | 4 | **3** |

Answer 3 (replace h → r, delete r, delete e). If you can't remember which neighbour is insert and which is delete, don't memorize it: **ask "what's left to do after this operation?"** After deleting `a`'s last letter, you still have to turn `a[0..i-2]` into `b[0..j-1]`, which is `dp[i-1][j]`.

### #97 Interleaving String
Can `s3` be made by weaving `s1` and `s2` together, keeping each one's letter order?
- First check `s1.length() + s2.length() == s3.length()`; if not, return false.
- **State:** `dp[i][j]` = can the first `i + j` letters of `s3` be made from the first `i` of `s1` and the first `j` of `s2`?
- **Transition:** the last letter `s3[i+j-1]` came from `s1` or from `s2`:
  `dp[i][j] = (dp[i-1][j] && s1[i-1] == s3[i+j-1]) || (dp[i][j-1] && s2[j-1] == s3[i+j-1])`
- **Base:** `dp[0][0] = true`; fill row 0 and column 0 with the same formula (only one of the two parts applies).

Why not two pointers? With `s1 = "ab"`, `s2 = "ac"`, `s3 = "acab"`, a greedy "take from `s1` if it matches" takes `s1`'s `a` first and gets stuck. When both strings offer the same letter, you need to try both, and DP remembers both outcomes.

---

## 3. Knapsack: pick items under a limit (#416, #494, #518)

### The shape
Items with a size (and sometimes a value), and a limit. You decide for each item: take it or not.
- **0/1 knapsack:** each item at most **once** (#416, #494).
- **Unbounded knapsack:** each item **as many times as you like** (#518, and last week's #322 Coin Change).

The 2-D table: `dp[i][s]` = the answer using only the first `i` items, for sum/capacity `s`.
- skip item `i`: `dp[i-1][s]`
- take it once (0/1): `dp[i-1][s - size]`, from the row **before** this item
- take it again (unbounded): `dp[i][s - size]`, from **this** item's row, which may already contain it

### One row, and why the loop direction matters
Every row only reads the row above, so one 1-D array is enough. Then the **loop direction** decides which row you're reading:

```java
// 0/1 (dp is boolean[]): each number once. s goes DOWN.
for (int x : nums)
    for (int s = target; s >= x; s--)
        dp[s] = dp[s] || dp[s - x];       // dp[s - x] is still the OLD value (this x not used yet)

// unbounded (dp is a counting array): each coin many times. s goes UP.
for (int c : coins)
    for (int s = c; s <= amount; s++)
        dp[s] += dp[s - c];               // dp[s - c] may already include this coin, that's allowed
```
**Going down** means `dp[s - x]` (a smaller index) hasn't been touched for this item yet, so it still means "without `x`". **Going up**, it has been updated already, so `x` can be used again.

See the bug for yourself: can `[1, 2, 5]` make the sum 4 using each number once? The true answer is **no** (the possible sums are 0, 1, 2, 3, 5, 6, 7, 8). With the 0/1 loop going **up**, `dp[4]` comes out `true`, because the 1 got used four times. That's the whole difference between the two kinds, in one loop.

### #416 Partition Equal Subset Sum
"Split into two groups with equal sums" = "is there a subset that sums to `total / 2`?"
- If `total` is odd → false straight away.
- **State:** `dp[s]` = can some of the numbers seen so far sum to exactly `s`?
- **Base:** `dp[0] = true` (take nothing).
- 0/1 → `s` goes down. O(n × total/2): 200 numbers × 10⁴ = 2×10⁶.

### #494 Target Sum: turn it into #416
Put `+` or `-` in front of each number to reach `target`. Call the `+` group P and the `-` group N:
`sum(P) - sum(N) = target` and `sum(P) + sum(N) = total` → add them: **`sum(P) = (total + target) / 2`**.
So: count the subsets that sum to `(total + target) / 2`. Same 0/1 loop, but `dp[s] += dp[s - x]` (counting, not true/false), and `dp[0] = 1`.
Check first: if `abs(target) > total` or `(total + target)` is odd → 0.
`[1,1,1,1,1]`, target 3 → P must sum to 4 → choose which 4 of the 5 ones: **5** ways.

### #518 Coin Change II: count combinations
Count the ways to make `amount` (unlimited coins). `dp[0] = 1`, coins in the **outer** loop, `s` going **up**.
`amount = 5`, `coins = [1, 2, 5]` → `dp` = `[1, 1, 2, 2, 3, 4]` → **4** ways (5, 2+2+1, 2+1+1+1, 1+1+1+1+1).

**The trap:** if you swap the loops (amount outside, coins inside), you count **orders**: 1+2 and 2+1 become two different ways, and you get 9 instead of 4. Coins outside means each combination is built in one fixed coin order, so it's counted once. Be ready to explain this; it's the follow-up interviewers ask.

### Overflow
Counting problems grow fast. LeetCode promises #518's answer fits in a signed 32-bit int, but the **middle** values of `dp` don't always; use a `long[]` if you're not sure (or say "I'd check the constraints"). For #416 (`boolean`) there's nothing to overflow.

---

## 4. Palindromes (#5, #647)

### Expand around the center (learn this one first)
Every palindrome has a center: a letter (odd length, "aba") or a gap between two letters (even length, "abba"). A string of length n has **2n − 1** centers. From each, grow outwards while the two ends match.

```java
// returns how many palindromes have this center; also gives you the longest one
int expand(String s, int l, int r) {
    int count = 0;
    while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) {
        count++;          // s[l..r] is a palindrome
        l--; r++;
    }
    return count;
}
// #647: for each i: total += expand(s, i, i) + expand(s, i, i + 1);
```
- #647 Palindromic Substrings: add up the counts. `"aaa"` → 6 (a, a, a, aa, aa, aaa).
- #5 Longest Palindromic Substring: remember the widest `[l+1, r-1]` you reached.
- Time O(n²) (n centers × up to n steps), space **O(1)**. That's better than the table below, which is why most people code this one.

### The DP way (know it, so you can say why you didn't use it)
- **State:** `isPal[i][j]` = is `s[i..j]` a palindrome?
- **Transition:** `isPal[i][j] = (s[i] == s[j]) && (j - i < 2 || isPal[i+1][j-1])`
- **Order:** `isPal[i][j]` needs `isPal[i+1][j-1]`, a **shorter** piece that starts **later**. So fill by increasing length, or `i` from n-1 down to 0. Filling `i` upwards is the classic bug: you'd read cells that aren't filled yet.
- O(n²) time **and** O(n²) space.

---

## 5. A few states per step: #309 Stock with Cooldown

Sometimes the "second dimension" is a small **status** instead of a second index. In #309, on each day you're in one of three situations:
- `hold`: you own a share,
- `sold`: you sold today (so tomorrow is a cooldown),
- `rest`: you own nothing and are free to buy.

Each is the best profit so far in that situation. Day by day, with the old values on the right-hand side:
```
new hold = max(hold, rest - price)     // keep holding, or buy today (only from rest)
new sold = hold + price                // sell today
new rest = max(rest, sold)             // stay free, or yesterday's sale finished its cooldown
```
Start: `hold = -infinity` (you can't own a share before day 1), `sold = -infinity`, `rest = 0`. Answer: `max(sold, rest)`. `[1,2,3,0,2]` → 3 (buy 1, sell 2, cooldown, buy 0, sell 2). Draw the three states as circles with arrows between them; interviewers like that picture, and it makes the transitions easy to say.

Update all three from the **old** values (compute into new variables, then assign). Updating `hold` first and then using the new `hold` in `sold` lets you buy and sell on the same day.

---

## 6. Saving space: one row instead of a table

If `dp[i][...]` only reads row `i-1`, keep one row (or two). Interviewers often ask "can you do better on space?" after a 2-D answer.
- **Grid DP (#62, #64):** `dp[c]` before you update it is "the cell above"; `dp[c-1]` after it's updated is "the cell to the left". One row, O(C) space.
- **LCS / Edit Distance:** the cell needs up-left (`dp[i-1][j-1]`) too, which one row overwrites. Keep it in a variable `prev` before you overwrite `dp[j]`:
```java
// LCS with one row
int[] dp = new int[m + 1];
for (int i = 1; i <= n; i++) {
    int prev = 0;                       // dp[i-1][0]
    for (int j = 1; j <= m; j++) {
        int temp = dp[j];               // dp[i-1][j], about to be overwritten
        dp[j] = (a.charAt(i-1) == b.charAt(j-1)) ? prev + 1 : Math.max(dp[j], dp[j-1]);
        prev = temp;                    // becomes "up-left" for the next j
    }
}
```
- **Knapsack:** already one row (§3), as long as the loop direction is right.

In an interview: **write the 2-D version first**, make sure it works, then offer the one-row version. Don't start with the optimised one; it's where the bugs hide.

---

## 7. Stretch only: interval DP (#312 Burst Balloons)

Optional, for Sunday's stretch problem. Some problems are about a **range** `[l, r]` and are built from smaller ranges inside it.
- **State:** `dp[l][r]` = the most coins from bursting every balloon strictly between `l` and `r` (pad the array with a 1 at each end).
- **The trick:** don't think about which balloon you burst **first** (that changes the neighbours of everything else). Think about which balloon `k` you burst **last** in `(l, r)`. When it goes, its neighbours are exactly `l` and `r`, so it pays `nums[l] × nums[k] × nums[r]`, plus `dp[l][k] + dp[k][r]` for the two sides, which are independent.
- **Order:** by increasing length of `r - l`. O(n³), n ≤ 300 → 2.7×10⁷, fine.

---

## Which DP? (say this in step 2 of the checklist)

| The question says | State | Watch out for |
|---|---|---|
| grid, move only right/down, count/cheapest | `dp[r][c]` | first row/column base; obstacles = 0 |
| biggest square of 1s | `dp[r][c]` = side ending here | return side² |
| two strings: common, convert, match, interleave | `dp[i][j]` on prefixes, size (n+1)×(m+1) | `a[i-1]` is the i-th letter |
| subset reaching a sum, each item once | 0/1 knapsack, `dp[s]` | `s` goes **down** |
| unlimited coins/items | unbounded knapsack | `s` goes **up**; coins outside = combinations |
| +/− signs to reach a target | turn into subset sum `(total+target)/2` | parity and `abs(target) > total` |
| palindromic substrings | expand around 2n−1 centers | even-length centers |
| buy/sell with rules (cooldown, fee) | a few states per day | update from old values |
| best way to split a range | `dp[l][r]`, try the last/middle `k` | fill by length |

## Mixed timed sets (Sat and Sun)

From Saturday you also do two **mixed sets**: 2 unseen problems, 60 minutes, no notes. The topic isn't given, the same as in a real round and in the midterm. The first job is to **name the pattern** in step 2 of the checklist ("sliding window, because …"). Use the "Which tool?" tables from Weeks 2–8 as your memory, not as something to open during the set.

## Cheat sheet
- Four questions first: **state** (one sentence), **transition**, **base case**, **order**.
- Two strings → `(n+1) × (m+1)` table, row/column 0 = empty prefix.
- Edit distance: up-left = replace, up = delete, left = insert; equal letters = up-left for free.
- 0/1 knapsack: capacity loop **down**. Unbounded: **up**. Count combinations: items outside.
- Palindromes: expand around centers, O(n²) time, O(1) space.
- Space: one row; save `dp[i-1][j-1]` in `prev` before overwriting.
- DP needs a fill order with **no cycles**. If moves can go in all 4 directions, it's a graph problem (Week 6), not DP.
