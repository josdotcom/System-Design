# Week 6 Test (closed book, 45 min, 20 marks + Part D: 10 min, 4 marks)

Write your answers on paper or in a separate file. Then open the answer key and self-grade honestly.

## Part A: DSA (8 marks)
1. (2) This counts the minutes for #994 Rotting Oranges. It gives the right answer on small grids but times out on a large one full of fresh oranges. Why? Fix it by moving one line.
```cpp
// q starts with every rotten orange; fresh = number of fresh ones
int minutes = 0;
while (!q.empty() && fresh > 0) {
    int size = q.size();
    for (int i = 0; i < size; i++) {
        auto [r, c] = q.front(); q.pop();
        if (grid[r][c] == 1) { grid[r][c] = 2; fresh--; }
        for (int k = 0; k < 4; k++) {
            int nr = r + dr[k], nc = c + dc[k];
            if (nr < 0 || nr >= R || nc < 0 || nc >= C) continue;
            if (grid[nr][nc] == 1) q.push({nr, nc});
        }
    }
    minutes++;
}
return fresh == 0 ? minutes : -1;
```
2. (2) 5 courses, `prerequisites = [[1,0], [2,0], [3,1], [3,2], [4,3]]` (`[a, b]` = take b before a). Run Kahn's algorithm by hand: write the starting in-degrees, then the queue and the order after each step. Then add `[1,4]` and say exactly how Kahn's notices the problem.
3. (2) A friend's Union-Find has no path compression and no union by size; `unite(a, b)` just does `parent[find(a)] = find(b)`. Give a sequence of `unite` calls on 0..n-1 that makes `find(0)` take O(n) steps. Then name the two fixes and the cost per operation with both.
4. (2) (a) In Dijkstra, what is `if (d > dist[u]) continue;` for, and is the answer still correct without it? (b) A classmate's Dijkstra keeps a `done[]` array: a node is final the first time it's popped and is never updated again. Draw a graph with 3 nodes and one negative edge where this version, starting from node A, gives a wrong distance. Say which distance is wrong.

## Part B: HLD (6 marks)
5. (2) A food-delivery app, on "Place order": charges the card (400 ms), notifies the restaurant (300 ms), sends an SMS to the customer (1,200 ms), and updates the recommendation model (500 ms), one after the other. Redraw it: what stays synchronous, what goes on a queue, and what's the new response time? Name one thing that gets worse.
6. (1) A topic has 6 partitions. The `billing` consumer group has 8 consumers. How many are doing work? Events for the same customer must be processed in order; what do you use as the message key?
7. (1) A consumer credits cashback: it updates the wallet, then commits the Kafka offset. It crashes between the two. What happens after restart, and how exactly do you prevent the user getting cashback twice?
8. (2) `POST /v1/transfers` moves money between accounts. A client times out and retries. Describe the idempotency-key design: who creates the key, what the server stores, what it returns on a retry, and what happens when **two retries with the same key arrive at the same moment**.

## Part C: LLD / Java (6 marks)
9. (2) Write a Java method `long[] splitEqual(long totalPaise, int n)` that never loses a paisa, giving any leftover paise to the first people. What does it return for 100000 paise and 3 people? Why not just use `double` rupees?
10. (2) This Snake & Ladder game can't be tested: nobody can predict the rolls. Change the design so `Main` can play a scripted game. Show the interface, the real implementation, the scripted one, and how `Game` receives it.
```java
public class Game {
    private final Random random = new Random();
    public TurnResult playTurn() {
        int roll = random.nextInt(6) + 1;
        // ... move the player
    }
}
```
11. (2) Two threads call `addDebt("u2", "u1", 500)` at the same time on this ledger. What can go wrong? Fix it with one line, and say why the fix is atomic.
```java
private final Map<String, Long> owed = new ConcurrentHashMap<>();   // key "u2->u1" → paise
void addDebt(String from, String to, long paise) {
    String key = from + "->" + to;
    owed.put(key, owed.getOrDefault(key, 0L) + paise);
}
```

## Part D: Job skills (4 marks, 10 extra minutes, scored separately)
12. (2) SQL. Tables: `riders(id, name)` and `trips(id, rider_id, fare)`.
   (a) Write a query that returns the names of riders who have never taken a trip. Don't use `NOT IN`.
   (b) A teammate writes `WHERE id NOT IN (SELECT rider_id FROM trips)` and gets zero rows, although some riders clearly have no trip. What is the cause, and what is the one-line fix?
13. (2) Spring Boot. Give the HTTP status code your API should return in each case (½ each):
   (a) register with a blank email
   (b) register with an email that already has an account
   (c) a logged-in normal user calls an admin-only endpoint
   (d) the service throws a `NullPointerException` that nobody handles

---

<details><summary>🔑 Answer key (open only after you finish)</summary>

**1.** An orange is marked rotten only when it's **popped**, so a fresh orange next to several rotten ones is **pushed once by each** of them before it's popped. On a big grid the queue fills with copies, and every copy pushes its neighbours again: far more than R × C pushes, so it times out. (The minute count can also be off, since copies show up in later levels.) Fix: mark it rotten **when you push it**:
```cpp
if (grid[nr][nc] == 1) { grid[nr][nc] = 2; fresh--; q.push({nr, nc}); }
```
and delete the `if (grid[r][c] == 1)` line after the pop. Each cell now enters the queue at most once → O(R × C). (1 mark: why, 1 mark: fix.)

**2.** Edges b → a: 0→1, 0→2, 1→3, 2→3, 3→4. In-degrees: 0:0, 1:1, 2:1, 3:2, 4:1.
- queue [0]. Pop 0 → order [0]; in-degree of 1 → 0, of 2 → 0; queue [1, 2]
- pop 1 → order [0,1]; in-degree of 3 → 1; queue [2]
- pop 2 → order [0,1,2]; in-degree of 3 → 0; queue [3]
- pop 3 → order [0,1,2,3]; in-degree of 4 → 0; queue [4]
- pop 4 → order [0,1,2,3,4]. All 5 placed.

Adding `[1,4]` adds the edge 4 → 1, so 1 → 3 → 4 → 1 is a cycle. In-degree of 1 starts at 2; after 0 is popped it's 1 and never reaches 0, so 1, 3 and 4 never enter the queue. The loop ends with `order.size() == 2 < 5` → impossible. (1 mark: correct trace, 1 mark: the cycle detection.)

**3.** `unite(0,1)`, `unite(1,2)`, `unite(2,3)`, …: each makes the old root hang under the new one, building the chain 0 → 1 → 2 → … → n-1, so `find(0)` walks n steps. Fixes: **path compression** (during `find`, point every node on the path straight at the root) and **union by size/rank** (hang the smaller tree under the bigger). With both: O(α(n)) per operation, effectively constant. (1 mark: sequence, 1 mark: both fixes + cost.)

**4.** (a) It skips **stale** heap entries: the node was pushed again later with a smaller distance, so this older entry is out of date. The answer is still correct without it (relaxing from a stale distance can't improve anything), but it can do much more work. (b) Example: A→B weight 2, A→C weight 3, C→B weight −2. It pops A and sets B = 2, C = 3. It pops B (2) and marks it done. It pops C (3); the edge C→B would give 3 − 2 = 1, but B is done, so B stays **2**. The true distance to B is **1** (A→C→B). The greedy step "the closest node is final" assumed a path can only get longer, and a negative edge breaks that. Any graph where a negative edge leads into an already-finished node is full marks. (1 + 1.)

**5.** Synchronous: **charge the card** (the user must know it worked). Arguably also **notify the restaurant** if the business says an order isn't placed until the restaurant has it; otherwise it can be async too. Publish `OrderPlaced` to a queue/Kafka; SMS and the recommendation update consume it. New response time ≈ 400 ms (or 700 ms with the restaurant call). Worse: SMS and recommendations are now **eventually** done (they can lag or arrive late), there's one more system to run and monitor, and consumers must handle duplicates. (1 mark: correct split + time, 1 mark: a real cost.)

**6.** **6** consumers work, 2 sit idle (each partition goes to only one consumer in a group). Key = **customer id**, so all of a customer's events go to the same partition, which keeps their order. (½ + ½.)

**7.** On restart it reads from the last committed offset, so it **processes the same message again** and credits cashback twice (at-least-once). Fix: an **idempotent consumer**: each event has a unique id; in **one DB transaction**, insert the event id into a `processed_events` table (primary key) and update the wallet. A duplicate fails the insert, so the transaction is skipped. (½: what happens, ½: the fix with the "same transaction" detail.)

**8.** The **client** generates a unique key (UUID) once per user action and sends it in a header on the first try and every retry. The server stores **key → status (IN_PROGRESS / COMPLETED) + the request (or its hash) + the response**, with an expiry (e.g. 24 h). New key: insert it as IN_PROGRESS, do the transfer, store the response, mark COMPLETED. Retry with a COMPLETED key: return the **stored** response; don't transfer again. Same key with a different body: reject (422). Two at the same moment: the key column has a **unique constraint**, so only one insert succeeds; the other gets a conflict and returns **409 / "in progress, retry later"** (or waits and then returns the stored result). (½ each for: client-made key, what's stored, retry behaviour, the concurrent case.)

**9.**
```java
static long[] splitEqual(long totalPaise, int n) {
    long[] shares = new long[n];
    long base = totalPaise / n, left = totalPaise % n;
    for (int i = 0; i < n; i++) shares[i] = base + (i < left ? 1 : 0);
    return shares;
}
```
100000 and 3 → `[33334, 33333, 33333]` (₹333.34, 333.33, 333.33; sum = 100000). `double` can't store most decimal fractions exactly (0.1 + 0.2 = 0.30000000000000004), so sums drift and shares may not add up to the total. (1 mark: code, 1 mark: output + why.)

**10.**
```java
public interface Dice { int roll(); }

public class RandomDice implements Dice {
    private final Random random = new Random();
    public int roll() { return random.nextInt(6) + 1; }
}

public class ScriptedDice implements Dice {
    private final Iterator<Integer> rolls;
    public ScriptedDice(List<Integer> rolls) { this.rolls = rolls.iterator(); }
    public int roll() { return rolls.next(); }
}

public class Game {
    private final Dice dice;
    public Game(Board board, List<Player> players, Dice dice) { this.dice = dice; /* ... */ }
    public TurnResult playTurn() { int roll = dice.roll(); /* ... */ }
}
// Main: new Game(board, players, new ScriptedDice(List.of(3, 2, 6, 4)));
```
(1 mark: interface + both implementations, 1 mark: constructor injection.) Bonus point to mention in an interview: the same interface makes "two dice" and "crooked dice" new classes with no change to `Game` (Open/Closed).

**11.** `getOrDefault` and `put` are each thread-safe, but **together** they're read → add → write. Both threads read 0 and both write 500, so the total is 500 instead of 1000 (a lost update). Fix:
```java
owed.merge(key, paise, Long::sum);
```
`ConcurrentHashMap.merge` does the read-add-write for that key as **one atomic operation** (it locks just that key's bin while it runs). (1 mark: the race, 1 mark: fix + why.) A `synchronized` method is also full marks.

**12.** (a) Either one is full marks:
```sql
SELECT r.name FROM riders r
WHERE NOT EXISTS (SELECT 1 FROM trips t WHERE t.rider_id = r.id);

SELECT r.name FROM riders r
LEFT JOIN trips t ON t.rider_id = r.id
WHERE t.id IS NULL;
```
(1 mark.) (b) At least one `trips.rider_id` is `NULL`. `id NOT IN (…, NULL)` can never be true, because "is this id different from NULL?" is unknown, so every row is dropped. Fix: `NOT IN (SELECT rider_id FROM trips WHERE rider_id IS NOT NULL)`. (1 mark.)

**13.** (a) **400** Bad Request. (b) **409** Conflict. (c) **403** Forbidden (the token is valid, so it isn't 401). (d) **500** Internal Server Error, with a fixed error body and no stack trace. (½ each.)

</details>
