# Week 8 Problems (12 + 4 in two mixed sets + 1 stretch)

Status: `✅` solved alone (**including** checklist steps 1–3 without being asked) · `🟡` needed a hint or a prompt · `R` read the solution (re-solve in 2 days, add it to the tracker's re-solve queue)
Time limits: E 15m · M 25m · H 40m. Mixed sets: **60 minutes for the pair**, no notes.

| # | Problem | Diff | Pattern | Day | Status | Time | Notes |
|---|---|---|---|---|---|---|---|
| 62 | [Unique Paths](https://leetcode.com/problems/unique-paths/) ⭐ | M | grid DP: from above + from the left | Mon | | | |
| 64 | [Minimum Path Sum](https://leetcode.com/problems/minimum-path-sum/) | M | grid DP with `min`; first row/column base | Mon | | | |
| 1143 | [Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/) ⭐ | M | two-string table, (n+1)×(m+1) | Tue | | | |
| 72 | [Edit Distance](https://leetcode.com/problems/edit-distance/) ⭐ | M | three operations = three neighbours | Tue | | | |
| 416 | [Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/) ⭐ | M | 0/1 knapsack to total/2, loop **down** | Wed | | | |
| 494 | [Target Sum](https://leetcode.com/problems/target-sum/) | M | count subsets summing to (total+target)/2 | Wed | | | |
| 518 | [Coin Change II](https://leetcode.com/problems/coin-change-ii/) | M | unbounded, coins outside = combinations | Thu | | | |
| 5 | [Longest Palindromic Substring](https://leetcode.com/problems/longest-palindromic-substring/) ⭐ | M | expand around 2n−1 centers | Fri | | | |
| 647 | [Palindromic Substrings](https://leetcode.com/problems/palindromic-substrings/) | M | expand around centers, count | Sat | | | |
| 221 | [Maximal Square](https://leetcode.com/problems/maximal-square/) | M | 1 + min of three neighbours; return side² | Sat | | | |
| 97 | [Interleaving String](https://leetcode.com/problems/interleaving-string/) | M | `dp[i][j]` on prefixes of s1, s2 | Sat | | | |
| 309 | [Best Time to Buy and Sell Stock with Cooldown](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/) | M | 3 states per day: hold / sold / rest | Sun | | | |
| 438 | [Find All Anagrams in a String](https://leetcode.com/problems/find-all-anagrams-in-a-string/) | M | **Mixed set A**: name the pattern yourself | Sat | | | |
| 103 | [Binary Tree Zigzag Level Order Traversal](https://leetcode.com/problems/binary-tree-zigzag-level-order-traversal/) | M | **Mixed set A**: name the pattern yourself | Sat | | | |
| 394 | [Decode String](https://leetcode.com/problems/decode-string/) | M | **Mixed set B**: name the pattern yourself | Sun | | | |
| 1091 | [Shortest Path in Binary Matrix](https://leetcode.com/problems/shortest-path-in-binary-matrix/) | M | **Mixed set B**: name the pattern yourself | Sun | | | |
| 312 | [Burst Balloons](https://leetcode.com/problems/burst-balloons/) 🏋️ | H | interval DP: which balloon bursts **last** | Sun (stretch) | | | |

⭐ = asked very often, so make sure you can do it cold.

**Mixed sets** are a dress rehearsal for the midterm's DSA papers: start a 60-minute timer, open both problems, do the full checklist out loud for each (pretend I'm the interviewer), and don't open any notes. Write down when you finished each one. If one isn't done at 60 minutes, stop, write what's left, and then finish it without the timer (that one is a `🟡`).

**No redo is scheduled this week.** Anything you marked `R` in Week 7 comes first, before this week's problems.

**Before coding a DP problem, say these three things** (they're steps 1–2 of the checklist this week):
1. **The state in one sentence.** ("`dp[i][j]` = the fewest operations to turn the first `i` letters of `word1` into the first `j` letters of `word2`.")
2. **The transition, with the reason for each part.** ("If the last letters match, they cost nothing: up-left. Otherwise 1 + the min of replace (up-left), delete (up), insert (left).")
3. **The base case and the fill order.** ("Row 0 is `j` inserts, column 0 is `i` deletes. Row by row works because every cell only looks up and left.")

**Self-check at the end of the week:**
1. #416 and #518 both use a 1-D array over sums. Why does one loop go down and the other up? Give an input where the wrong direction gives a wrong answer.
2. #518 with the loops swapped counts something else. What does it count, and what does it return for `amount = 3`, `coins = [1, 2]`?
3. In #72, which neighbour is "insert" and why? Explain it with "what's left to do after this operation".
4. #5 can be solved with expand-around-center or a DP table. Same time, different space. Which is which, and which order must the table be filled in?
5. #64 is a "cheapest path in a grid". Why is DP enough here, when Week 6 needed Dijkstra for #1631 Path With Minimum Effort?
