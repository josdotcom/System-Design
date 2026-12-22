# Week 6 DSA Notes: Graphs (BFS/DFS, Topological Sort, Union-Find, Dijkstra)

Graphs reuse things you already know: BFS is the level-by-level walk from Week 4 trees, and Dijkstra uses the Week 5 min-heap. The new part is that a graph can have **cycles**, so you must remember where you've already been.

---

## 1. Graph basics, DFS and BFS

### What a graph is
**Nodes** (vertices, V) joined by **edges** (E). Edges can be:
- **undirected** (friendship: A–B goes both ways) or **directed** (course prerequisite: A → B),
- **unweighted** or **weighted** (a road with a length, a flight with a price).

A tree is a graph with no cycles where every node has one parent. A general graph has neither guarantee, so **a node can be reached twice**, and that's the source of most graph bugs.

### How problems hand you a graph
| You're given | Build this | Java |
|---|---|---|
| a list of edges `[[0,1],[1,2]]` | an **adjacency list** | `List<List<Integer>> adj = new ArrayList<>(); for (int i = 0; i < n; i++) adj.add(new ArrayList<>()); for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }` (drop the last `add` if directed) |
| weighted edges `[u, v, w]` | adjacency list of `{v, w}` pairs | `List<List<int[]>> adj` built the same way, then `adj.get(u).add(new int[]{v, w});` |
| a grid of cells | **nothing**: the grid *is* the graph | each cell `(r, c)` is a node; its neighbours are up/down/left/right |
| a node object with a neighbour list (#133) | nothing | follow the references |

Grid neighbours, the same 4 lines every time:
```java
int[] dr = {-1, 1, 0, 0};
int[] dc = {0, 0, -1, 1};
for (int k = 0; k < 4; k++) {
    int nr = r + dr[k], nc = c + dc[k];
    if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;   // off the grid
    // ... use (nr, nc)
}
```

### DFS: go deep, come back
Same idea as tree DFS, plus a `visited` mark so you never enter a node twice.
```java
void dfs(int u, List<List<Integer>> adj, boolean[] visited) {
    visited[u] = true;
    for (int v : adj.get(u))
        if (!visited[v]) dfs(v, adj, visited);
}
```
On a grid you often **mark the cell itself** instead of keeping a separate array (e.g. turn `'1'` into `'0'` in #200). Say so in the interview: "I'm modifying the input. If that's not allowed, I'll use a `visited` array."

**Watch the recursion depth.** A 300 × 300 grid of land can make a DFS 90,000 calls deep. Java's default thread stack is small, so this can throw `StackOverflowError`. Say "for a very large grid I'd use BFS or an explicit stack to avoid stack overflow".

### BFS: level by level
A queue, exactly like level-order traversal in Week 4, plus `visited`:
```java
Queue<Integer> q = new ArrayDeque<>();
q.offer(start);
visited[start] = true;            // mark when you PUSH, not when you pop
while (!q.isEmpty()) {
    int u = q.poll();
    for (int v : adj.get(u)) {
        if (!visited[v]) {
            visited[v] = true;
            q.offer(v);
        }
    }
}
```
**Mark when you push.** If you mark only when you pop, the same node can be pushed many times by different neighbours before it's popped. The answer may still be right, but the queue can hold far more than V entries, and on a grid that's often a TLE.

**Why BFS gives shortest paths (unweighted):** BFS visits everything at distance 1, then everything at distance 2, and so on. The first time it reaches a node is therefore the shortest way to reach it. To count levels, use the Week 4 trick: `int size = q.size();` and process exactly that many nodes per level.

### Multi-source BFS
"How long until every orange rots?" (#994): many starting points spread **at the same time**. Push **all** of them into the queue before the loop starts, as if they were level 0. Everything else stays the same. Same trick for "distance from the nearest X" and for #417 (start from the ocean, not from every cell).

### Counting connected pieces (islands)
```
count = 0
for every node u:
    if u is not visited:
        count++
        dfs(u)          // marks the whole piece
```
That's #200 and #547. The outer loop is the part people forget: one DFS covers only one piece.

### Complexity
| Graph | Time | Space |
|---|---|---|
| adjacency list | **O(V + E)**: each node is entered once, each edge looked at once (twice if undirected) | O(V) for `visited` + queue/stack |
| grid R × C | **O(R × C)**: each cell once, 4 neighbours each | O(R × C) worst case |

Say the number: a 200 × 200 grid → 4×10⁴ cells × 4 neighbours ≈ 1.6×10⁵ steps.

### DFS or BFS?
| Use | When |
|---|---|
| **BFS** | shortest path / fewest steps in an **unweighted** graph, "minimum minutes", spreading from several sources |
| **DFS** | "is it connected?", count pieces, area of a piece, anything where you explore everything anyway, cycle detection |
| either | flood fill, counting islands (pick the one you can write without bugs) |

### Cloning a graph (#133)
You need a map **original → copy** for two reasons: to find the copy of a neighbour you've already cloned, and as your `visited` set (a cycle would otherwise clone forever). Create the copy and put it in the map **before** recursing into its neighbours.

---

## 2. Topological sort (ordering with prerequisites)

"Course B needs course A first" is a **directed** edge A → B. A **topological order** lists every node so that every edge points forward. It exists **only if there's no cycle** (A needs B and B needs A means neither can go first).

### Kahn's algorithm (BFS on in-degrees), the one to learn first
**In-degree** = how many edges point *into* a node = how many prerequisites are still unfinished.
```java
int[] indeg = new int[n];
for (int u = 0; u < n; u++) for (int v : adj.get(u)) indeg[v]++;
Queue<Integer> q = new ArrayDeque<>();
for (int u = 0; u < n; u++) if (indeg[u] == 0) q.offer(u);   // nothing to wait for
List<Integer> order = new ArrayList<>();
while (!q.isEmpty()) {
    int u = q.poll();
    order.add(u);
    for (int v : adj.get(u))
        if (--indeg[v] == 0) q.offer(v);     // its last prerequisite just finished
}
// order.size() < n  →  there's a cycle: the nodes on it never reach in-degree 0
```
Picture it as a to-do list: take any task with nothing left to wait for, finish it, and cross it off its dependents' lists.

**Edge direction in #207/#210:** `prerequisites[i] = [a, b]` means "to take a you must first take b", so the edge is **b → a**. Getting this backwards still detects cycles correctly in #207 but gives a reversed order in #210. Say the direction out loud before coding.

### DFS with three colours (the other way)
Each node is **white** (not visited), **grey** (on the current path, still exploring) or **black** (fully done). Reaching a **grey** node means you've walked in a circle → cycle. When a node turns black, add it to a list; the reversed list is a topological order. Kahn's is easier to get right under pressure; know that this one exists.

Why not just `visited`? In a directed graph, reaching an already-visited node isn't always a cycle (two paths can merge: A → B, A → C, B → D, C → D). Grey means "on my current path"; black means "finished earlier on another branch, no problem".

Complexity: O(V + E) time, O(V) space for both.

---

## 3. Union-Find (Disjoint Set Union, DSU)

A structure that keeps **groups** and answers two questions fast:
- `find(x)`: which group is x in? (returns the group's **root**)
- `unite(a, b)`: merge the groups of a and b.

Each node points to a parent; the root points to itself. Two nodes are in the same group if they have the same root.

```java
class DSU {
    private final int[] parent, size;

    DSU(int n) {
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }   // everyone is their own group
    }
    int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);    // path compression
        return parent[x];
    }
    boolean unite(int a, int b) {
        a = find(a); b = find(b);
        if (a == b) return false;                           // already together
        if (size[a] < size[b]) { int t = a; a = b; b = t; } // union by size: small under big
        parent[b] = a;
        size[a] += size[b];
        return true;
    }
}
```
The two tricks, and why they matter:
- **Path compression:** after `find` walks up to the root, every node on the way points straight at the root, so the next `find` is one step.
- **Union by size:** hang the smaller tree under the bigger one, so trees stay flat.

With both, each operation costs **almost O(1)** (the precise term is O(α(n)), the inverse Ackermann function, which is ≤ 4 for any n you'll ever see). Without either, a chain of n nodes makes `find` O(n).

### When Union-Find beats BFS/DFS
| Situation | Use |
|---|---|
| graph is given all at once, count pieces | DFS or DSU, both fine |
| **edges arrive one at a time** and you're asked after each ("are a and b connected now?") | **DSU** (re-running BFS each time is O(V + E) per question) |
| "which edge creates the first cycle?" (#684) | **DSU**: `unite` returns false → that edge closed a cycle |
| merge things that share a key (#721: accounts sharing an email) | **DSU** over the emails or account indices |
| shortest path | not DSU (it knows *whether* connected, not *how far*) |

Number of groups = n minus the number of successful `unite` calls.

---

## 4. Weighted shortest paths: Dijkstra (and friends)

BFS finds the fewest **edges**. When edges have **different weights** (minutes, rupees), the fewest edges isn't the cheapest path, so BFS is wrong.

### Dijkstra
Always expand the **closest unfinished node**. A min-heap (Week 5) gives you that node in O(log n).
```java
// adj.get(u) holds {v, w} pairs
long[] dist = new long[n];
Arrays.fill(dist, Long.MAX_VALUE);
Queue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));   // {distance, node}, smallest on top
dist[src] = 0;
pq.offer(new long[]{0, src});
while (!pq.isEmpty()) {
    long[] top = pq.poll();
    long d = top[0];
    int u = (int) top[1];
    if (d > dist[u]) continue;            // stale entry: u was already reached more cheaply
    for (int[] e : adj.get(u)) {
        int v = e[0], w = e[1];
        if (dist[u] + w < dist[v]) {
            dist[v] = dist[u] + w;
            pq.offer(new long[]{dist[v], v});   // push a new entry; the old one becomes stale
        }
    }
}
```
- **Why the stale check?** `PriorityQueue` can't lower a key in place, so you push a second entry for the same node with a smaller distance. The older, larger one comes out later and must be skipped. Without the check it's still correct but can do much more work.
- **Why it's correct:** when the smallest entry `u` comes off the heap, every other path to `u` would have to go through a node that's at least as far away, and with **non-negative weights** that path can only get longer. So `dist[u]` is final.
- **Negative edges break it** for exactly that reason: a later negative edge could make a "finished" node cheaper. (Bellman-Ford handles negative edges, in O(V × E).)
- **Complexity:** O((V + E) log V) time, O(V + E) space. n = 10⁴, E = 5×10⁴ → about 6×10⁴ × 14 ≈ 8×10⁵ steps.
- **Overflow:** if a path can add up many big weights, use `long` for distances.

### The same skeleton, different "distance"
Dijkstra works for any cost where going further never makes it cheaper:

| Problem | "Distance" of a path | Update rule |
|---|---|---|
| #743 Network Delay | sum of edge times | `dist[u] + w` |
| #1631 Minimum Effort | the **biggest** step on the path | `max(dist[u], diff)` |
| #778 Swim in Rising Water | the **highest** cell on the path | `max(dist[u], grid[nr][nc])` |

### When there's a limit on the number of edges (#787)
"Cheapest flight with at most k stops": the cheapest path might use too many stops, so plain Dijkstra can throw away the path you need. Two standard fixes:
- **Bellman-Ford for k + 1 rounds:** each round, relax every edge **using a copy of the previous round's distances**, so one round adds at most one edge. O(k × E).
- **BFS by levels** (level = number of flights taken), keeping the best price per node.

The copy matters: if you update in place, one round can chain several edges and break the stop limit.

### Minimum spanning tree (#1584), in one paragraph
Connect all points with the cheapest total edge length (no fixed start, no paths). **Prim's** algorithm: start anywhere, repeatedly add the cheapest edge from the connected part to a new point (a min-heap again). **Kruskal's**: sort all edges by length and add each one unless it would close a cycle (Union-Find decides). For #1584 there are n² edges; Prim with a simple O(n²) "closest unconnected point" array is the cleanest.

---

## Which tool? (say this in step 2 of the checklist)

| The question says | Tool |
|---|---|
| count islands / groups / provinces, area of a region | DFS (or DSU) |
| fewest steps, minimum minutes, unweighted | **BFS** (multi-source if there are many starts) |
| order with prerequisites, "can all tasks finish?" | **topological sort** (Kahn's) |
| connectivity that changes as edges are added, "which edge makes a cycle?" | **Union-Find** |
| cheapest / fastest path, non-negative weights | **Dijkstra** |
| at most k edges | Bellman-Ford rounds or BFS by levels |
| connect everything at minimum total cost | MST (Prim / Kruskal) |

## Cheat sheet
- Build the adjacency list first, and **say whether edges are directed**.
- `visited`: mark on **push** in BFS, on **entry** in DFS.
- Count pieces = outer loop over all nodes + one DFS per unvisited node.
- Kahn's: in-degree 0 into the queue; `order.size() < n` → cycle.
- DSU: path compression + union by size → nearly O(1).
- Dijkstra: `{dist, node}` min-heap, skip stale entries, no negative weights, `long` distances.
- Complexity: O(V + E) for BFS/DFS/topo, O((V + E) log V) for Dijkstra, O(R × C) for grids.
