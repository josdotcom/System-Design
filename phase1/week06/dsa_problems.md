# Week 6 Problems (17 + 1 stretch)

Status: `✅` solved alone (**including** checklist steps 1–3 without being asked) · `🟡` needed a hint or a prompt · `R` read the solution (re-solve in 2 days, add it to the tracker's re-solve queue)
Time limits: E 15m · M 25m · H 40m.

| # | Problem | Diff | Pattern | Day | Status | Time | Notes |
|---|---|---|---|---|---|---|---|
| 733 | [Flood Fill](https://leetcode.com/problems/flood-fill/) | E | DFS from one cell; watch "new colour == old colour" | Mon | | | |
| 200 | [Number of Islands](https://leetcode.com/problems/number-of-islands/) ⭐ | M | outer loop + DFS/BFS per unvisited land cell | Mon | | | |
| 695 | [Max Area of Island](https://leetcode.com/problems/max-area-of-island/) | M | DFS returns the size of its piece | Mon | | | |
| 994 | [Rotting Oranges](https://leetcode.com/problems/rotting-oranges/) ⭐ | M | multi-source BFS by levels, count fresh | Tue | | | |
| 133 | [Clone Graph](https://leetcode.com/problems/clone-graph/) ⭐ | M | map original → copy, also the visited set | Tue | | | |
| 130 | [Surrounded Regions](https://leetcode.com/problems/surrounded-regions/) | M | DFS from the border O's first, flip the rest | Wed | | | |
| 127 | [Word Ladder](https://leetcode.com/problems/word-ladder/) ⭐ | H | BFS over words; neighbours = change one letter | Wed | | | |
| 207 | [Course Schedule](https://leetcode.com/problems/course-schedule/) ⭐ | M | Kahn's: processed == n? | Thu | | | |
| 210 | [Course Schedule II](https://leetcode.com/problems/course-schedule-ii/) ⭐ | M | Kahn's order; edge b → a | Thu | | | |
| 547 | [Number of Provinces](https://leetcode.com/problems/number-of-provinces/) | M | DSU (or DFS) on an adjacency matrix | Fri | | | |
| 684 | [Redundant Connection](https://leetcode.com/problems/redundant-connection/) ⭐ | M | DSU: the edge whose `unite` fails | Fri | | | |
| 417 | [Pacific Atlantic Water Flow](https://leetcode.com/problems/pacific-atlantic-water-flow/) | M | BFS/DFS **from each ocean** uphill, intersect | Sat | | | |
| 743 | [Network Delay Time](https://leetcode.com/problems/network-delay-time/) ⭐ | M | Dijkstra; answer = max dist (or -1) | Sat | | | |
| 1631 | [Path With Minimum Effort](https://leetcode.com/problems/path-with-minimum-effort/) | M | Dijkstra with `max` instead of `+` | Sat | | | |
| 721 | [Accounts Merge](https://leetcode.com/problems/accounts-merge/) | M | DSU over accounts that share an email | Sat | | | |
| 787 | [Cheapest Flights Within K Stops](https://leetcode.com/problems/cheapest-flights-within-k-stops/) | M | Bellman-Ford k+1 rounds on a copy | Sun | | | |
| 1584 | [Min Cost to Connect All Points](https://leetcode.com/problems/min-cost-to-connect-all-points/) | M | MST: Prim O(n²) | Sun | | | |
| 778 | [Swim in Rising Water](https://leetcode.com/problems/swim-in-rising-water/) 🏋️ | H | Dijkstra on max cell height | Sun (stretch) | | | |

⭐ = asked very often, so make sure you can do it cold.

**No redo is scheduled this week.** The overdue redos (#155, #560, #567, #424) are in the backlog at the end of the README, at the top of the suggested order.

**Before coding, say these three things** (they're steps 1–2 of the checklist this week):
1. **What are the nodes and what are the edges?** ("Each cell is a node, edges go to the 4 neighbours." "Each word is a node, an edge joins words one letter apart.")
2. **Directed or undirected? Weighted or not?** (This decides BFS vs Dijkstra and how you fill the adjacency list.)
3. **Which tool, and why** (the table at the end of `dsa_notes.md`).

**Self-check at the end of the week:**
1. #994 and #200 both walk a grid. Why is #994 BFS and not DFS?
2. #207 and #684 both look for a cycle. Why is one Kahn's and the other Union-Find? (Hint: directed vs undirected.)
3. #743 and #1631 use the same Dijkstra code. Which single line is different, and why is Dijkstra still correct with it?
4. In #787, why does plain Dijkstra (smallest price first) fail? Give a tiny graph where it does.
