# Week 4 DSA Notes: Trees (DFS, BFS), BST, LCA, Building and Serializing Trees

---

## 1. Tree basics + DFS

```java
class TreeNode {
    int val;
    TreeNode left;
    TreeNode right;
    TreeNode(int val) { this.val = val; }     // left and right start as null
}
```

### Words you must use correctly in an interview
| Word | Meaning |
|---|---|
| root / leaf | the top node / a node with no children |
| depth of a node | edges from the root down to it (root = 0) |
| height of a tree | nodes on the longest root-to-leaf path (LeetCode counts nodes: one node = 1, empty = 0). **Say which one you mean** |
| balanced | at every node, the left and right heights differ by at most 1 |
| complete / full | every level full except maybe the last, filled left to right / every node has 0 or 2 children |
| `h` | the height. Balanced: h ≈ log₂ n. Skewed (every node has one child): **h = n** |

### The one idea: trust the recursion
A tree is a node plus two smaller trees. So a tree function is:

1. **Base case:** what's the answer for `null`?
2. **Ask the children:** call yourself on `left` and on `right`. *Assume* the answers are correct. Don't trace into them.
3. **Combine:** build this node's answer from the two child answers and `node.val`.

```java
// Count the nodes. The shape every DFS this week follows.
int countNodes(TreeNode node) {
    if (node == null) return 0;              // 1. base case
    int l = countNodes(node.left);           // 2. ask the children
    int r = countNodes(node.right);
    return 1 + l + r;                        // 3. combine
}
```

If you catch yourself tracing 4 levels into the recursion to convince yourself it works, stop. Check only: is the base case right, and is the combine step right *assuming the children are right*? That's the "why it works" for step 2 of the checklist (it's an induction proof).

### Passing information down vs returning it up
| Direction | How | Example |
|---|---|---|
| **Up** (children → parent) | the return value | height, count, "is it balanced?" |
| **Down** (parent → children) | an extra parameter | remaining sum (#112), max so far on the path (#1448), allowed range (#98) |
| **Both** | parameter down, return value up, plus maybe a global | #437, #124 |

### The "return one thing, record another" trick (#543, #124)
Sometimes the answer at a node needs **both** children's results, but the parent can only use **one** of them. Diameter: the longest path *through* a node is `leftHeight + rightHeight`, but a parent can only extend a path through *one* side. So:
- **return** the height (what the parent needs),
- **update a global** `best` with `left + right` (the answer at this node).

```java
int best = 0;                          // a field of the class
int height(TreeNode node) {
    if (node == null) return 0;
    int l = height(node.left), r = height(node.right);
    best = Math.max(best, l + r);      // path that bends at this node (edges)
    return 1 + Math.max(l, r);         // the parent can only continue down one side
}
```
(This is Week 4's pattern of the week. Expect it in #543, #110 and #124.)

### Traversal orders (DFS)
| Order | Visit the node… | Use it when |
|---|---|---|
| Preorder | before the children | copying or serializing a tree (§4), passing info down |
| Inorder | between left and right | **BST → sorted order** (§3) |
| Postorder | after the children | you need the children's answers first (height, diameter, delete a tree) |

### Complexity talk
- Time: every node is visited once → **O(n)**.
- Space: the recursion stack is **O(h)**. Say both cases: O(log n) balanced, **O(n) skewed**. n = 10⁴ skewed means 10⁴ stack frames, which usually fits in Java's default thread stack. With n = 10⁵–10⁶ skewed you'd risk a `StackOverflowError`, and an iterative version with your own stack is the fix. Mentioning this earns points.

### Traps
- Forgetting the `null` base case, or returning the wrong value for it (height of empty = 0, not −1, on LeetCode).
- Checking `node.left.val` without checking `node.left` first.
- "A leaf" means **both** children are null (#112: a root with only a right child is *not* a leaf, so `root = [1,2]`, `target = 1` is false).
- A global `best` that isn't reset between test cases. Make it a field and reset it in the main method. (Java can't pass an `int` by reference; the other option is a one-element array, `int[] best = {0}`.)

---

## 2. BFS / level order

When the question says **"level"**, "row", "closest to the root" or "right side", think BFS with a queue.

```java
List<List<Integer>> levelOrder(TreeNode root) {
    List<List<Integer>> result = new ArrayList<>();
    if (root == null) return result;
    Queue<TreeNode> q = new ArrayDeque<>();
    q.offer(root);
    while (!q.isEmpty()) {
        int size = q.size();                 // KEY: how many nodes are on THIS level
        List<Integer> level = new ArrayList<>();
        for (int i = 0; i < size; i++) {     // process exactly this level
            TreeNode node = q.poll();
            level.add(node.val);
            if (node.left != null)  q.offer(node.left);    // ArrayDeque throws if you add null
            if (node.right != null) q.offer(node.right);
        }
        result.add(level);
    }
    return result;
}
```

**Why `size` is saved before the loop:** the queue grows while you push children. Saving `size` first means the inner loop handles only the nodes that were there when the level started, which are exactly this level's nodes.

| Problem | What changes in the template |
|---|---|
| #102 level order | nothing |
| #199 right side view | record only the node when `i == size - 1` |
| level averages, zigzag, max per level | what you do with `level` |
| minimum depth | return the level number at the **first leaf** you meet (BFS finds it first) |

**Complexity:** O(n) time. Space O(w), where w is the widest level, up to n/2 for a full tree.

**DFS or BFS?** Both visit every node. DFS is shorter to write. BFS is the natural choice when the answer is per level, or when you want to stop at the first (closest) match.

---

## 3. Binary Search Trees

**BST rule:** for **every** node, *all* values in its left subtree are smaller and *all* values in its right subtree are larger. Not just the direct children.

```mermaid
flowchart TD
    A((8)) --> B((3))
    A --> C((10))
    B --> D((1))
    B --> E((6))
    E --> F((4))
    E --> G((7))
    C --> H((" "))
    C --> I((14))
    style H fill:none,stroke:none
```

### Three facts that solve most BST problems
1. **Search is binary search on a tree.** At each node go left *or* right, never both: O(h). (#700, #235)
2. **Inorder traversal visits the values in sorted order.** 1, 3, 4, 6, 7, 8, 10, 14 above. (#230, #98)
3. **Every node has an allowed range** `(low, high)` that comes from its ancestors. 6's range is (3, 8). 4's range is (3, 6). Going left lowers `high` to the node's value; going right raises `low`. (#98)

### Why #98 needs the range, not just the parent
```
      5
     / \
    4   6
       / \
      3   7
```
Every parent–child pair looks fine (3 < 6 < 7), but 3 is in the **right** subtree of 5, so it must be > 5. The range for 3 is (6's range low = 5, high = 6) → 3 ∉ (5, 6) → invalid.

```java
boolean valid(TreeNode node, long low, long high) {
    if (node == null) return true;
    if (node.val <= low || node.val >= high) return false;
    return valid(node.left, low, node.val) && valid(node.right, node.val, high);
}
// valid(root, Long.MIN_VALUE, Long.MAX_VALUE)
```
Why `long`: node values can be `Integer.MIN_VALUE` or `Integer.MAX_VALUE`, so `Integer.MIN_VALUE`/`Integer.MAX_VALUE` can't be the "no limit" bounds. (Or pass `Integer` bounds and use `null` for "no limit".) This is exactly the "magic init" trap from Week 2, #643.

### Complexity talk for BSTs
O(h) per search, which is O(log n) **only if the tree is balanced**. Insert 1, 2, 3, 4, 5 in order and the BST is a linked list: h = n. Real systems use self-balancing trees (red-black trees in Java's `TreeMap`; B-trees in databases, see this week's HLD §2).

---

## 4. LCA, building and serializing trees

### Lowest Common Ancestor
The LCA of `p` and `q` is the deepest node that has both of them in its subtree (a node counts as its own descendant).

**In a BST (#235):** start at the root. If both values are smaller, the LCA is on the left. Both larger, on the right. Otherwise this node is where they **split**, so it's the LCA. O(h), no recursion needed.

**In any binary tree (#236):** no ordering to guide you, so ask both children. Think about **what to return** before coding: "return `p` or `q` if I find one in my subtree, otherwise `null`". Then at a node:
- found something on **both** sides → this node is where they split → it's the LCA.
- found something on one side only → pass that up.

Hint for the code: it's about 6 lines. If yours is longer, re-read the sentence above.

### Building a tree from two traversals (#105)
- Preorder = `root, [left subtree], [right subtree]` → the **first** element is the root.
- Inorder = `[left subtree], root, [right subtree]` → the root's position tells you **how many** nodes are on the left.

Example: preorder `[3,9,20,15,7]`, inorder `[9,3,15,20,7]`. Root = 3. In inorder, 3 is at index 1, so the left subtree has 1 node (`9`) and the right has 3 (`15,20,7`). Recurse on each part.

Two traps: finding the root in inorder with a linear search makes it O(n²); a hash map value → index makes it O(n). And the problem says values are unique. Ask why that matters (with duplicates you can't tell which `3` is the root).

### Serialize / deserialize (#297)
Turn a tree into a string and back. The idea: **preorder, with a marker for every null child.**

```
    1
   / \
  2   3        →   "1,2,#,#,3,4,#,#,5,#,#"
     / \
    4   5
```
Why the null markers matter: preorder alone (`1,2,3,4,5`) fits many different trees. With `#` for every missing child, there's exactly one tree that produces the string, so you can rebuild it by reading the tokens in the same order with the same recursion: read a token; `#` → return null; otherwise make a node, build its left from the next tokens, then its right.

Build the string with a `StringBuilder`: `s += ...` in a loop copies the whole string every time, O(n²).

What to say about complexity: O(n) both ways; the string has n values + n + 1 markers.

### Path Sum III (#437): Week 1 meets trees
"Count downward paths whose sum is `target`." On one root-to-node path, this is exactly #560 (Subarray Sum Equals K): keep a map of prefix sums seen **on the current path**, count `prefix − target`. The new part: when the DFS returns from a node, **remove its prefix sum from the map**, because it's no longer on the path. Forgetting that undo counts paths that jump between branches.
