# Week 5 HLD Notes: CAP, PACELC, Consistency Models, Consistent Hashing

Week 4 made copies of the data (**replication**) and split it across machines (**sharding**). This week answers the two questions that creates:
1. The copies are on different machines. When the network between them breaks, or is just slow, **what does a reader see?** (CAP, PACELC, consistency models)
2. When you add or remove a shard, **how much data has to move?** (consistent hashing)

> **Haven't read Week 4 HLD yet?** You need only two ideas from it. **Replication:** the same data is copied onto several machines (one *primary* takes writes, *replicas* copy them), so reads scale and a dead machine doesn't lose data. **Sharding:** the data is split, so machine 1 holds users A–M and machine 2 holds N–Z, because one machine can't hold or serve it all. Week 4 `hld_notes.md` §3–§4 has the details (it's in the backlog).

---

## 1. Why this is hard: the network can split

Two replicas of your bank balance, one in Mumbai and one in Chennai, copy every write to each other over the network.

Now a fibre cable is cut. Both machines are fine, both still get requests from users, but **they can't talk to each other**. That's a **network partition**.

A user in Mumbai withdraws ₹500. Seconds later, someone reads the balance in Chennai. Chennai has two options:

| Option | What Chennai does | What the user sees |
|---|---|---|
| **Stay consistent** | refuse (an error, or wait) because it can't confirm it has the latest value | "Service unavailable, try again" |
| **Stay available** | answer with the value it has | the old balance (₹500 too high) |

There's no third option. Chennai can't know about a write it never received. **That's the whole CAP theorem.**

---

## 2. CAP

| Letter | Means | Precisely |
|---|---|---|
| **C**onsistency | every read sees the latest write | as if there were only one copy of the data |
| **A**vailability | every request to a working node gets a (non-error) answer | no "try again later" |
| **P**artition tolerance | the system keeps working when messages between nodes are lost | |

**The theorem:** when a partition happens, you must give up C or A.

### The mistake everyone makes: "pick 2 of 3"
You can't "pick CA". Networks *will* drop messages (cables, switches, a GC pause that makes a node look dead). P isn't something you choose; it happens to you. So the real choice is:

> **During a partition, do you refuse requests (CP) or answer with possibly stale data (AP)?**

When there's **no** partition, you can have both C and A. CAP says nothing about that case. (PACELC does, §3.)

### How to choose: ask "what's the cost of a wrong answer vs no answer?"
| System | Wrong (stale) answer costs | No answer costs | Choice |
|---|---|---|---|
| bank balance, seat booking, stock count at checkout | money, double-booking | a retry | **CP** |
| likes count, view count, news feed, product reviews | nobody notices | users leave | **AP** |
| shopping cart (Amazon's Dynamo paper) | a deleted item reappears (annoying) | a lost sale | **AP**, then merge the carts later |
| leader election, locks, config (ZooKeeper, etcd) | two leaders = corrupted data | a short pause | **CP** |

**One system can make different choices for different data.** An e-commerce site can be AP for reviews and recommendations and CP for payments and inventory. Saying that in an interview is a strong signal.

### Interview answer (3 lines)
"Partitions will happen, so the real choice is what to do during one. For the payments table I'd choose consistency: refuse or wait rather than risk a double charge. For the feed and like counts I'd choose availability, and the replicas catch up after the partition heals."

---

## 3. PACELC: what about when nothing is broken?

Partitions are rare. Most of the time the network is fine but **slow-ish** (Mumbai → Chennai is ~20 ms each way, Mumbai → Virginia ~200 ms). Even then you have a choice on every write:

- wait until the other replicas confirm the write → reads anywhere are correct, but every write is **slower**,
- confirm right away and copy in the background → fast, but a read from another replica can be **stale** for a moment.

**PACELC:** if **P**artition → choose **A** or **C**; **E**lse (normal operation) → choose **L**atency or **C**onsistency.

| System (typical default; most are tunable) | During a partition | Normally | Label |
|---|---|---|---|
| Cassandra, DynamoDB | answers anyway | fast, may be stale | PA/EL |
| Postgres/MySQL, primary + **async** replicas, reads from replicas | depends on setup | fast, replica reads may be stale | (EL) |
| Postgres with a **synchronous** replica | primary waits/blocks | every write waits for the replica | PC/EC |
| Google Spanner, ZooKeeper, etcd, HBase | refuses | waits for a majority | PC/EC |

**Why PACELC matters more day to day:** partitions happen a few times a year; the latency vs consistency trade-off happens on **every request**. Week 4's "user edits their address, refreshes, sees the old one" (replication lag) is the **E→L** choice showing up.

---

## 4. Consistency models: how stale is "stale"?

"Eventually consistent" and "strongly consistent" are the two ends. Interviewers like the ones in the middle, because they're cheap and fix specific user complaints.

Running example: an Instagram-like app with posts and comments, data on 3 replicas.

| Model | Promise | User-visible example | Cost |
|---|---|---|---|
| **Strong** (linearizable) | every read sees the latest completed write, everywhere | you post; your friend in another city refreshes and must see it | every write waits for a majority (slow, and refuses during a partition) |
| **Read-your-writes** | **you** always see your own writes | you post, refresh, and your post is there (others may see it a second later) | route your reads to the primary for a short time after you write, or track the version you last wrote |
| **Monotonic reads** | you never see time go **backwards** | you saw 10 comments; a refresh must not show 8 | stick each user to one replica (sticky sessions) |
| **Causal** | if B was caused by A, everyone sees A before B | nobody sees the reply "Congrats!" before the post it replies to | track dependencies between writes |
| **Eventual** | if writes stop, all replicas end up equal… eventually | a like count is 99 on one refresh and 101 on the next | cheapest, fastest |

**How to use this in an interview:** don't say "we'll use strong consistency" for everything. Name the **weakest model that fixes the user's actual complaint**. "Users complain they don't see their own comment" → read-your-writes, not strong consistency for the whole system.

### Quorums: tuning it with three numbers
Leaderless stores (Cassandra, DynamoDB) let you pick per request:
- **N** = number of replicas of each item (often 3),
- **W** = how many must confirm a **write** before you say "OK",
- **R** = how many you **read** from (you take the newest version among them).

**If R + W > N, every read set overlaps every write set**, so at least one of the replicas you read has the latest write.

| N, W, R | R + W > N? | Behaviour |
|---|---|---|
| 3, 2, 2 | 4 > 3 ✔ | the usual "quorum" setting: overlapping reads, survives 1 dead replica |
| 3, 3, 1 | 4 > 3 ✔ | fast reads, but a write fails if **any** replica is down |
| 3, 1, 1 | 2 > 3 ✘ | fastest; reads can be stale (eventual) |

---

## 5. Consistent hashing

### The problem with `hash(key) % N`
You shard users across N cache or DB servers with `server = hash(userId) % N`. It spreads keys evenly. Then traffic grows and you add a 5th server (N: 4 → 5).

A key stays where it was only if `hash % 4 == hash % 5`. That's true for about **1 in 5** keys. So **~80% of all keys move to a different server.** For a cache, that's 80% cache misses at once, all landing on the database: the stampede from Week 3. For a database, it's moving 80% of your data.

In general, going from N to N+1 servers moves **N/(N+1)** of the keys. The ideal is to move only **1/(N+1)**: just the share the new server should own.

### The ring
1. Picture the hash space as a **circle**, say positions 0–99 (really 0 to 2³²−1).
2. Hash each **server** onto the circle: `hash("server-A")` → a position.
3. Hash each **key** onto the circle. The key belongs to the **first server clockwise** from it (wrapping around past 99 to 0).

Worked example. Servers: **A at 10, B at 40, C at 75.**

| Key position | Walk clockwise to… | Owner |
|---|---|---|
| 5 | 10 | A |
| 25 | 40 | B |
| 39 | 40 | B |
| 50 | 75 | C |
| 60 | 75 | C |
| 80 | past 99, wraps to 10 | A |

So A owns (75, 10], B owns (10, 40], C owns (40, 75].

**Add server D at 55.** Only keys in (40, 55] change owner, from C to D. Key 50 moves. **Every other key stays put.**

**Server B dies.** Only B's keys, (10, 40], move to the next server clockwise, C. Keys 25 and 39 move. A's keys don't move.

So adding or removing one server moves only about **1/N** of the keys, and only between neighbours on the ring.

### Problem: uneven slices
With 3 real servers at random positions, one might own 60% of the circle. And when B dies, **all** of B's load lands on **one** neighbour (C), which may then fall over too. That's a cascading failure.

**Fix: virtual nodes.** Put each server on the ring many times (`hash("A#1")`, `hash("A#2")`, … 100–200 points each). Now:
- each server owns many small slices spread around the ring, so the load evens out,
- when B dies, its many small slices go to **many different** neighbours, so the load spreads,
- a bigger machine can get more virtual nodes, so it gets proportionally more keys.

### Replication on the ring
To keep 3 copies, store each key on the **first 3 distinct servers** clockwise. When one dies, the other two still have the data, and the ring tells you where the new third copy goes.

### Where it's used
DynamoDB and Cassandra (partitioning data), memcached/Redis client libraries (choosing a cache server), CDNs and load balancers (sticking a URL or user to a server), Discord (choosing which server handles a chat channel).

### Interview answer (4 lines)
"Modulo hashing moves almost every key when the server count changes, which would flush the cache onto the DB. With consistent hashing, servers and keys sit on a ring and a key goes to the next server clockwise, so adding or removing a server moves only about 1/N of the keys. I'd use ~150 virtual nodes per server so the load is even and a dead server's keys spread over many machines, and replicate each key to the next 3 servers on the ring."

---

## 6. Practice questions (answer out loud, 2–4 lines each)

**New rule for every "what if X fails" question** (you've skipped naming the single point of failure 3 times now: Week 1 Q1, Week 2 §2 Q3, and the DB primary in Week 2 §3–§4): answer in 4 parts.

| Part | Say |
|---|---|
| **Failure** | what exactly breaks |
| **Impact** | what users see, and is it a **single point of failure** (SPOF)? |
| **Fix** | the design change |
| **How** | how the fix works when the failure happens again |

1. A ticket-booking site and a video-views counter both replicate across 2 regions. A partition happens. For each, CP or AP? What does the user see in each case?
2. Your friend says "MongoDB is CP, so our system is consistent". What's wrong with reasoning about a whole system with one letter? (Hint: think about what happens *without* a partition, and about reads from replicas.)
3. A user changes their profile picture, refreshes, and sees the old one. Their friends seeing the old one for 5 seconds is fine. Which consistency model do you need? Give one concrete way to implement it.
4. N = 3. You want writes to keep working when 1 replica is down **and** reads to always see the latest write. Pick W and R and show the inequality.
5. You have 4 cache servers using `hash % 4` and add a 5th. Roughly what fraction of keys move, and what happens to the database in the next minute? How does consistent hashing change the number?
6. **Use the 4-part rule:** on a consistent-hashing ring with **no virtual nodes**, server B (owning 40% of the ring) crashes. Failure → impact → fix → how.
7. Using the A=10, B=40, C=75 ring: add D at 90. Which keys move, and from which server?
