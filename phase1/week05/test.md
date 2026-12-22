# Week 5 Test (closed book, 45 min, 20 marks)

Write your answers on paper or in a separate file. Then open the answer key and self-grade honestly.

## Part A: DSA (8 marks)
1. (2) This is meant to return the **kth largest** element. Find the bug, give an input where it returns the wrong answer, and fix it in one line.
```java
int kthLargest(int[] nums, int k) {
    Queue<Integer> heap = new PriorityQueue<>(Collections.reverseOrder());
    for (int x : nums) {
        heap.offer(x);
        if (heap.size() > k) heap.poll();
    }
    return heap.peek();
}
```
2. (2) Merge these intervals and show the state after each step: `[[1,4], [2,3], [6,8], [5,6], [9,10]]`. Then say what goes wrong if the merge step does `current.end = next.end` instead of using `max`.
3. (2) **Greedy, true or false?** "To make change for an amount with the fewest coins, always take the largest coin that fits." Prove it wrong for some coin set, or say when it's right. What technique solves the general case?
4. (2) **Code on paper, 10 min:** a trie with `insert(word)` and `countWordsWithPrefix(prefix)`: how many inserted words start with `prefix`. It must run in O(len(prefix)) time, not by visiting the whole subtree. State what you store in each node.

## Part B: HLD (6 marks)
5. (2) A payments service and a "people who viewed this product" counter both replicate across two data centres. The link between them breaks for 3 minutes. For each, say CP or AP, and what a user sees during those 3 minutes.
6. (1) Someone says "our database is CA, so we don't need to worry about partitions". What's wrong with that?
7. (1) A user posts a comment, refreshes, and their comment is missing (it shows up 2 seconds later). Name the consistency model that fixes exactly this, and one way to implement it.
8. (2) 6 cache servers use `hash(key) % 6`. You add a 7th. (a) About what fraction of keys move? (b) With consistent hashing, about what fraction? (c) Why do you add virtual nodes?

## Part C: LLD / Java (6 marks)
9. (2) Two threads each call `deposit(100)` 1,000 times on the same account, starting from 0. Why can the final balance be less than 200,000? Give **two** different fixes (code lines, not full classes).
```java
class Account {
    private int balance = 0;
    void deposit(int amount) { balance = balance + amount; }
}
```
10. (2) Find the race and fix it:
```java
Map<String, Integer> seats = new ConcurrentHashMap<>();   // seatId → userId
boolean book(String seatId, int userId) {
    if (seats.containsKey(seatId)) return false;
    seats.put(seatId, userId);
    return true;
}
```
11. (2) In a machine-coding round, a requirement says "the fee rules will change". Write the interface, one implementation (₹20 per started hour, minimum 1 hour, given minutes parked), and show how the service receives it. Which SOLID principle does this follow?

---

<details><summary>🔑 Answer key (open only after you finish)</summary>

**1.** `Collections.reverseOrder()` makes it a **max**-heap. Polling when the size exceeds k throws away the **largest**, so the heap ends up holding the k **smallest**, and `peek()` is the kth smallest. Input: `nums = [3,2,1,5,6,4], k = 2` → expected 5, the code returns 2. Fix: `new PriorityQueue<>();` (Java's default is a min-heap: the top is the weakest of the k largest, the one to drop). (1 mark: bug + input, 1 mark: fix.)

**2.** Sort by start: `[1,4] [2,3] [5,6] [6,8] [9,10]`.
- current `[1,4]`; `[2,3]` overlaps (2 ≤ 4) → end = max(4,3) = 4 → `[1,4]`
- `[5,6]`: 5 > 4 → save `[1,4]`, current `[5,6]`
- `[6,8]`: 6 ≤ 6 → overlaps (touching counts in #56) → `[5,8]`
- `[9,10]`: 9 > 8 → save `[5,8]`, current `[9,10]`; end → save it.

Answer `[[1,4],[5,8],[9,10]]`. With `current.end = next.end`, step 1 gives `[1,3]`: a contained interval **shrinks** the merged one, and anything starting at 4 would then wrongly start a new group. (1 mark: correct steps + answer, 1 mark: the bug.)

**3.** False in general. Coins `{1, 3, 4}`, amount 6: greedy = 4+1+1 (3 coins), best = 3+3 (2 coins). It's right for "canonical" systems like Indian/US currency (1, 2, 5, 10, …). The general case needs **dynamic programming** (coin change, #322, Week 7). (1 mark: counter-example, 1 mark: DP.)

**4.** Each node stores `child[26]` and **`prefixCount`**: how many inserted words pass through this node. `insert`: walk the word, creating missing nodes, and do `prefixCount++` on every node you step into. `countWordsWithPrefix`: walk the prefix; if a child is missing return 0, otherwise return the last node's `prefixCount`. Both O(L).
```java
class Node { Node[] child = new Node[26]; int prefixCount = 0; boolean isEnd = false; }

void insert(Node root, String w) {
    Node cur = root;
    for (char c : w.toCharArray()) {
        if (cur.child[c - 'a'] == null) cur.child[c - 'a'] = new Node();
        cur = cur.child[c - 'a'];
        cur.prefixCount++;
    }
    cur.isEnd = true;
}

int countWordsWithPrefix(Node root, String p) {
    Node cur = root;
    for (char c : p.toCharArray()) {
        if (cur.child[c - 'a'] == null) return 0;
        cur = cur.child[c - 'a'];
    }
    return cur.prefixCount;
}
```
(1 mark: the per-node counter idea, 1 mark: correct code. DFS-counting the subtree = 0 for the second mark, because it isn't O(len(prefix)).) Inserting the same word twice counts it twice; say so as an assumption.

**5.** Payments: **CP**. During the partition, the side that can't confirm with the other refuses or waits (users see "try again" or a pending payment), because a double charge or a lost payment is worse than a delay. Views counter: **AP**. Both sides keep counting; numbers differ for 3 minutes and get merged (added up) when the link returns; nobody notices. (1 mark each, need both the letter and what the user sees.)

**6.** You can't opt out of partitions: networks drop messages whether you plan for it or not. "CA" only describes a single machine (no network between copies). With replicas, the real question is what to do **during** a partition: refuse (CP) or answer stale (AP). (1 mark.)

**7.** **Read-your-writes.** Ways: for a short time after a user writes (e.g. 10 seconds), send **their** reads to the primary; or remember the version/timestamp of their last write and only read from a replica that has caught up to it. (½ name, ½ implementation.)

**8.** (a) A key stays only if `h % 6 == h % 7`, about 1 in 7, so about **6/7 ≈ 86%** move. (b) About **1/7 ≈ 14%** (only the slice the new server takes over). (c) With few points on the ring, slices are uneven and a dead server's whole slice lands on one neighbour; virtual nodes give each server many small slices, so load is even, a failure spreads over many servers, and bigger machines can get more points. (½ + ½ + 1.)

**9.** `balance = balance + amount` is **read → add → write**. Both threads read the same old balance, both write old + 100, and one deposit is lost. Fixes (1 mark each, any two):
```java
synchronized void deposit(int amount) { balance = balance + amount; }
```
```java
private final AtomicInteger balance = new AtomicInteger();
void deposit(int amount) { balance.addAndGet(amount); }
```
```java
private final ReentrantLock lock = new ReentrantLock();
void deposit(int amount) { lock.lock(); try { balance += amount; } finally { lock.unlock(); } }
```
`volatile` alone is **not** a fix (it's still two steps).

**10.** Check-then-act: two threads both see `containsKey == false`, both `put`, and the second **overwrites** the first, so both users are told they got the seat. Each call is thread-safe; the **sequence** isn't. Fix with one atomic call:
```java
boolean book(String seatId, int userId) {
    return seats.putIfAbsent(seatId, userId) == null;   // null = nobody had it, I got it
}
```
(`synchronized` on `book` is also full marks if every other method that writes `seats` uses the same lock.) (1 mark: the race explained, 1 mark: fix.)

**11.**
```java
interface FeeStrategy {
    int fee(long minutesParked);
}

class HourlyFee implements FeeStrategy {
    public int fee(long minutesParked) {
        long hours = Math.max(1, (minutesParked + 59) / 60);   // started hours, minimum 1
        return (int) (hours * 20);
    }
}

class ParkingLot {
    private final FeeStrategy feeStrategy;
    ParkingLot(FeeStrategy feeStrategy) { this.feeStrategy = feeStrategy; }
}
// Main: new ParkingLot(new HourlyFee());
```
Follows **Open/Closed** (new fee rules = new classes, `ParkingLot` isn't edited) and **Dependency Inversion** (the lot depends on the interface, handed in through the constructor). Either one is full marks. (1 mark: interface + implementation with correct rounding, 1 mark: constructor injection + principle.) `(minutes + 59) / 60` is integer "round up"; `Math.ceil(minutes / 60)` with two `long`s is a bug (the division already rounded down).

</details>
