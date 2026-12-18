# Week 4 Problems (18 + 1 redo + 1 stretch)

Status: `✅` solved alone (**including** checklist steps 1–3 without being asked) · `🟡` needed a hint or a prompt · `R` read the solution (re-solve in 2 days, add it to the tracker's re-solve queue)
Time limits: E 15m · M 25m · H 40m.

| # | Problem | Diff | Pattern | Day | Status | Time | Notes |
|---|---|---|---|---|---|---|---|
| 104 | [Maximum Depth of Binary Tree](https://leetcode.com/problems/maximum-depth-of-binary-tree/) ⭐ | E | DFS: 1 + max(left, right) | Mon | | | |
| 226 | [Invert Binary Tree](https://leetcode.com/problems/invert-binary-tree/) ⭐ | E | DFS: swap children | Mon | | | |
| 100 | [Same Tree](https://leetcode.com/problems/same-tree/) | E | DFS on two trees at once | Mon | | | |
| 102 | [Binary Tree Level Order Traversal](https://leetcode.com/problems/binary-tree-level-order-traversal/) ⭐ | M | BFS, one level per loop | Tue | | | |
| 199 | [Binary Tree Right Side View](https://leetcode.com/problems/binary-tree-right-side-view/) | M | BFS: last node of each level | Tue | | | |
| 112 | [Path Sum](https://leetcode.com/problems/path-sum/) | E | DFS, pass the remaining sum down | Tue | | | |
| 543 | [Diameter of Binary Tree](https://leetcode.com/problems/diameter-of-binary-tree/) ⭐ | E | return height, update a global answer | Wed | | | |
| 110 | [Balanced Binary Tree](https://leetcode.com/problems/balanced-binary-tree/) | E | return height or −1 for "unbalanced" | Wed | | | |
| 424 | [Longest Repeating Character Replacement](https://leetcode.com/problems/longest-repeating-character-replacement/) (**redo**) | M | window: len − maxFreq ≤ k | Wed | | | |
| 700 | [Search in a Binary Search Tree](https://leetcode.com/problems/search-in-a-binary-search-tree/) | E | go left or right, never both | Thu | | | |
| 98 | [Validate Binary Search Tree](https://leetcode.com/problems/validate-binary-search-tree/) ⭐ | M | pass (low, high) bounds down | Thu | | | |
| 230 | [Kth Smallest Element in a BST](https://leetcode.com/problems/kth-smallest-element-in-a-bst/) | M | inorder = sorted order | Fri | | | |
| 235 | [Lowest Common Ancestor of a BST](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/) ⭐ | M | the split point | Fri | | | |
| 236 | [Lowest Common Ancestor of a Binary Tree](https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-tree/) ⭐ | M | found in both subtrees → me | Sat | | | |
| 1448 | [Count Good Nodes in Binary Tree](https://leetcode.com/problems/count-good-nodes-in-binary-tree/) | M | pass the max-so-far down | Sat | | | |
| 105 | [Construct Binary Tree from Preorder and Inorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/) ⭐ | M | preorder picks the root, inorder splits | Sat | | | |
| 437 | [Path Sum III](https://leetcode.com/problems/path-sum-iii/) | M | prefix sums (Week 1 #560) on a path | Sat | | | |
| 572 | [Subtree of Another Tree](https://leetcode.com/problems/subtree-of-another-tree/) | E | Same Tree at every node | Sun | | | |
| 297 | [Serialize and Deserialize Binary Tree](https://leetcode.com/problems/serialize-and-deserialize-binary-tree/) ⭐ | H | preorder with null markers | Sun | | | |
| 124 | [Binary Tree Maximum Path Sum](https://leetcode.com/problems/binary-tree-maximum-path-sum/) 🏋️ | H | return one arm, update a global with both | Sun (stretch) | | | |

⭐ = asked very often, so make sure you can do it cold.

**For every tree problem, say these out loud before coding** (they're part of step 2):
1. What does my function **return** for one node? (A height? A bool? A count? A node?)
2. What does it return for **`nullptr`**, and why is that the right value?
3. Is the answer the return value itself, or do I need a **separate global** that I update at each node? (#543 and #124 need one. Why?)

**Self-check at the end of the week:**
1. #104, #110 and #543 all compute a height. What's different about what each one does *with* it?
2. Why does checking only `node->left->val < node->val < node->right->val` fail for #98? Give a 4-node tree that fools it.
3. #437 uses the same trick as Week 1's #560. What plays the role of the "array" here, and what must you undo when the DFS goes back up?
