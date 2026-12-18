# Week 4 HLD Notes: Databases

Week 2 scaled the app servers. Week 3 put a cache in front of the database so most reads never reach it. But every **write** still goes to the database, every cache miss still does, and the data has to live somewhere safely. This week is about that last box in every diagram: which kind of database, how to make it fast (indexes), how to survive a machine dying (replication), and what to do when one machine can't hold it all (sharding).

---

## 1. SQL vs NoSQL

### SQL (relational): PostgreSQL, MySQL
Data lives in **tables** with a fixed **schema** (columns and types). Tables are linked by keys, and you combine them with **JOINs**.

```sql
users(id PK, name, email UNIQUE)
orders(id PK, user_id FK → users.id, total, created_at)

SELECT u.name, SUM(o.total)
FROM users u JOIN orders o ON o.user_id = u.id
GROUP BY u.name;
```

### ACID: what a SQL database promises for a transaction
| Letter | Promise | Example: move ₹500 from A to B |
|---|---|---|
| **A**tomicity | all of it happens, or none of it | never "A debited but B not credited" |
| **C**onsistency | rules (constraints) always hold | the balance can't go below 0 if a `CHECK` says so |
| **I**solation | concurrent transactions don't see each other's half-done work | another query never sees the money "in flight" |
| **D**urability | once committed, it survives a crash | written to the disk log before "OK" is returned |

### NoSQL: four different families, not one thing
| Family | Data looks like | Examples | Good for |
|---|---|---|---|
| **Key-value** | `key → blob` | Redis, DynamoDB | sessions, carts, caches, lookups by id only |
| **Document** | `id → JSON document` | MongoDB | data that's read as one whole object (a product with variable attributes) |
| **Wide-column** | `partition key → many rows sorted by a clustering key` | Cassandra, HBase, ScyllaDB | huge write volume, time-ordered data: messages, events, IoT readings |
| **Graph** | nodes + edges | Neo4j | "friends of friends", fraud rings, recommendations |

### How to choose: the interview version
Default to **SQL** unless you have a reason not to. It's the safe, well-understood choice, and Postgres scales further than most people think (a single machine handles thousands of writes per second and terabytes of data).

| Pick SQL when… | Pick NoSQL when… |
|---|---|
| data is relational (users, orders, payments) and you need JOINs | access is mostly "get/put by key", no JOINs needed |
| you need transactions across rows/tables (money, inventory, bookings) | write volume is huge (≥ 100k writes/s) and must scale out easily |
| the schema is stable | the schema varies per record or changes all the time |
| you need flexible queries you can't predict yet | you know the queries up front and can design the table around them (Cassandra) |

Two traps:
- "NoSQL because it scales" is a weak answer by itself. Say **what** about your access pattern makes it a fit.
- Many systems use **both**: Postgres for orders and payments, Cassandra for the chat messages, Redis for the cache. That's called **polyglot persistence**, and it's a good thing to say.

> **Interview answer:** "Orders and payments go in Postgres because I need transactions and JOINs. Chat messages are huge write volume, always read as 'latest N messages in this conversation', with no joins, so a wide-column store like Cassandra partitioned by conversation_id fits better."

---

## 2. Indexes

### The problem
`SELECT * FROM users WHERE email = 'a@x.com'` on 100 million rows with no index: the database reads **every row** (a "full table scan"). At ~1 µs per row that's 100 seconds.

### The fix: an index is a sorted copy of one column with pointers back to the rows
Most databases use a **B+ tree**: a very wide, very shallow tree (each node holds hundreds of keys, so it fits a disk page).

| Rows | B+ tree height (≈ 500 keys/node) | Disk reads to find one row |
|---|---|---|
| 10⁶ | 3 | ~3 |
| 10⁸ | 3–4 | ~4 |
| 10¹¹ | 4–5 | ~5 |

That's the BST from this week's DSA, made fat so each level is one disk read. The leaves are linked in order, so **range queries** (`WHERE created_at BETWEEN …`, `ORDER BY`) are fast too.

### The cost: every index slows down writes
Every `INSERT`/`UPDATE` must also update each index on that table, and each index takes disk space. So: index the columns you **filter, join or sort on often**. Don't index everything.

### Composite indexes and the left-prefix rule
An index on `(user_id, created_at)` is sorted by `user_id` first, then by `created_at` within each user (like a phone book: surname, then first name).

| Query | Uses the index? |
|---|---|
| `WHERE user_id = 7` | ✅ |
| `WHERE user_id = 7 AND created_at > '2026-11-01'` | ✅ (best case) |
| `WHERE user_id = 7 ORDER BY created_at DESC LIMIT 20` | ✅ no sort needed: "latest 20 orders of a user" |
| `WHERE created_at > '2026-11-01'` | ❌ not sorted by date on its own (like finding everyone named "Rahul" in a phone book) |

**Covering index:** if the index contains every column the query needs, the database never touches the table. Example: `SELECT created_at, total … WHERE user_id = 7` with an index on `(user_id, created_at, total)`.

### Other index types worth naming
- **Hash index:** O(1) exact match, but no ranges or sorting.
- **Unique index:** also enforces "no duplicates" (`email`).
- **LSM tree** (Cassandra, RocksDB): writes go to memory and are appended to disk in sorted batches. Much faster writes than a B+ tree, slower reads. That's why Cassandra is the write-heavy choice in §1.

> **Interview answer:** "Orders are queried as 'a user's latest orders', so I'd add a composite index on (user_id, created_at). It makes that query a short range scan with no sort. I wouldn't index columns I rarely filter on, because every index slows down writes."

---

## 3. Replication

### Why
1. **Availability:** if the database machine dies, a copy takes over.
2. **Read scaling:** reads can go to the copies.
3. **Latency:** a copy in another region is closer to users there.

### Leader–follower (primary–replica): the default
```mermaid
flowchart TD
    APP["App servers"] -->|"all writes"| P[("Primary (leader)")]
    P -->|"replication log"| R1[("Replica 1")]
    P -->|"replication log"| R2[("Replica 2")]
    APP -->|"reads"| R1
    APP -->|"reads"| R2
```
Every write goes to the primary. It sends a log of changes to the replicas, which apply them in the same order.

### Synchronous vs asynchronous
| | Sync | Async (the common default) |
|---|---|---|
| The primary says "OK" after… | at least one replica has the write | only it has the write |
| Write latency | higher (waits for the network) | low |
| If the primary dies right after "OK" | nothing lost | the last few writes may be **lost** |
| Typical | 1 sync replica + the rest async ("semi-sync") | most setups |

### Replication lag and "read your own writes"
With async replicas, a replica can be a few milliseconds to seconds behind. The classic bug:
1. User changes their name → write goes to the primary.
2. Page reloads → read goes to a replica that hasn't got the change yet → **old name shown**. The user thinks the save failed.

Fixes: read the user's **own** data from the primary (or for a few seconds after they write); or track the write's position and only read from a replica that has caught up. Other users seeing the old name for a second is usually fine.

### Failover
The primary dies → a replica is promoted → apps switch to it. What can go wrong (name one or two in an interview):
- the promoted replica was behind, so the last writes are lost;
- **split brain:** the old primary comes back still thinking it's the leader, and both accept writes. Fix: fencing, i.e. the old leader is cut off before the new one starts.

### Multi-leader and leaderless (just know they exist)
- **Multi-leader:** a leader in each region, each accepts writes. Fast local writes, but two regions can change the same row at once → conflicts to resolve.
- **Leaderless** (Cassandra, DynamoDB): write to several replicas, read from several. With N copies, W write acks and R read replies, **W + R > N** means a read always overlaps the latest write (e.g. N = 3, W = 2, R = 2). Week 5 (consistency models) goes deeper.

> **Interview answer:** "One primary and two async read replicas. Reads that must see the user's own latest write go to the primary; everything else reads from replicas. If the primary fails, a replica is promoted. I accept losing a second or two of writes in that case, or I make one replica synchronous if the data can't be lost."

---

## 4. Sharding (partitioning)

Replication copies **all** the data to every machine. That helps reads, but not when:
- the data doesn't fit on one machine (say 20 TB), or
- **writes** are too many for one primary.

**Sharding** splits the data: each shard (a primary + its replicas) holds **part** of the rows.

```mermaid
flowchart TD
    APP["App / router"] -->|"user_id 0–9,999,999"| S1[("Shard 1")]
    APP -->|"10M–19,999,999"| S2[("Shard 2")]
    APP -->|"20M–29,999,999"| S3[("Shard 3")]
```

### Choosing the shard key: the most important decision
| Strategy | How | Good | Bad |
|---|---|---|---|
| **Range** | user_id 0–10M → shard 1, … | range queries stay on one shard | **hotspots**: new users all land on the last shard |
| **Hash** | `hash(user_id) % N` | even spread | range queries hit every shard; changing N moves almost every key (fixed by **consistent hashing**, Week 5) |
| **Directory / lookup** | a table says which shard has each key | full control, can move keys one by one | the lookup table is one more thing to keep fast and available |

A good shard key:
1. **spreads load evenly** (high cardinality, no single hot value),
2. **keeps the common query on one shard** (e.g. shard orders by `user_id`, so "my orders" hits one shard),
3. doesn't change over a row's life.

### What gets hard after sharding (say these, they show you know the cost)
- **Cross-shard queries:** "top 10 products by sales across all users" must ask every shard and merge (scatter–gather).
- **Cross-shard transactions:** moving money between two users on different shards needs a distributed transaction or a Saga (Phase 2, Week 17).
- **Hot keys:** a celebrity with 50M followers overloads one shard. Fixes: split that key further (add a suffix), cache it heavily.
- **Rebalancing:** adding shards means moving data while the system runs.
- **Unique ids:** auto-increment per shard collides. Use UUIDs or a Snowflake-style id (time + machine + sequence).

**Shard last.** Order to try: indexes → cache → read replicas → bigger machine → **then** shard. Sharding is the most expensive option to build and run. Saying this in an interview is a strong signal.

> **Interview answer:** "At 20 TB and 50k writes per second one primary won't do, so I'd shard the orders table by user_id with hashing (consistent hashing so adding shards moves few keys). 'My orders' stays on one shard. Analytics across all users go to a separate warehouse instead of scatter–gather on the live shards."

---

## 5. Practice questions (answer out loud, 1–2 minutes each)

1. You're designing a banking app's transfers and also its "recent activity" feed. Which database for each, and why?
2. `SELECT * FROM orders WHERE status = 'PENDING' ORDER BY created_at LIMIT 50` is slow on 200M rows. What index do you add? What does that index cost you?
3. You have an index on `(city, age)`. Which of these use it: `WHERE city = 'Pune'`, `WHERE age = 30`, `WHERE city = 'Pune' AND age > 25`? Why?
4. A user updates their profile photo, refreshes, and sees the old one. Name the cause and two fixes.
5. Your primary DB dies. Walk through what happens with async replication, and what data could be lost.
6. You must shard a chat app's messages. Compare `user_id`, `message_id` and `conversation_id` as the shard key. Which wins?
7. Your team wants to shard because the DB is at 80% CPU. What would you try first?

## New flashcards (add these to your deck)

| Front | Back |
|---|---|
| ACID | Atomicity, Consistency, Isolation, Durability |
| 4 NoSQL families | key-value, document, wide-column, graph |
| Default DB choice and why | SQL (Postgres): transactions, JOINs, flexible queries; scales further than people think |
| Why indexes slow writes | every insert/update must also update each index |
| B+ tree height for 10⁸ rows | ~3–4 levels → ~4 disk reads |
| Left-prefix rule | index (a, b) helps `WHERE a` and `WHERE a AND b`, not `WHERE b` alone |
| Covering index | the index holds every column the query needs → the table is never read |
| B+ tree vs LSM tree | read-optimised (Postgres/MySQL) vs write-optimised (Cassandra/RocksDB) |
| Async replication: the risk | writes acknowledged but not yet copied are lost if the primary dies |
| Read-your-own-writes fix | read the user's own data from the primary for a short while after a write |
| Split brain | two nodes both think they're the leader and both accept writes |
| Quorum rule | W + R > N → reads overlap the latest write |
| Good shard key | even spread + common query on one shard + never changes |
| Before sharding, try | index → cache → read replicas → bigger machine |
