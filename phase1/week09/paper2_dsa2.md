# Midterm Paper 2: DSA-2 (60 minutes, 1 medium + 1 medium-hard)

> ## ⛔ STOP: open this only on **Wed, Mar 24**, when the timer starts.
> Better: tell Claude **"start midterm paper 2"**.

&nbsp;

&nbsp;

&nbsp;

&nbsp;

&nbsp;

## Rules
- **60 minutes for both.** Suggested: ~25 minutes on Problem 1, ~35 on Problem 2. You may do them in any order.
- **C++.** Same before-you-code checklist as every week: questions → approach + why → complexity with the number → code → trace.
- You can sit this one alone. Write your answers (questions, approach, complexity, code) in a file, then self-grade with the key. If you do it with me, I'll be the interviewer.
- At 60 minutes, stop. Note where you got to.

---

## Problem 1: Longest String Chain (LeetCode #1048, Medium)

You're given an array `words` of lowercase English words.

`wordA` is a **predecessor** of `wordB` if you can insert **exactly one** letter **anywhere** in `wordA`, without changing the order of the other letters, to get `wordB`.
- `"abc"` is a predecessor of `"abac"` (insert `a` after `b`).
- `"cba"` is **not** a predecessor of `"bcad"` (the order changes).

A **word chain** is a sequence `[w1, w2, ..., wk]` with `k >= 1` where each word is a predecessor of the next. A single word is a chain of length 1.

Return the length of the **longest** word chain you can build using words from `words` (in any order you like).

```
Example 1: words = ["a","b","ba","bca","bda","bdca"]           → 4   (a → ba → bda → bdca)
Example 2: words = ["xbc","pcxbcf","xb","cxbc","pcxbc"]        → 5   (xb → xbc → cxbc → pcxbc → pcxbcf)
Example 3: words = ["abcd","dbqca"]                            → 1
```
Constraints: `1 <= words.length <= 1000`, `1 <= words[i].length <= 16`, only lowercase letters.

```cpp
int longestStrChain(vector<string>& words);
```

---

## Problem 2: Shortest Bridge (LeetCode #934, Medium, the harder one)

You're given an `n x n` grid of `0` (water) and `1` (land). An **island** is a group of `1`s connected up/down/left/right. The grid contains **exactly two** islands.

You may change `0`s into `1`s to join the two islands into one. Return the **smallest number of `0`s** you must flip.

```
Example 1: grid = [[0,1],
                   [1,0]]                       → 1

Example 2: grid = [[0,1,0],
                   [0,0,0],
                   [0,0,1]]                     → 2

Example 3: grid = [[1,1,1,1,1],
                   [1,0,0,0,1],
                   [1,0,1,0,1],
                   [1,0,0,0,1],
                   [1,1,1,1,1]]                 → 1
```
Constraints: `2 <= n <= 100`, `grid[i][j]` is `0` or `1`, there are exactly two islands.

```cpp
int shortestBridge(vector<vector<int>>& grid);
```

---

**Seen one of these before?** Say so; the key has a backup for each slot.

---

<details><summary>🔑 Answer key + rubric (open only after the 60 minutes)</summary>

## Marking (out of 2)

| Per problem | Marks |
|---|---|
| Correct, optimal, checklist steps 1–3 without prompting | **1** |
| Correct and optimal, but a step was missing **or** one hint needed **or** finished after the bell | **0.5** |
| Right idea, code doesn't work on the examples / brute force only | **0.25** |
| Not reached / wrong idea | 0 |

**Pass bar: 1.5 / 2**: one problem fully, the other at least 0.5.

---

## Problem 1: Longest String Chain

**Good questions:** Can words repeat? (Treat duplicates as one; they can't extend each other since the length must grow by exactly 1.) Is one word alone a chain? (Yes → answer ≥ 1.) Do I return the chain or its length? (Length.)

**Approach (1-D DP, Week 7, like #300 LIS but with a hash map):**
- A predecessor is always **exactly one letter shorter**. So **sort the words by length**: every possible predecessor of a word comes before it.
- `dp[w]` = length of the longest chain that **ends** at `w`. Start `dp[w] = 1`.
- For each word, try **deleting each letter** (at most 16 ways). If the result `p` is in the map, `dp[w] = max(dp[w], dp[p] + 1)`.
- Answer = the largest `dp[w]`.

**Why delete, not insert?** Inserting tries 26 letters × 17 positions per word; deleting tries ≤ 16, and the word you get must already be in the map if it's useful. Same chains, far less work. This is the "look backwards at a few candidates" trick of #139 Word Break.

**Why it works:** the chain ending at `w` is (best chain ending at one of its predecessors) + `w`. Sorting by length guarantees each predecessor's `dp` is final before `w` is processed: that's the DP order question from Week 7 ("what must be computed first?").

**Complexity:** N = 1000 words, L = 16. Sort O(N log N); each word makes L deletions, each builds a string of length L and hashes it: O(N · L²) ≈ 1000 × 256 = 2.6×10⁵. Space O(N · L) for the map.

```cpp
int longestStrChain(vector<string>& words) {
    sort(words.begin(), words.end(),
         [](const string& a, const string& b) { return a.size() < b.size(); });
    unordered_map<string, int> dp;           // word -> longest chain ending at it
    int best = 1;
    for (const string& w : words) {
        int cur = 1;
        for (int i = 0; i < (int)w.size(); i++) {
            string prev = w.substr(0, i) + w.substr(i + 1);   // delete letter i
            auto it = dp.find(prev);
            if (it != dp.end()) cur = max(cur, it->second + 1);
        }
        dp[w] = cur;
        best = max(best, cur);
    }
    return best;
}
```
Trace example 1 (sorted: a, b, ba, bca, bda, bdca): a=1, b=1, ba: delete b → "a" (1) or a → "b" (1) → 2. bca: "ca","ba"(2),"bc" → 3. bda: "ba" → 3. bdca: "dca","bca"(3),"bda"(3),"bdc" → 4. ✓

**Common mistakes:** not sorting (a word is processed before its predecessor); comparing every pair of words with an "is predecessor" check: O(N² · L) = 1.6×10⁷ (still passes here; give it 0.5 unless you said why and named the faster way); returning `dp` of the last word instead of the maximum.

**Interviewer follow-up:** "Print the chain." → store, for each word, which predecessor gave its best `dp`; walk back from the best word.

**Backup (if you've seen #1048):** #368 Largest Divisible Subset (Medium): sort, `dp[i]` = longest subset ending at `nums[i]` where each divides the next; O(n²), and keep a parent array to return the subset itself. `[1,2,4,8]` → `[1,2,4,8]`.

---

## Problem 2: Shortest Bridge

**Good questions:** Are there always exactly two islands? (Yes.) 4-directional? (Yes.) Can I modify the grid? (Say: "I'll mark the first island with a 2; if that's not allowed I'll use a visited array.")

**Approach (two Week 6 tools glued together):**
1. **Find the first island**: scan for any `1`, then DFS/BFS from it and mark **all** its cells (e.g. set them to `2`). Push every one of them into a queue.
2. **Multi-source BFS from the whole first island**, level by level, over water. Level `d` = cells that need `d` flips to reach. The **first time** BFS steps onto a `1` (a cell of the second island), the current level is the answer.

**Why it works:** the number of `0`s you flip on a path from island A to island B = the number of water cells on it. BFS from every cell of A at once explores water in order of "how many water cells from A", so the first time it touches B, it has used the fewest flips possible. (Same "super source" idea as Rotting Oranges.)

**Why the first step matters:** BFS from **one** cell of island A gives the wrong answer: A's own cells would count as steps. You need all of A at level 0.

**Complexity:** O(n²) time and space: 10⁴ cells, each marked once by the DFS and pushed at most once by the BFS → about 2×4×10⁴ neighbour checks. DFS depth could reach 10⁴ (an island that snakes across the grid): mention that, or use an explicit stack / BFS for step 1.

```cpp
int shortestBridge(vector<vector<int>>& grid) {
    int n = grid.size();
    int dr[4] = {-1, 1, 0, 0}, dc[4] = {0, 0, -1, 1};
    queue<pair<int,int>> q;

    // 1. find one cell of the first island, then mark the whole island as 2
    int sr = -1, sc = -1;
    for (int r = 0; r < n && sr == -1; r++)
        for (int c = 0; c < n; c++)
            if (grid[r][c] == 1) { sr = r; sc = c; break; }

    stack<pair<int,int>> st;                // explicit-stack DFS: no deep recursion
    st.push({sr, sc});
    grid[sr][sc] = 2;
    while (!st.empty()) {
        auto [r, c] = st.top(); st.pop();
        q.push({r, c});                     // every cell of island A starts the BFS
        for (int k = 0; k < 4; k++) {
            int nr = r + dr[k], nc = c + dc[k];
            if (nr < 0 || nr >= n || nc < 0 || nc >= n || grid[nr][nc] != 1) continue;
            grid[nr][nc] = 2;
            st.push({nr, nc});
        }
    }

    // 2. multi-source BFS over water, one level = one more flip
    int flips = 0;
    while (!q.empty()) {
        int size = q.size();
        for (int i = 0; i < size; i++) {
            auto [r, c] = q.front(); q.pop();
            for (int k = 0; k < 4; k++) {
                int nr = r + dr[k], nc = c + dc[k];
                if (nr < 0 || nr >= n || nc < 0 || nc >= n) continue;
                if (grid[nr][nc] == 1) return flips;    // reached island B
                if (grid[nr][nc] == 0) {
                    grid[nr][nc] = 2;                   // mark on push
                    q.push({nr, nc});
                }
            }
        }
        flips++;
    }
    return -1;                                          // never happens: two islands guaranteed
}
```
Trace example 2: A = {(0,1)}. Level 0 pops (0,1): pushes (1,1), (0,0), (0,2); none of its neighbours is a 1. flips = 1. Level 1 pops (1,1): pushes (2,1), (1,0), (1,2); (0,0) and (0,2) find only marked cells. flips = 2. Level 2 pops (2,1): its right neighbour (2,2) is a 1 → return **2**. ✓ (Example 1: level 0 pushes (1,1), (0,0); flips = 1; level 1 pops (1,1), sees (1,0) = 1 → return 1. ✓)

**Common mistakes:** BFS from a single cell of island A; the `break` only leaving the inner loop (then the scan keeps going and picks a cell of the other island: the `&& sr == -1` guard above is the fix); returning `flips + 1` or `flips - 1` (check it on example 1: the answer is 1, and the first level that sees B is after one `flips++`); marking on pop.

**Interviewer follow-up:** "There are k islands; join island 0 to the nearest other one." → same BFS, stop at the first cell that's land but **not** island 0 (label the islands first with DFS or Union-Find).

**Backup (if you've seen #934):** #1514 Path with Maximum Probability (Medium, harder end): undirected graph, each edge has a success probability; return the highest probability of getting from `start` to `end`. Dijkstra with a **max**-heap and `*` instead of `+` (Week 6 "same skeleton, different distance"). Example: `n = 3, edges = [[0,1],[1,2],[0,2]], succProb = [0.5,0.5,0.2], start 0, end 2` → `0.25`.

</details>
