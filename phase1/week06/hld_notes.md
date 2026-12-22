# Week 6 HLD Notes: Message Queues, Kafka, Async Processing, API Design, Idempotency

So far every request has been **synchronous**: the user waits while your server does all the work, then gets the answer. This week is about two things:
1. Doing slow or optional work **later**, through a queue, so the user doesn't wait for it and one broken service doesn't break the others (§1–§4).
2. Designing the **API** the user (or another service) calls, so that retries are safe (§5–§6).

Every HLD design in Weeks 7–8 (URL shortener, chat, news feed, notifications) uses both.

> **Haven't read Week 4 HLD yet?** One idea from it is used here. **Replication:** the same data is copied onto several machines (a *leader/primary* takes writes, *followers/replicas* copy them), so a dead machine doesn't lose data. Kafka replicates each partition this way (§3).

---

## 1. Why async: the problem with one long chain

An order checkout, written the obvious way:

```mermaid
flowchart TD
    U[User clicks Pay] --> O[Order service]
    O -->|"1. charge, 300 ms"| P[Payment service]
    O -->|"2. reserve stock, 100 ms"| I[Inventory service]
    O -->|"3. send email, 800 ms"| E[Email service]
    O -->|"4. record event, 200 ms"| A[Analytics service]
```

Three problems:

| Problem | Why |
|---|---|
| **Slow** | the user waits for all four: 300 + 100 + 800 + 200 = **1.4 s**, though they only care whether the payment worked |
| **Fragile** | if each service is up 99% of the time, all four are up at once only 0.99⁴ ≈ **96%** of the time. The email server being down now **fails the payment**, which makes no sense |
| **Spikes hurt** | a sale sends 10× the traffic, and every service behind the order service must survive 10× at the same moment |

**The fix:** do only what the user must wait for (payment, stock) synchronously. Put a message "order 123 was placed" on a **queue** and answer the user. Email and analytics read the queue **when they can**.

```mermaid
flowchart TD
    U[User clicks Pay] --> O[Order service]
    O -->|sync| P[Payment]
    O -->|sync| I[Inventory]
    O -->|"publish: OrderPlaced"| Q[(Queue)]
    Q --> E[Email service]
    Q --> A[Analytics service]
```

Now the user waits ~400 ms. If email is down, messages wait in the queue and get sent when it's back (the email is late, the order is fine). During a spike, the queue absorbs the burst and the consumers work through it at their own speed. This is called **load levelling**.

**What you give up:** the work is **eventually** done, not done when you answer (Week 5: eventual consistency). The user might get the email 30 seconds later. And you now have a queue to run and monitor.

**Rule of thumb:** if the user needs the result to continue (was the payment accepted?), keep it synchronous. If it's a side effect (email, notification, analytics, thumbnail, search index update), make it async.

> **From your own project:** the job outreach platform's scheduler → Redis queue → worker flow, with retries, is this pattern. Use it as your example in interviews.

---

## 2. Message queues

Three parts: a **producer** sends messages, a **broker** stores them, **consumers** read them.

### Two shapes
| Shape | Who gets each message | Use for | Examples |
|---|---|---|---|
| **Work queue** (point-to-point) | **one** of the consumers | spreading work: 5 workers resizing images, each image resized once | RabbitMQ queue, AWS SQS |
| **Pub/sub** (topic) | **every** subscriber gets its own copy | one event, many reactions: OrderPlaced → email **and** analytics **and** loyalty points | Kafka topic, AWS SNS, RabbitMQ fanout |

In the checkout above, email and analytics both need every order, so that's pub/sub. Inside the email service there might be 5 workers sharing the email work, so that's a work queue.

### Acknowledgements: how a message isn't lost
1. The consumer takes a message. The broker **hides** it from other consumers but keeps it.
2. The consumer does the work, then sends an **ack** ("done").
3. Only then does the broker delete it (or, in Kafka, mark it as read; §3).

If the consumer crashes before acking, the broker gives the message to someone else after a timeout. So **a message can be processed twice** (the crash happened after the work but before the ack). Remember that for §4.

### Messages that keep failing
A message with bad data fails every time. Without a limit, it's retried forever and blocks or slows everything behind it (a "poison message"). Standard fix: retry a few times with growing waits (1 s, 2 s, 4 s: **exponential backoff**), then move it to a **dead-letter queue (DLQ)** where a human or a separate job looks at it.

### The queue is a buffer, not a cure
If producers add 1,000 messages/s and consumers finish 800/s, the queue grows by 200/s forever. Watch the **queue length / consumer lag**: if it keeps rising, add consumers (or make them faster). The queue only buys time for bursts.

---

## 3. Kafka

Kafka is the queue you'll name most in interviews. It's different from a classic queue in one big way: **reading a message doesn't delete it.**

### The log
A Kafka **topic** (e.g. `orders`) is an **append-only log**: new messages go on the end, each gets a number called its **offset** (0, 1, 2, …). Messages stay for a set time (e.g. 7 days, the **retention**), whether anyone has read them or not.

Each consumer just remembers **how far it has read** (its offset). So:
- several different services can read the same topic at their own speed (pub/sub for free),
- a new service can start from offset 0 and **replay** history,
- if you deploy a bug, you can fix it and re-read from yesterday's offset.

### Partitions: how Kafka scales
One log on one machine has a limit. So a topic is split into **partitions** (e.g. 6). Each partition is its own log, possibly on a different machine (the same idea as Week 4 sharding).

Which partition does a message go to? `hash(key) % partitions`, where **you choose the key**. All messages with the same key land in the same partition.

**Ordering:** Kafka keeps order **only within a partition**. So if the events for one order must be processed in order (`Created → Paid → Shipped`), use the **order id as the key**. Events of *different* orders can run in parallel and that's fine.

### Consumer groups: how consumers share the work
A **consumer group** is a set of consumers doing the same job (e.g. 3 instances of the email service). Kafka gives **each partition to exactly one consumer in the group**.

```mermaid
flowchart TD
    subgraph T["Topic orders (4 partitions)"]
        P0[Partition 0]
        P1[Partition 1]
        P2[Partition 2]
        P3[Partition 3]
    end
    subgraph G1["Group: email-service"]
        C1[Consumer 1]
        C2[Consumer 2]
    end
    subgraph G2["Group: analytics"]
        C3[Consumer 3]
    end
    P0 --> C1
    P1 --> C1
    P2 --> C2
    P3 --> C2
    P0 --> C3
    P1 --> C3
    P2 --> C3
    P3 --> C3
```

- Inside a group: **work queue** (each message handled once by the group).
- Between groups: **pub/sub** (email and analytics each get every message).
- **More consumers than partitions → the extra ones sit idle.** The number of partitions is the limit on parallelism for one group, so choose it with growth in mind.
- A consumer dies → its partitions are handed to the others (a **rebalance**).

### Durability
Each partition is **replicated** (typically 3 copies on 3 brokers). One copy is the leader; the others follow (Week 4 replication). If a broker dies, a follower becomes leader. A producer can wait for `acks=all` (every in-sync copy has the message) before treating a send as done: slower, but nothing is lost if the leader dies right after.

### Kafka or a classic queue?
| | Kafka | RabbitMQ / SQS |
|---|---|---|
| After reading | message **stays** (until retention) | message is **deleted** after ack |
| Replay old messages | yes | no |
| Many independent readers | natural (consumer groups) | need one queue per reader (fanout) |
| Throughput | very high (millions/s) | high |
| Per-message routing, priorities, delays | weak | strong |
| Typical use | event streams, logs, activity feeds, feeding analytics, "source of truth" events | task queues: send this email, resize this image |

Interview line: "Kafka for event streams that several services consume or that we may need to replay; a simple queue like SQS for background jobs."

---

## 4. Delivery guarantees and idempotent consumers

When does the consumer say "done" (commit its offset, or ack)? That one choice sets the guarantee:

| Guarantee | Order of steps | If the consumer crashes in the middle |
|---|---|---|
| **At-most-once** | commit, **then** process | the message is skipped (lost) |
| **At-least-once** | process, **then** commit | the message is processed **again** |
| **Exactly-once** | | only inside Kafka's own transactions; once your consumer calls an outside system (a payment API, an email server), you can't get it for real |

Almost every real system uses **at-least-once**, because losing an order is worse than seeing it twice. So the consumer must be safe to run twice on the same message. That's called an **idempotent consumer**.

**Idempotent** = doing it twice has the same effect as doing it once.
- `SET status = 'PAID' WHERE order_id = 123` is idempotent.
- `UPDATE wallet SET balance = balance + 500` is **not**: run it twice and the user gets ₹1,000.

### How to make a consumer idempotent
1. **Give every message a unique id** (the producer sets an `eventId`).
2. Keep a table `processed_events(event_id PRIMARY KEY)`.
3. In **one database transaction**: insert the event id, and do the work (e.g. update the balance). If the insert fails because the id already exists, it's a duplicate: skip it.

Because both writes are in the same transaction, there's no moment where the balance changed but the id wasn't recorded (or the other way round).

If the work is a call to an outside system (charge a card, send an email), pass the event id along as that system's **idempotency key** (§6), so the outside system can skip the duplicate.

### The dual-write problem (the follow-up question)
The order service must **save the order in its DB** and **publish OrderPlaced to Kafka**. These are two different systems: if the DB write succeeds and the publish fails (or the service crashes in between), the order exists but no email is ever sent.

Fix: the **outbox pattern**. In the same DB transaction as the order, insert a row into an `outbox` table. A separate process reads new outbox rows and publishes them to Kafka, marking them sent. It may publish a row twice (crash after publish, before marking), which is fine because consumers are idempotent.

### The 4-part failure answer, applied
"What if a Kafka broker dies?"
- **Failure:** one of 3 brokers goes down.
- **Impact / SPOF?** Not a SPOF: each partition has copies on the other brokers. Partitions it led are briefly unavailable for writes (seconds).
- **Fix:** a follower copy of each of those partitions becomes the new leader.
- **How:** Kafka's controller notices the missing broker and elects new leaders from the in-sync followers; producers with `acks=all` lost nothing.

---

## 5. API design: REST and gRPC

### REST in five rules
1. **URLs name things (nouns), methods say what to do.** `POST /orders`, not `POST /createOrder`.
2. **Collections are plural**, one item gets an id: `/orders`, `/orders/123`, `/users/42/orders`.
3. **Use the method that matches the action:**

| Method | Does | Idempotent? | Example |
|---|---|---|---|
| `GET` | read | yes | `GET /orders/123` |
| `POST` | create / do an action | **no** (two calls = two orders) | `POST /orders` |
| `PUT` | replace the whole thing | yes | `PUT /users/42/address` |
| `PATCH` | change some fields | not necessarily | `PATCH /orders/123 {"status":"CANCELLED"}` |
| `DELETE` | remove | yes (the second call finds nothing, same end state) | `DELETE /cart/items/9` |

4. **Status codes tell the client what to do next:**

| Code | Meaning | Client should |
|---|---|---|
| 200 OK / **201 Created** | worked (201: new resource, return its URL or id) | continue |
| **202 Accepted** | taken, will be done **async** (§1) | poll the status URL you return, or wait for a webhook |
| 400 Bad Request | the input is wrong | fix the input; don't retry as-is |
| 401 / 403 | not logged in / not allowed (Week 1) | log in / give up |
| 404 Not Found | no such resource | |
| **409 Conflict** | clashes with the current state (seat already taken, same idempotency key still running) | re-read, then decide |
| 422 | well-formed but breaks a rule | fix the input |
| **429 Too Many Requests** | rate limited (Week 7) | wait (`Retry-After` header), then retry |
| 500 / 503 | server's fault / temporarily down | retry with backoff, **only if the call is idempotent** |

5. **Plan for lists and for change:**
   - **Pagination.** Never return "all orders". **Offset**: `?limit=20&offset=40` is simple but slow for big offsets and skips/repeats items when new rows arrive. **Cursor**: `?limit=20&after=order_9871` (the last id you saw) is stable and fast; feeds use it.
   - **Versioning**: `/v1/orders`, so you can change the API without breaking old mobile apps.

### gRPC
Instead of JSON over HTTP, gRPC sends **binary messages (Protocol Buffers)** over **HTTP/2**, and you call it like a function: `orderService.GetOrder(GetOrderRequest{id: 123})`. You define the API in a `.proto` file and code for both sides is generated from it.

| | REST (JSON) | gRPC |
|---|---|---|
| Format | text JSON, human-readable | binary protobuf, ~5–10× smaller, faster to parse |
| Contract | optional (OpenAPI) | required (`.proto`), strongly typed |
| Streaming | awkward | built in (server, client, both ways) |
| Browser support | everywhere | needs a proxy (gRPC-Web) |
| Typical use | **public APIs**, browsers, mobile apps | **service-to-service** inside your system |

Interview line: "REST for the public API because every client understands it; gRPC between internal services for speed and typed contracts."

(GraphQL, one line: the client asks for exactly the fields it needs in one request; useful when many different screens need different shapes of the same data.)

---

## 6. Idempotency keys: making POST safe to retry

The classic interview question: the app calls `POST /payments` to pay ₹500. The network times out. **Did the payment happen?** The app can't know: the request may have died on the way there, or the response on the way back.
- Don't retry → maybe the user never paid.
- Retry → maybe the user pays twice.

**Fix:** the client generates a unique **idempotency key** (a UUID) for this one payment attempt and sends it with every retry of it:
```
POST /v1/payments
Idempotency-Key: 6f1c2e8a-...
{ "orderId": 123, "amount": 50000 }
```

What the server does:

```mermaid
flowchart TD
    R["Request with key K"] --> L{"K in the keys table?"}
    L -->|no| S["Insert K as IN_PROGRESS<br/>(unique constraint)"]
    S --> D["Do the payment"]
    D --> W["Save the response with K,<br/>mark COMPLETED"]
    W --> A["Return the response"]
    L -->|"yes, COMPLETED"| B["Return the SAVED response<br/>(don't pay again)"]
    L -->|"yes, IN_PROGRESS"| C["409: still being processed,<br/>retry later"]
```

Details interviewers check:
- **The key comes from the client**, made once per user action (one click on "Pay"), and **reused for its retries**. A new click is a new key.
- **Insert the key with a unique constraint** before doing the work. If two retries arrive at the same moment, only one insert succeeds. (Week 5 check-then-act: "look up, then insert" in two steps is a race.)
- **Same key, different body** (a different amount) → reject with 422: it's a client bug.
- **Keys expire** after a while (e.g. 24 hours), so the table doesn't grow forever.
- Store the key with the **result**, so the retry gets the same answer as the first call (same payment id), not an error.

This is how Stripe and Razorpay's APIs work. It's the same idea as the idempotent consumer in §4, applied to an API: **a unique id per operation, recorded atomically with the work.**

### Retries, done safely
- Retry only **idempotent** calls (GET, PUT, DELETE, or POST with an idempotency key).
- Use **exponential backoff with jitter** (wait 1 s, 2 s, 4 s, each ± a random bit), so a thousand clients don't all retry at the same instant and knock the recovering server over again.
- Cap the number of retries.

---

## 7. Practice questions (answer out loud, 2–4 lines each)

1. A signup endpoint sends a welcome email, creates a Stripe customer and writes to analytics. It takes 2 seconds. What do you change, and what does the user see afterwards?
2. Work queue or pub/sub? (a) 10 workers transcoding uploaded videos. (b) "UserDeletedAccount" must reach billing, search and email.
3. A Kafka topic has 4 partitions and the consumer group has 6 consumers. What happens? How would you get more parallelism?
4. Events for one bank account must be applied in order. How do you guarantee that with Kafka, and what do you lose?
5. Your consumer adds loyalty points: `points = points + 10` per order. The consumer crashes after updating the DB but before committing the offset. What happens on restart, and how do you fix it?
6. Design the REST endpoints for a "cart": view it, add an item, change a quantity, remove an item, check out. Method, URL and success status code for each.
7. A mobile app calls `POST /orders`, gets a timeout, retries, and the user ends up with two orders. Explain exactly how an idempotency key prevents this, including two retries arriving at the same moment.
8. 4-part failure answer: "What if the consumer service is down for an hour?" (failure → impact / SPOF → fix → how).

### Interview answer, async (4 lines)
"I'd keep only what the user needs right now in the request path: payment and stock. Everything else is an event on Kafka, keyed by order id so each order's events stay in order. Consumers process at-least-once and are idempotent, with a processed-events table and a dead-letter queue for messages that keep failing. The order write and the event go through an outbox, so we never save an order without publishing it."
