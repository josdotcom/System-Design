# Week 7 Problems (14 + 1 stretch), lighter week

Status: `✅` solved alone (**including** checklist steps 1–3 without being asked) · `🟡` needed a hint or a prompt · `R` read the solution (re-solve in 2 days, add it to the tracker's re-solve queue)
Time limits: E 15m · M 25m · H 40m.

| # | Problem | Diff | Pattern | Day | Status | Time | Notes |
|---|---|---|---|---|---|---|---|
| 78 | [Subsets](https://leetcode.com/problems/subsets/) ⭐ | M | take it / skip it, one branch each | Mon | | | |
| 46 | [Permutations](https://leetcode.com/problems/permutations/) ⭐ | M | `used[]` array, pick any unused next | Mon | | | |
| 39 | [Combination Sum](https://leetcode.com/problems/combination-sum/) ⭐ | M | start index; reuse allowed → recurse with `i`, not `i+1` | Tue | | | |
| 90 | [Subsets II](https://leetcode.com/problems/subsets-ii/) | M | sort, then skip a duplicate **at the same level** | Tue | | | |
| 17 | [Letter Combinations of a Phone Number](https://leetcode.com/problems/letter-combinations-of-a-phone-number/) ⭐ | M | one level per digit, one branch per letter | Wed | | | |
| 79 | [Word Search](https://leetcode.com/problems/word-search/) ⭐ | M | grid DFS, mark the cell, **unmark on the way back** | Wed | | | |
| 70 | [Climbing Stairs](https://leetcode.com/problems/climbing-stairs/) ⭐ | E | `dp[i] = dp[i-1] + dp[i-2]` | Thu | | | |
| 198 | [House Robber](https://leetcode.com/problems/house-robber/) ⭐ | M | rob this one or skip it: `max(dp[i-1], dp[i-2] + x)` | Thu | | | |
| 213 | [House Robber II](https://leetcode.com/problems/house-robber-ii/) | M | circle → run #198 twice (without first / without last) | Fri | | | |
| 322 | [Coin Change](https://leetcode.com/problems/coin-change/) ⭐ | M | `dp[amount]` = fewest coins; unreachable = a big value | Sat | | | |
| 300 | [Longest Increasing Subsequence](https://leetcode.com/problems/longest-increasing-subsequence/) ⭐ | M | `dp[i]` = longest **ending at i**, O(n²) | Sat | | | |
| 139 | [Word Break](https://leetcode.com/problems/word-break/) ⭐ | M | `dp[i]` = can the first i letters be split? | Sat | | | |
| 91 | [Decode Ways](https://leetcode.com/problems/decode-ways/) | M | like #70, but each step has a condition ('0', ≤ 26) | Sun | | | |
| 131 | [Palindrome Partitioning](https://leetcode.com/problems/palindrome-partitioning/) | M | backtracking: cut after every palindrome prefix | Sun | | | |
| 51 | [N-Queens](https://leetcode.com/problems/n-queens/) 🏋️ | H | one queen per row; 3 sets for columns and diagonals | Sun (stretch) | | | |

⭐ = asked very often, so make sure you can do it cold.

**No redo is scheduled this week.**

**Before coding, say these things** (they're step 2 of the checklist this week):

*Backtracking (Mon–Wed, Sun #131):*
1. **What is one decision?** ("At index i: take nums[i] or skip it." "At this level: which unused number goes next?")
2. **When is a path finished?** (index == n, path size == n, remaining target == 0, every digit used)
3. **What do I undo on the way back?** (`path.remove(path.size() - 1)`, `used[i] = false`, put the grid letter back)

*DP (Thu–Sun):*
1. **The state in words:** "`dp[i]` = the most money from the first i houses." If you can't say it in one sentence, don't code yet.
2. **The transition:** how `dp[i]` is built from smaller answers, and **why those are the only choices**.
3. **The base case and the order:** what `dp[0]` (and maybe `dp[1]`) is, and which direction the loop runs.

**Self-check at the end of the week:**
1. #78 and #46 both use backtracking. Why is one 2ⁿ results and the other n! results? Write the count for n = 3 and n = 10.
2. In #39, what single change turns "each number can be used many times" into "each number at most once"? Which problem is that?
3. In #90, why is the duplicate skipped only when `i > start`? What breaks if you drop `i > start`?
4. #198 and #213: why can't one pass handle the circle? Why are two passes enough?
5. In #322, why is greedy (always take the biggest coin) wrong? Give coins and an amount where it fails.
