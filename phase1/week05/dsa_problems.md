# Week 5 Problems (17 + 2 redos + 1 stretch)

Status: `✅` solved alone (**including** checklist steps 1–3 without being asked) · `🟡` needed a hint or a prompt · `R` read the solution (re-solve in 2 days, add it to the tracker's re-solve queue)
Time limits: E 15m · M 25m · H 40m.

| # | Problem | Diff | Pattern | Day | Status | Time | Notes |
|---|---|---|---|---|---|---|---|
| 1046 | [Last Stone Weight](https://leetcode.com/problems/last-stone-weight/) | E | max-heap, pop 2, push the difference | Mon | | | |
| 703 | [Kth Largest Element in a Stream](https://leetcode.com/problems/kth-largest-element-in-a-stream/) ⭐ | E | min-heap of size k; the top is the answer | Mon | | | |
| 215 | [Kth Largest Element in an Array](https://leetcode.com/problems/kth-largest-element-in-an-array/) ⭐ | M | min-heap of size k (quickselect = follow-up) | Mon | | | |
| 973 | [K Closest Points to Origin](https://leetcode.com/problems/k-closest-points-to-origin/) ⭐ | M | max-heap of size k on distance² | Tue | | | |
| 621 | [Task Scheduler](https://leetcode.com/problems/task-scheduler/) | M | greedy: the most frequent task sets the frame | Tue | | | |
| 295 | [Find Median from Data Stream](https://leetcode.com/problems/find-median-from-data-stream/) ⭐ | H | two heaps: max-heap low half, min-heap high half | Wed | | | |
| 560 | [Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/) (**redo**, 3rd try) | M | prefix sum + count map, `freq[0] = 1` | Wed | | | |
| 56 | [Merge Intervals](https://leetcode.com/problems/merge-intervals/) ⭐ | M | sort by start, extend or start a new one | Thu | | | |
| 57 | [Insert Interval](https://leetcode.com/problems/insert-interval/) | M | before / overlapping / after, 3 loops | Thu | | | |
| 435 | [Non-overlapping Intervals](https://leetcode.com/problems/non-overlapping-intervals/) | M | sort by end, keep the one that ends first | Thu | | | |
| 452 | [Minimum Number of Arrows to Burst Balloons](https://leetcode.com/problems/minimum-number-of-arrows-to-burst-balloons/) | M | sort by end, shoot at the end | Fri | | | |
| 55 | [Jump Game](https://leetcode.com/problems/jump-game/) ⭐ | M | greedy: farthest index reachable so far | Fri | | | |
| 567 | [Permutation in String](https://leetcode.com/problems/permutation-in-string/) (**redo**) | M | fixed window + count[26], then the `matches` counter | Sat | | | |
| 45 | [Jump Game II](https://leetcode.com/problems/jump-game-ii/) | M | greedy BFS by levels: current end, farthest | Sat | | | |
| 134 | [Gas Station](https://leetcode.com/problems/gas-station/) | M | tank goes negative → start after it | Sat | | | |
| 763 | [Partition Labels](https://leetcode.com/problems/partition-labels/) | M | last index of each letter, extend the end | Sat | | | |
| 208 | [Implement Trie (Prefix Tree)](https://leetcode.com/problems/implement-trie-prefix-tree/) ⭐ | M | node = 26 children + `isEnd` | Sat | | | |
| 211 | [Design Add and Search Words Data Structure](https://leetcode.com/problems/design-add-and-search-words-data-structure/) | M | trie + DFS that branches on `.` | Sun | | | |
| 23 | [Merge k Sorted Lists](https://leetcode.com/problems/merge-k-sorted-lists/) ⭐ | H | min-heap of the k current heads | Sun | | | |
| 212 | [Word Search II](https://leetcode.com/problems/word-search-ii/) 🏋️ | H | trie of the words + grid DFS, prune the trie | Sun (stretch) | | | |

⭐ = asked very often, so make sure you can do it cold.

**Redo rules (both are cold, 20 min, no notes):**
- **#560 (Wed):** third attempt. The same 3 bugs happened on Nov 13 and Dec 2 (`nums[i] - k` instead of `prefix - k`, never inserting into the map, no `freq[0] = 1`). Before coding, write these 3 lines as comments: *what goes in the map*, *what I look up*, *what the map starts with and why*.
- **#567 (Sat):** clean version first (build the first window, check, then `for r = m..n-1`: add `s2[r]`, remove `s2[r-m]`, check). Then the follow-up you chose to do here: keep a `matches` counter (how many of the 26 letters have equal counts) so each step is O(1) instead of O(26). Your open question: when `have[c]++` happens, which cases change `matches`, and how?

**Before coding, say which tool fits** (it's step 2 of the checklist this week):
1. "Top k / kth something" → heap of size **k**. Which kind (min or max), and why that one?
2. "Intervals" → sort first. By **start** or by **end**, and why?
3. "Greedy" → what's the choice I make at each step, and **why can't it be wrong**? (If you can't say why, try a counter-example before coding.)
4. "Many words, shared prefixes" → trie.

**Self-check at the end of the week:**
1. #703 and #973 both keep a heap of size k, but one is a min-heap and one is a max-heap. Why?
2. #56 sorts by start and #435 sorts by end. What goes wrong in #435 if you sort by start and keep the first one?
3. #208 stores 26 child pointers per node. What would you change if the words could contain any Unicode character?
