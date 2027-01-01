# Week 4 Test (closed book, 45 min, 20 marks + Part D: 10 min, 4 marks)

Write your answers on paper or in a separate file. Then open the answer key and self-grade honestly.

## Part A: DSA (8 marks)
1. (2) This code is meant to check whether a tree is a valid BST. Draw a tree where it returns `true` but the tree is **not** a BST, and say what the fix is (no full code needed).
```cpp
bool isValidBST(TreeNode* root) {
    if (!root) return true;
    if (root->left && root->left->val >= root->val) return false;
    if (root->right && root->right->val <= root->val) return false;
    return isValidBST(root->left) && isValidBST(root->right);
}
```
2. (2) **Minimum Depth of Binary Tree (#111, not this week's problem):** the number of nodes on the shortest path from the root to a **leaf**. Someone writes `return 1 + min(minDepth(left), minDepth(right));` with `0` for null. Give an input where it's wrong and explain why. Would you use DFS or BFS, and why?
3. (2) In #543 Diameter, why does the function **return** the height but **update a global** with `left + right`? What goes wrong if it returns `left + right` instead?
4. (2) **Code on paper, 10 min:** return the values of a binary tree level by level, but **only the largest value on each level** (#515). State time and space.

## Part B: HLD (6 marks)
5. (2) A table `orders` has an index on `(user_id, created_at)`. For each query, say whether the index helps and why: (a) `WHERE user_id = 9 ORDER BY created_at DESC LIMIT 10`, (b) `WHERE created_at > '2026-12-01'`.
6. (2) A user edits their address, refreshes the page, and sees the old address. Your setup is one primary + two async replicas. Name the problem and give two fixes.
7. (1) Why is `created_at` (range-sharded) a bad shard key for an orders table that gets 5,000 new orders a second?
8. (1) The DB is at 85% CPU and someone says "let's shard". Name three things you'd try first.

## Part C: LLD / Java (6 marks)
9. (2) Which pattern fixes this, and why? Write the interface and the class for **one** state.
```java
class Ticket {
    String status = "OPEN";
    void assign() { if (status.equals("OPEN")) status = "IN_PROGRESS"; else throw new IllegalStateException(); }
    void resolve() { if (status.equals("IN_PROGRESS")) status = "RESOLVED"; else throw new IllegalStateException(); }
    void reopen() { if (status.equals("RESOLVED")) status = "OPEN"; else throw new IllegalStateException(); }
}
```
10. (2) A pizza costs ₹200; cheese burst +₹80; extra cheese +₹40 (can be added twice). Write the interface, the base class and **one** add-on class using Decorator. Then write the one line that builds "pizza + cheese burst + extra cheese + extra cheese" and say what it costs.
11. (2) Draw (ASCII or Mermaid) a class diagram for: a `Playlist` has many `Song`s; deleting a playlist doesn't delete songs. A `Song` has exactly one `AudioFile`, which is deleted with the song. Which relationship is composition and which is aggregation?

## Part D: Job skills (4 marks, 10 extra minutes, scored separately)
12. (2) SQL. Tables: `authors(id, name, city)` and `books(id, title, author_id)`.
   (a) Write a query that lists every author's name next to each of their book titles. An author with no book must still appear, with `NULL` as the title.
   (b) `SELECT name FROM authors WHERE city <> 'Pune'` is meant to return everyone who is not in Pune. One author has `city = NULL`. Is that author returned? Why? Fix the query.
13. (2) Spring Boot.
```java
@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    private String currentUserEmail;

    public void place(String email, OrderRequest request) {
        this.currentUserEmail = email;
        // ... saves the order, then sends a mail to currentUserEmail
    }
}
```
   (a) Rewrite the injection the recommended way and give two reasons it is better.
   (b) What is wrong with the `currentUserEmail` field? How many `OrderService` objects exist while the app runs?

---

<details><summary>🔑 Answer key (open only after you finish)</summary>

**1.** It only compares a node with its direct children. Counterexample:
```
    5
   / \
  4   6
     / \
    3   7
```
Every parent–child pair passes, but 3 is in 5's right subtree and is smaller than 5. Fix: pass an allowed range `(low, high)` down: going left sets `high = node->val`, going right sets `low = node->val`; use `long long` or `nullptr` bounds so `INT_MIN`/`INT_MAX` values work. (An inorder traversal checking "strictly increasing" is also full marks.) (1 mark: counterexample, 1 mark: fix.)

**2.** Input: root `1` with only a right child `2`. Correct answer: 2 (the only leaf is 2). The code gives `1 + min(0, 1) = 1`, because a **null child is not a leaf**; the path "stops" at a missing child, which isn't a real path. Fix: if one child is null, return `1 + minDepth(the other child)`. BFS is the better choice: it goes level by level and can **stop at the first leaf it meets**, without visiting the deeper parts of the tree. (1 mark: input + why, 1 mark: BFS + early-stop reason.)

**3.** The parent can only extend a path down **one** side of this node (a path can't split), so it needs the height = `1 + max(left, right)`. `left + right` is the longest path that **bends** at this node; that's a candidate answer, not something the parent can extend. If it returns `left + right`, the value the parent gets no longer means "how far down can I go from here". Trace it: a leaf returns 0 + 0 = 0, so its parent gets 0 + 0 = 0, and so on: every node returns 0 and the diameter comes out 0 for every tree. (Even with a different base case, a parent would be adding up a child's path that already bends, which isn't a path.)

**4.**
```cpp
vector<int> largestValues(TreeNode* root) {
    vector<int> result;
    if (!root) return result;
    queue<TreeNode*> q;
    q.push(root);
    while (!q.empty()) {
        int size = q.size();
        int best = q.front()->val;         // a real candidate, not INT_MIN (values can be INT_MIN)
        for (int i = 0; i < size; i++) {
            TreeNode* node = q.front(); q.pop();
            best = max(best, node->val);
            if (node->left)  q.push(node->left);
            if (node->right) q.push(node->right);
        }
        result.push_back(best);
    }
    return result;
}
```
Time O(n), space O(w) with w = the widest level (up to n/2). (1 mark: correct, including the null root; 1 mark: complexity.) Starting `best` at `INT_MIN` is also correct here, since no value is smaller, but say why. A DFS passing `depth` down is also full marks.

**5.** (a) Yes: the index is sorted by `user_id`, then `created_at`, so it's a short range scan that's already in order, with no sort step. (b) No: by itself `created_at` isn't the first column, so the index isn't sorted by it (left-prefix rule); this is a full scan unless there's a separate index on `created_at`. (1 mark each.)

**6.** **Replication lag** breaks *read-your-own-writes*: the read went to a replica that hasn't applied the write yet. Fixes (any two): read the user's own data from the primary; read from the primary for a few seconds after that user writes; send the write's log position with the session and only read from a replica that has caught up; update the page from the write response instead of re-reading.

**7.** Every new order has the newest `created_at`, so **all writes go to the last shard** (a hotspot), and the other shards sit idle. Hash on `user_id` (or `order_id`) instead.

**8.** Any three: add/fix indexes for the slow queries; add a cache (Redis) for hot reads; move reads to read replicas; a bigger machine; fix the worst queries (N+1, missing LIMIT). Sharding is last because it's the most expensive to build and run.

**9.** **State.** Every method checks the status, and the allowed moves are the core rule. One class per state, each deciding what's allowed from there and returning the next state.
```java
interface TicketState {
    default TicketState assign()  { throw new IllegalStateException("can't assign from " + name()); }
    default TicketState resolve() { throw new IllegalStateException("can't resolve from " + name()); }
    default TicketState reopen()  { throw new IllegalStateException("can't reopen from " + name()); }
    String name();
}
class Open implements TicketState {
    public TicketState assign() { return new InProgress(); }
    public String name() { return "OPEN"; }
}
// Ticket holds `private TicketState state = new Open();` and does `state = state.assign();`
```
(1 mark: State + why, 1 mark: interface + one class.) An abstract class instead of default methods is also fine. An enum with an `allowedNext` set gets 1 mark if you justify it ("only 3 states").

**10.**
```java
interface Pizza { double cost(); }
class BasePizza implements Pizza { public double cost() { return 200; } }
abstract class Topping implements Pizza {
    protected final Pizza inner;
    Topping(Pizza inner) { this.inner = inner; }
}
class ExtraCheese extends Topping {
    ExtraCheese(Pizza inner) { super(inner); }
    public double cost() { return inner.cost() + 40; }
}
Pizza p = new ExtraCheese(new ExtraCheese(new CheeseBurst(new BasePizza())));   // 200 + 80 + 40 + 40 = 360
```
(1 mark: interface + base + one add-on that wraps and calls `inner`; 1 mark: the nested line + ₹360.) Skipping the abstract `Topping` class and putting the `inner` field in each add-on is fine.

**11.**
```mermaid
classDiagram
    Playlist "1" o-- "*" Song : aggregation
    Song "1" *-- "1" AudioFile : composition
```
Playlist–Song is **aggregation** (hollow diamond at Playlist): songs live on without the playlist, and a song can be in many playlists. Song–AudioFile is **composition** (filled diamond at Song): the file is deleted with the song. (1 mark: diagram with the right diamond on the right end, 1 mark: naming both correctly with the reason.)

**12.** (a)
```sql
SELECT a.name, b.title
FROM authors a
LEFT JOIN books b ON b.author_id = a.id;
```
(1 mark; an `INNER JOIN` is 0, because it drops authors with no book.) (b) No. `NULL <> 'Pune'` is unknown, not true, and `WHERE` keeps only rows where the condition is true. Fix: `WHERE city <> 'Pune' OR city IS NULL`. (1 mark: reason + fix.)

**13.** (a)
```java
private final OrderRepository orderRepository;

public OrderService(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
}
```
Reasons (any two): the field can be `final`; the object can't exist without its dependency; the dependencies are visible in the constructor; a test can call `new OrderService(fakeRepo)` without Spring. (1 mark.) (b) A bean is a **singleton** by default: **one** `OrderService` object, shared by every request thread. Two requests at the same time overwrite each other's `currentUserEmail`, so a mail can go to the wrong user. Keep it as a parameter or a local variable. (1 mark.)

</details>
