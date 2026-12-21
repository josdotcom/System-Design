# Week 8 HLD Notes: Design a Chat App, a News Feed (with Photos), a Notification System

Last week you used the framework (`templates/hld_framework.md`) on two small designs: the URL shortener and the rate limiter. This week there are three bigger ones. They reuse almost everything from Weeks 1–7, so each section points out which old idea is doing the work.

Each design follows the same seven steps: **requirements → estimates → API → data model → diagram → deep dives → wrap-up**. Practise them out loud, with a 45-minute timer, on paper. The midterm HLD paper next week is exactly that.

> **Haven't read Weeks 3, 4 and 6 HLD yet?** This week leans on four ideas from them. The short version:
> - **Cache (Week 3):** keep hot data in memory (Redis) in front of the database. Read the cache first; on a miss, read the DB and put the result in the cache with an expiry (TTL). Redis does ~100k operations a second on one machine and has handy structures: lists, sorted sets, counters with expiry.
> - **CDN (Week 3):** copies of static files (images, videos, JS) on servers in many cities, so a user in Chennai downloads a photo from Chennai, not from a data center in Mumbai or the US.
> - **Replication and sharding (Week 4):** *replication* copies the same data to several machines (a primary takes writes, replicas copy them and can serve reads) so a dead machine doesn't lose data. *Sharding* splits the data across machines by a key (e.g. `user_id`), so each machine holds only part of it. Choose the shard key so that one request touches one shard.
> - **Kafka (Week 6):** a log of events split into partitions. Producers append; consumer groups read at their own speed. Events with the same key go to the same partition, so they stay in order. Consumers are **at-least-once**, so they must be idempotent (doing it twice = doing it once).

> **The 4-part failure answer** is still required on every "what if X fails?": **failure → impact (is it a SPOF?) → fix → how the fix works**.

---

## 1. Design a chat app (WhatsApp)

### Step 1. Requirements (5 min)
Ask, then write down what you'll build:
- **Functional:** 1-to-1 chat; group chat (up to ~256 members); the message reaches a user who is offline when they come back; **sent / delivered / read** ticks; "online / last seen".
- **Out of scope (say it):** voice/video calls, end-to-end encryption details, stories, media (mention: "photos would use object storage + CDN, as in the feed design").
- **Non-functional:** messages must **never be lost** (durability), must arrive **in order within a chat**, and should arrive fast (< ~200 ms when both users are online). Availability matters more than perfect "last seen" accuracy.

### Step 2. Estimates (3–5 min)
- 500M daily users, ~40 messages each per day → **20 billion messages/day**.
- 20×10⁹ / 10⁵ s ≈ **200k messages/s** on average; peak ~3× → **~600k/s**.
- One message ≈ 100 bytes of text + ids and timestamps ≈ 200 bytes → 20×10⁹ × 200 B = **4 TB/day**, ~1.5 PB/year. Too big for one database: it must be **sharded**.
- Open connections: if ~200M users are online at peak and one chat server holds ~100k open connections, that's **~2,000 chat servers**.

### Step 3. API: how does the server talk *to* the phone?
HTTP is "client asks, server answers". But in chat the **server** must push a message to the phone the moment it arrives. Three options:

| Option | How | Problem |
|---|---|---|
| Polling | the app asks "anything new?" every few seconds | wasteful (most answers are "no") and slow (up to one interval late) |
| Long polling | the app asks; the server holds the request open until something arrives or ~30 s pass | better, but one request per message and awkward to scale |
| **WebSocket** | one connection opened once and kept open; **both** sides can send at any time | you must track which server holds each user's connection (deep dive below) |

Pick **WebSockets** for sending and receiving messages. Keep plain REST for things that aren't real-time:
```
WebSocket (after login), messages as small JSON events:
  → send     {clientMsgId, chatId, text}
  ← ack      {clientMsgId, messageId, seq}           (server stored it: one tick)
  ← message  {messageId, chatId, seq, from, text, sentAt}
  → delivered {chatId, upToSeq}   → read {chatId, upToSeq}

REST:
  GET  /v1/chats/{chatId}/messages?beforeSeq=…&limit=50    (history, scrolling up)
  POST /v1/groups   {name, memberIds}
```
`clientMsgId` is an **idempotency key** (Week 6): if the phone resends after a network blip, the server sees the same id and doesn't store the message twice.

### Step 4. Data model
| Table | Key | Fields | Main access pattern |
|---|---|---|---|
| `messages` | partition key **`chat_id`**, sorted by **`seq`** | message_id, sender_id, text, sent_at | "the last 50 messages of chat X", "messages of chat X after seq N" |
| `chat_members` | chat_id → user_id | role, joined_at | "who is in this group?" |
| `user_chats` | user_id → chat_id | last_read_seq | "my chat list" |

**Which database?** Almost all traffic is "append a message to a chat" and "read a chat's recent messages, in order". No joins, huge volume, writes ≫ anything else. A **wide-column NoSQL store (Cassandra / HBase style)** fits: the partition key `chat_id` keeps one chat's messages together on one shard, sorted by `seq`, and it scales writes by adding machines. (Week 4: choose the store **because of** the access pattern; say that sentence.)

**Ordering:** each chat has a counter, and every message gets the next **`seq`** (1, 2, 3, …) when the server stores it. The phones sort by `seq`, not by the phone's clock (phone clocks are wrong all the time). One way: the chat's counter lives in Redis (`INCR chat:{id}:seq`, atomic), or in the shard that owns the chat.

### Step 5. Diagram and the two main paths
```mermaid
flowchart TD
    A[Asha's phone] <-->|WebSocket| CS1[Chat server 1]
    B[Bharat's phone] <-->|WebSocket| CS2[Chat server 2]
    LB[Load balancer] -.->|"new connections"| CS1
    LB -.-> CS2
    CS1 --> SR[(Session registry<br/>Redis: user → chat server)]
    CS1 --> MS[(Message store<br/>Cassandra, sharded by chat_id)]
    CS1 -->|"forward to Bharat's server"| CS2
    CS1 -->|"Bharat is offline"| Q[[Kafka: offline / push events]]
    Q --> PN[Push notification workers]
    PN --> APNS[APNs / FCM]
    CS1 --> PR[(Presence<br/>Redis keys with TTL)]
```

**Send path, Bharat online:** Asha's phone sends on its WebSocket to chat server 1 → server 1 gives it the next `seq`, writes it to the message store → acks Asha (**one tick**) → looks up "which server holds Bharat?" in the session registry → forwards to chat server 2 → server 2 pushes it down Bharat's WebSocket → Bharat's phone sends `delivered` → it flows back to Asha (**two ticks**). When Bharat opens the chat, `read` → **blue ticks**.

**Send path, Bharat offline:** the registry has no server for Bharat. The message is already safe in the store; server 1 publishes an event to Kafka and a worker sends a **push notification** (APNs for iPhone, FCM for Android). When Bharat's app reconnects, it asks "messages after my last `seq` for each chat" and gets everything it missed. **The message store is the truth; the WebSocket is only the fast path.**

### Step 6. Deep dives (pick 2 in the interview)

**a) Which server is Bharat connected to?** Each chat server, when a user connects, writes `user:{id} → server-17` into Redis (with a TTL, refreshed by heartbeats). To deliver, look it up and forward server-to-server. If the key is missing or stale, treat the user as offline (the message is stored anyway, so nothing is lost).

**b) Group messages (fan-out).** A message to a 200-member group is stored **once** (one row in the group's chat). Then it's delivered to each online member: look up their servers and forward. With groups capped at ~256, this fan-out is fine. (For a channel with 1M followers you would not do this per message; see the news feed's celebrity problem in §2.)

**c) Delivered / read for groups.** Don't store a row per member per message. Store **per member, per chat: `last_delivered_seq` and `last_read_seq`**. "Read up to 57" marks everything up to 57 at once. One small update instead of hundreds.

**d) Online / last seen (presence).** The app sends a heartbeat every ~30 s; the server sets `presence:{user}` in Redis with a 60-second TTL. Key exists → online; key expired → offline, show the last heartbeat time. This is deliberately **approximate**: a user who loses signal looks online for up to a minute, and that's an acceptable trade-off (availability over accuracy, Week 5).

**e) 4-part failure answer: "a chat server dies".**
- **Failure:** chat server 2 crashes; its 100k WebSockets drop.
- **Impact / SPOF?** Not a SPOF: those users are briefly disconnected; no stored message is lost, because messages are written to the store **before** the sender gets the tick.
- **Fix:** the apps reconnect (with a random delay, so 100k phones don't all hit at the same second) through the load balancer to other servers.
- **How:** on reconnect, each app sends its last `seq` per chat and fetches what it missed; the new server updates the session registry. Messages sent to them during the gap were stored and are delivered then (plus push notifications meanwhile).

### Step 7. Wrap-up
Monitor: message send latency (p99), undelivered message count, open connections per server. Next with more time: end-to-end encryption, media, multi-device sync.

### Interview answer, chat (4 lines)
"Phones keep a WebSocket to a chat server; a Redis registry maps each user to their server. A message gets a per-chat sequence number, is written to a Cassandra-style store partitioned by chat id, acked to the sender, then forwarded to the recipient's server, or turned into a push notification if they're offline. The store is the source of truth: on reconnect the app fetches everything after its last sequence number. Ticks are per-chat 'delivered up to' and 'read up to' counters, and presence is a heartbeat key with a TTL."

---

## 2. Design a news feed with photos (Instagram / Twitter / LinkedIn home)

### Step 1. Requirements
- **Functional:** create a post (text + up to a few **photos**); follow / unfollow; the **home feed**: posts from people I follow, newest first, scrolling forever; view one user's profile posts.
- **Out of scope:** likes and comments (mention you'd store them separately with counters), ranking by ML ("newest first for now; ranking would reorder the candidate list"), search, ads, stories.
- **Non-functional:** feed loads fast (< ~200 ms), very **read-heavy**; a new post showing up a few seconds late is fine (**eventual consistency**); photos must never be lost.

### Step 2. Estimates
- 300M daily users. Each opens the feed ~10 times a day → **3×10⁹ feed reads/day ≈ 35k/s**, peak ~100k/s.
- 1 in 5 users posts once a day → **60M posts/day ≈ 700/s**. Read:write ≈ **50:1** → "optimize for reads, with a cache".
- Half the posts have one photo, ~2 MB stored in a few sizes → 30M × 2 MB = **60 TB of photos a day**. That's why photos go in **object storage**, not in the database.
- Post rows: 60M × 1 KB = 60 GB/day. Fine for a sharded DB.

### Step 3. API
```
POST /v1/media/upload-url   {contentType, size}        → {mediaId, uploadUrl}   (see the upload flow)
POST /v1/posts              {text, mediaIds[]}          → 201 {postId}   (Idempotency-Key header)
GET  /v1/feed?cursor=…&limit=20                         → {posts[], nextCursor}
GET  /v1/users/{id}/posts?cursor=…&limit=20
POST /v1/users/{id}/follow    DELETE /v1/users/{id}/follow
```

**Cursor pagination, not page numbers.** `?page=3` (OFFSET 40) breaks on a feed: new posts arrive at the top while you scroll, so page 3 now repeats posts you saw on page 2, and a big OFFSET makes the DB skip thousands of rows. A **cursor** says "the 20 posts older than post id X" (`WHERE post_id < X ORDER BY post_id DESC LIMIT 20`): stable and fast. The cursor is the last post id the client saw.

**Time-sortable ids.** If post ids grow with time, "newest first" is just "biggest id first", and the cursor is just an id. A common scheme (Twitter's *Snowflake*): a 64-bit number = **milliseconds since a start date** (41 bits) + **machine id** (10 bits) + **a counter within that millisecond** (12 bits). Every server makes ids alone, with no central counter, and they sort by time. Chat message ids can use the same scheme.

### Step 4. Data model
| Data | Where | Key / shape | Access pattern |
|---|---|---|---|
| users | SQL (or any) | user_id | profile by id |
| follows | sharded table / NoSQL | two copies: `(follower_id → followee_id)` and `(followee_id → follower_id)` | "whom do I follow?" and "who follows me?" (needed for fan-out) |
| posts | sharded by **author_id**, sorted by post_id | post_id, author_id, text, media keys, created_at | "posts by user X, newest first"; "post by id" |
| home feeds | **Redis**, one list per user | `feed:{userId}` → the newest ~500 post ids | "the 20 newest post ids for me after cursor X" |
| photos | **object storage** (S3 or similar) | key `media/{mediaId}/{size}.jpg` | written once, read many times through the CDN |

### Step 5. The core decision: when do you build the feed?
| | **Fan-out on write (push)** | **Fan-out on read (pull)** |
|---|---|---|
| How | when Asha posts, add the post id to the feed list of **every follower** | when Bharat opens the feed, fetch the recent posts of **everyone he follows** and merge them |
| Feed read | very fast: read one Redis list | slow: hundreds of queries + merge on every load |
| Post write | slow for big accounts: 1 post × N followers | cheap: one row |
| Breaks when | a **celebrity** with 50M followers posts: 50M list updates for one post | a user follows thousands of accounts |

**The answer interviewers want: hybrid.**
- Normal users (say < 10k followers): **push**. A Kafka event `PostCreated` → fan-out workers add the post id to each follower's Redis feed list (trim it to ~500).
- Celebrities: **don't push**. When a user loads their feed, read their pre-built list **and** pull the recent posts of the few celebrities they follow, then merge by post id (newest first).
- Inactive users (not logged in for 30 days): skip them during fan-out; build their feed by pulling when they come back.

```mermaid
flowchart TD
    C[Client] --> LB[Load balancer]
    LB --> PS[Post service]
    LB --> FS[Feed service]
    PS --> PDB[(Posts DB<br/>sharded by author_id)]
    PS -->|"PostCreated"| K[[Kafka]]
    K --> FO[Fan-out workers]
    FO --> G[(Follow graph)]
    FO --> FC[(Feed cache<br/>Redis list per user)]
    FS --> FC
    FS -->|"celebrity posts + post details"| PDB
    FS --> PC[(Post cache<br/>Redis: post_id → post)]
```

**Read path:** `GET /feed` → feed service reads 20 post ids after the cursor from `feed:{me}` (+ merges celebrity posts) → fetches the post details from the **post cache** (one batch `MGET`; misses go to the posts DB) → returns posts with **CDN URLs** for the photos. The client then downloads the photos from the CDN, not from your servers.

**Write path:** `POST /posts` → store the post row → publish `PostCreated` to Kafka (through the outbox, Week 6, so the event isn't lost) → return 201. The fan-out happens in the background; followers see the post a few seconds later. That's the eventual consistency you accepted in step 1.

### Photos: object storage, CDN and the upload flow
**Why not store photos in the database?** A DB is built for small rows and queries. 60 TB a day of 2 MB blobs would make it huge, slow to back up and expensive. **Object storage** (Amazon S3, Azure Blob Storage, Google Cloud Storage) is made for this: you store a file under a key and get it back by key; it's cheap, stores several copies for you (S3 is designed for 99.999999999% durability) and grows without limits. The DB keeps only the **key**.

**Upload without passing the bytes through your servers:**
```mermaid
flowchart TD
    A["1. App: POST /media/upload-url"] --> B["2. Media service creates mediaId<br/>and a pre-signed URL (valid 10 min)"]
    B --> C["3. App uploads the photo bytes<br/>straight to object storage with that URL"]
    C --> D["4. Object storage emits 'file uploaded'<br/>event to Kafka"]
    D --> E["5. Image workers make sizes:<br/>thumbnail, 640px, 1080px"]
    E --> F["6. App: POST /posts with mediaIds"]
    F --> G["7. Readers load photos through the CDN"]
```
- A **pre-signed URL** is a link to one storage key that the server signs; it allows exactly one upload for a few minutes. Your app servers never handle 2 MB uploads, so they stay small and fast.
- Resizing is **async** (Week 6): a queue of image jobs. Until it's done, show a placeholder or the original.
- Phones download the size that fits their screen, from the **CDN**. Photos never change after upload, so the CDN can cache them for a very long time (Week 3).

### Step 6. Deep dives
**a) The celebrity problem:** the hybrid above. Give the threshold and say it's tunable.

**b) Hot posts:** a viral post is read millions of times. Its details sit in the post cache (Redis); for extreme cases keep a copy in each feed server's own memory for a few seconds. (Week 3: the hot-key fix.)

**c) 4-part failure answer: "the feed cache (Redis) node dies".**
- **Failure:** one Redis shard holding 1/20 of the users' feed lists goes down.
- **Impact / SPOF?** Those users can't load a pre-built feed. Not a SPOF if each shard has a replica.
- **Fix:** a replica takes over (Redis Sentinel / cluster failover, seconds). If the lists are lost entirely, rebuild on demand: the feed service falls back to **pull** (fetch recent posts of the people they follow) for those users and refills their list.
- **How:** the feed is a **cache**, rebuildable from the posts DB + follow graph, so losing it costs speed, never data. Say that sentence: it's why it's fine to keep feeds in memory.

**d) Unfollow:** remove the person's posts from the cached list lazily: filter them out at read time and let the list age out.

### Step 7. Wrap-up
Monitor feed latency p99, fan-out lag (time from post to appearing in feeds), CDN hit rate. Next: ranking (score the candidate posts), likes/comments counters, abuse filtering.

### Interview answer, news feed (4 lines)
"Posts are stored sharded by author with time-sortable ids; photos go straight to object storage through pre-signed URLs, get resized asynchronously and are served from a CDN. On post, a Kafka event drives fan-out workers that push the post id into each follower's Redis feed list, except for celebrities, whose posts are pulled and merged at read time. A feed read is one Redis range plus a batched post-cache lookup, paged with a cursor. The feed cache is rebuildable from the posts and follow graph, so losing it only costs latency."

---

## 3. Design a notification system

### Step 1. Requirements
- **Functional:** other services (orders, payments, chat, marketing) ask us to notify a user by **push, SMS or email**; messages come from **templates** ("Your order {orderId} is out for delivery"); users choose what they want per type and channel (**preferences**, opt-outs); OTPs and security alerts must go out even if marketing is switched off.
- **Out of scope:** building the SMS/email/push delivery itself. We call providers: **APNs/FCM** for push, an SMS gateway, an email provider.
- **Non-functional:** OTPs fast (seconds); no notification lost; **no duplicates** (two "payment received" SMS for one payment look like a bug, or a fraud); handle spikes (a marketing campaign to 50M users); one slow provider mustn't block the others.

### Step 2. Estimates
- 10M push + 2M SMS + 5M email a day ≈ 17M/day ≈ **200/s** average. Campaigns make the peak far higher: 50M in an hour ≈ **14k/s**. That's why there's a **queue** in the middle (load levelling, Week 6).

### Step 3. API (internal, called by other services)
```
POST /v1/notifications
  Idempotency-Key: payment-98123-received
  {userId, type: "PAYMENT_RECEIVED", channels?: [...], data: {amount: "₹500.00"}, priority: "HIGH"}
→ 202 Accepted {notificationId}
```
**202, not 200:** "accepted, will be sent soon". The caller never waits for the SMS provider.

### Step 4. Data model
| Data | Store | Notes |
|---|---|---|
| templates | SQL | (type, channel, language) → text with placeholders |
| user preferences | SQL + cache | (user, type, channel) → on/off; quiet hours |
| device tokens / phone / email | SQL | a user can have several devices |
| notification log | NoSQL, by user_id + time | status: QUEUED → SENT → DELIVERED / FAILED; also the dedupe record |

### Step 5. Diagram
```mermaid
flowchart TD
    S1[Order service] --> NS[Notification service]
    S2[Payment service] --> NS
    S3[Marketing campaign job] --> NS
    NS --> P[(Preferences + templates<br/>cached)]
    NS --> D[(Dedupe store<br/>idempotency keys)]
    NS --> RL[Per-user rate limiter]
    NS --> KP[[Kafka: push]]
    NS --> KS[[Kafka: sms]]
    NS --> KE[[Kafka: email]]
    KP --> WP[Push workers] --> FCM[APNs / FCM]
    KS --> WS[SMS workers] --> SMSP[SMS provider A / B]
    KE --> WE[Email workers] --> EP[Email provider]
    WS -->|"failed 5 times"| DLQ[[Dead-letter queue]]
```

**Flow:** validate → **dedupe** (seen this idempotency key? return the old `notificationId`) → load the **preferences** (drop channels the user turned off, unless it's an OTP/security type) → **rate limit per user** (Week 7: e.g. at most 3 marketing pushes a day) → render the **template** → put one message on **each channel's topic** → return 202. Workers call the provider and record the status.

**Why one topic per channel?** If the SMS provider is slow, SMS messages pile up in their own topic while push and email keep flowing. One shared queue would let one slow provider delay everything (Week 6: the queue isolates failures).

**Priorities:** OTPs and alerts go to a separate **high-priority** topic with its own workers, so a 50M-message campaign never delays someone's login OTP.

### Step 6. Deep dives
**a) No duplicates, no losses.** Kafka workers are at-least-once (Week 6), so a worker may crash after the provider sent the SMS but before committing the offset, and the message comes back. Fixes, in layers: the API dedupes on the **idempotency key**; the worker records `notificationId → SENT` before committing, and checks it first; and it passes `notificationId` to the provider as **its** idempotency key where the provider supports one. Say honestly that a tiny window remains with providers that don't, and that for SMS this is usually accepted.

**b) Retries and the dead-letter queue.** Provider errors that may pass (timeout, 503) → retry with **exponential backoff + jitter** (1 s, 2 s, 4 s, … plus a random bit, so thousands of retries don't hit the provider at the same second). Errors that won't pass (invalid phone number, uninstalled app) → don't retry; mark FAILED. After ~5 tries → the **dead-letter queue**, where someone can look at it and replay it.

**c) 4-part failure answer: "the SMS provider is down".**
- **Failure:** provider A returns errors for every SMS.
- **Impact / SPOF?** OTP logins fail: users can't sign in. With one provider, it **is** a SPOF for SMS.
- **Fix:** a second provider (B). The SMS workers fail over to B when A's error rate passes a threshold, and try A again later.
- **How:** a **circuit breaker** in the worker: after, say, 50% errors in 30 seconds it "opens" and sends everything to B, then every minute lets one test request through to A; when that works, it "closes" again. Meanwhile, the messages that failed are retried from Kafka, so none are lost.

**d) Campaigns:** don't call the API 50M times in a loop from one job. The campaign job writes the user list in batches; the service accepts batches and the per-channel topics absorb the burst. Respect quiet hours (no marketing at 2 AM): a delayed send is just a message scheduled for later.

### Step 7. Wrap-up
Monitor: queue lag per topic, send success rate per provider, OTP end-to-end time (p99). Next: delivery/open tracking, A/B testing templates, user-level "digest" (batch 10 likes into one push).

### Interview answer, notifications (4 lines)
"Services call one notification API that returns 202 and dedupes on an idempotency key. It applies user preferences, a per-user rate limit and a template, then puts the message on a Kafka topic per channel, with a separate high-priority path for OTPs. Channel workers call push, SMS and email providers with exponential-backoff retries, a dead-letter queue, and a circuit breaker that fails over to a second SMS provider. Workers record each notification's status before committing, so redeliveries don't send twice."

---

## 4. Patterns you'll reuse (all three designs)

| Problem | Pattern | Where |
|---|---|---|
| server must push to the client | WebSocket (+ push notifications when offline) | chat |
| order within a conversation / feed | per-chat sequence numbers, time-sortable ids | chat, feed |
| big files | object storage + pre-signed upload URL + CDN | feed, chat media |
| slow side work | Kafka + workers (async) | all three |
| one item to many people | fan-out; hybrid push/pull for huge audiences | feed, group chat |
| duplicates from retries | idempotency key + "already processed?" record | chat send, notifications |
| scrolling a changing list | cursor pagination | feed, chat history |
| a cache you can lose | rebuildable from the source of truth | feed lists, presence |

---

## 5. Practice questions (answer out loud, 2–4 lines each)

1. Why WebSockets for chat and not polling every 2 seconds? Give one number that shows the cost of polling for 200M online users.
2. Two messages sent in the same second by two people in a group show up in different orders on different phones. How does your design prevent that?
3. In your chat design, Bharat is offline for 3 days. When he opens the app, how does he get every missed message, in order, without duplicates?
4. A user with 40M followers posts. Walk through what happens with fan-out on write, and what you do instead.
5. Why `?cursor=` and not `?page=` for the feed? Describe the bug a user would see with pages.
6. Why do photos go to object storage through a pre-signed URL instead of `POST /posts` with the file in the body? Give two reasons.
7. The notification service called the SMS provider, the SMS went out, and then the worker crashed before committing its Kafka offset. What happens next, and how do you stop the user getting two SMS?
8. 4-part failure answer: "The Redis cluster holding the session registry (user → chat server) goes down." (failure → impact / SPOF → fix → how)
9. A marketing campaign to 50M users starts at 10:00. At 10:01 OTP SMS take 4 minutes to arrive. What went wrong in the design, and what's the fix?
