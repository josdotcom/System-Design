# Week 5 DSA Notes: Heaps / Top-K, Intervals, Greedy, Trie

---

## 1. Heaps and Top-K

### What a heap gives you
A heap is a tree stored in an array that keeps **the smallest (or largest) element on top**. It does **not** keep everything sorted. That's why it's cheaper than sorting.

| Operation | Cost | Java (`PriorityQueue`) |
|---|---|---|
| look at the top | O(1) | `pq.peek()` (`null` if empty) |
| insert | O(log n) | `pq.offer(x)` |
| remove the top | O(log n) | `pq.poll()` (returns it; `null` if empty) |
| build from n items at once | **O(n)** | `new PriorityQueue<>(list)` |
| remove an arbitrary element | O(n) | `pq.remove(x)` works but scans everything. Need it often? Use a `TreeMap` (value → count) |

### Java syntax (the part people get wrong)
```java
Queue<Integer> minHeap = new PriorityQueue<>();                             // default: SMALLEST on top
Queue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());   // largest on top

// arrays have no natural order: you must pass a comparator
Queue<int[]> bySecond = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));   // smallest [1] on top

// two keys: smallest distance first, ties by smaller id
record Item(int dist, int id) {}
Queue<Item> pq = new PriorityQueue<>(Comparator.comparingInt(Item::dist).thenComparingInt(Item::id));
```
**Java's `PriorityQueue` is a min-heap by default** (C++ is the opposite, so be careful with C++ solutions you read online). The comparator works the same way as in `sort`: whatever would come **first** in sorted order is on top. If you're unsure, push 3 numbers and print the top. That takes 30 seconds and saves 10 minutes.

Two traps:
- `(a, b) -> a[1] - b[1]` can **overflow** when values are large or negative. Write `Integer.compare(a[1], b[1])`. (#452 has a test case for exactly this.)
- Printing a `PriorityQueue` or looping over it does **not** give sorted order. Only repeated `poll()` does.

### The Top-K trick: keep only k items
"Find the k largest out of n" (n = 10⁶, k = 10):

| Approach | Time | Space |
|---|---|---|
| sort everything, take k | O(n log n) | O(1) or O(n) |
| max-heap of all n, pop k times | O(n + k log n) | O(n) |
| **min-heap of size k** | **O(n log k)** | **O(k)** |

Why a **min**-heap to find the **largest**? The heap holds your current best k. The top is the *weakest* of them, the one to throw out when something better arrives:

```java
Queue<Integer> heap = new PriorityQueue<>();          // min-heap: the k largest seen so far
for (int x : nums) {
    heap.offer(x);
    if (heap.size() > k) heap.poll();                 // drop the smallest of the k+1
}
// heap.peek() is now the kth largest
```
Rule: **to keep the k largest, use a min-heap; to keep the k smallest (closest), use a max-heap.** The top is always "the one I'd kick out next".

It also works on a **stream** (numbers keep arriving, you can't store them all), which is exactly why interviewers like it.

### Heap of "the current head of each list" (k-way merge)
You have k sorted lists and want one sorted output. At any moment, the next output is the smallest of the **k current heads**. Put the heads in a min-heap. Pop the smallest, output it, push the next element from **the same list**. Each pop/push is O(log k), so n total elements cost O(n log k). Store enough in the heap to know which list an element came from (the node itself, or an `int[]{value, listIndex, indexInList}`).

### Two heaps: the running median
Keep the numbers split into a **low half** and a **high half**:
- low half in a **max-heap** (its top = the biggest of the small numbers),
- high half in a **min-heap** (its top = the smallest of the big numbers).

The median lives at the tops. Two rules to keep true after every insert:
1. every number in low ≤ every number in high,
2. the sizes differ by at most 1.

Work out on paper how to restore both rules with at most one move between the heaps.

### Quickselect (for "kth largest in an array", the follow-up)
The partition step from quicksort puts one pivot in its final sorted position. If that position is the one you want, stop; otherwise recurse into **one** side only. Average O(n), worst O(n²) (random pivot makes the worst case unlikely). Know that it exists and what it costs; the heap version is fine to code first.

---

## 2. Intervals

An interval is `[start, end]`. Almost every interval problem starts with **sort**. Then you walk once.

### Do two intervals overlap?
`a` and `b` overlap if `a.start <= b.end && b.start <= a.end`.
Check the touching case against the problem: does `[1,2]` overlap `[2,3]`? In #56 yes (they merge), in #435 no (they can both stay). **Ask this as a clarifying question every time.**

### Sort by start or by end?
| Sort by | When | Why |
|---|---|---|
| **start** | merging, inserting, "combine everything that touches" | after sorting, anything that overlaps the current group comes right after it |
| **end** | "keep as many as possible", "fewest points that hit all" | the interval that **ends first** leaves the most room for the rest. That's the greedy choice (§3) |

### The merge walk
```
sort by start
current = first interval
for each next interval:
    if it overlaps current: extend current's end (to the max of the two ends!)
    else: save current, current = next
save current
```
The classic bug: `current.end = next.end` instead of `max(current.end, next.end)`. Trace `[1,10], [2,3]` to see why.

### Meeting rooms (how many rooms are needed?)
Count, at every moment, how many meetings are running. Two ways:
- split all starts and all ends into two sorted arrays and walk them with two pointers (a start → +1 room, an end → −1),
- sort by start and keep a **min-heap of end times** of the rooms in use; if the earliest-ending room is free by now, reuse it.

---

## 3. Greedy

**Greedy** = at each step, take the choice that looks best right now, and never go back.

It's fast and the code is short. The hard part is that it's **often wrong**. In an interview you must say *why* it's right for this problem. That's step 2 of the checklist ("approach **and why it works**").

### How to argue a greedy is correct (the exchange argument)
"Suppose some optimal answer made a different choice at this step. I can swap their choice for mine and the answer doesn't get worse. So there's an optimal answer that agrees with my choice."

Example: keep the most non-overlapping meetings. Greedy: always keep the meeting that **ends earliest**. Why safe? Any optimal schedule's first meeting ends at or after mine; swapping it for mine frees the same or more time for everything after it.

### How to show a greedy is wrong (do this first, it's faster)
Try a small counter-example. Coins `{1, 3, 4}`, amount 6: greedy takes 4+1+1 (3 coins), but 3+3 is 2 coins. So "take the biggest coin" fails for these coins, and coin change needs DP (Week 7).

**Habit:** before coding a greedy, spend 2 minutes trying to break it with a 3–4 element example. If you can't, say the exchange argument out loud.

### Common greedy shapes this week
| Shape | The greedy choice |
|---|---|
| reachability (jump games) | track the **farthest** index you can reach so far; if you're standing past it, you're stuck |
| fewest jumps / levels | BFS without a queue: the current "level" ends at `currentEnd`; the next level reaches `farthest` |
| circular trip (gas) | if the running tank goes negative at i, no start between the old start and i works, so start at i+1 |
| partitioning | for each letter, know its **last** index; a part can't end before the last index of anything inside it |
| scheduling with cooldowns | the **most frequent** item decides the minimum length; the others fill the gaps |

---

## 4. Trie (prefix tree)

A trie stores words letter by letter, so words with the same prefix share the same path.

```mermaid
graph TD
    R(("root")) --> C(("c"))
    C --> A(("a"))
    A --> T(("t ✔"))
    A --> R2(("r ✔"))
    T --> S(("s ✔"))
    R --> D(("d"))
    D --> O(("o"))
    O --> G(("g ✔"))
```
Words: `cat`, `car`, `cats`, `dog`. ✔ = a word ends here (`isEnd`). `ca` is a prefix but not a word, so `a` has no ✔.

```java
class TrieNode {
    TrieNode[] child = new TrieNode[26];   // all 26 start as null
    boolean isEnd = false;
}
```

| Operation | Cost | Compare: hash set of words |
|---|---|---|
| insert a word of length L | O(L) | O(L) (hashing reads every char) |
| search a whole word | O(L) | O(L) |
| **"does any word start with p?"** | **O(len(p))** | O(total chars of all words), you'd scan them all |
| list all words with prefix p | O(len(p) + size of the output) | scan everything |

So a trie is the answer when the question is about **prefixes**: autocomplete, "starts with", search-as-you-type, wildcards (`.` = any letter), and searching many words in one grid at once.

### Things to say in an interview
- **Space:** up to 26 references per node × total characters. `child[26]` is fast but wasteful when sparse. Alternative: `Map<Character, TrieNode>` (less memory, slower, and works for any alphabet).
- **Memory:** the garbage collector frees the trie when nothing points to the root. If asked for `delete(word)`, clear `isEnd`, then remove nodes that have no children on the way back up.
- **`isEnd` vs "has children":** `search("ca")` must return false even though the path exists. That's the whole reason `isEnd` exists.
- Wildcard search (`.`): when you hit a `.`, you must try **all** existing children (a DFS), so the worst case is no longer O(L).

---

## Cheat sheet
| Signal in the question | Tool | Cost |
|---|---|---|
| kth largest/smallest, top k, k closest | heap of size k (min-heap for largest) | O(n log k) |
| merge k sorted things | min-heap of the k heads | O(n log k) |
| running median | two heaps | O(log n) per add, O(1) per median |
| intervals: merge / insert | sort by start, one walk | O(n log n) |
| intervals: keep the most / fewest points | sort by end, greedy | O(n log n) |
| "can I reach", "fewest steps" on an array | greedy farthest-reach | O(n) |
| prefixes, autocomplete, wildcard words | trie | O(L) per word |
