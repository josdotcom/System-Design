# Midterm Paper 4: HLD (45 minutes)

> ## ⛔ STOP: open this only on **Fri, Mar 12**, when the timer starts.
> Better: tell Claude **"start midterm paper 4"**. I'll play the interviewer: I'll answer your requirement questions, and in the deep dives I'll push on "what if X fails?" and "where's the bottleneck?".

&nbsp;

&nbsp;

&nbsp;

&nbsp;

&nbsp;

## Rules
- **45 minutes**, using the framework in `templates/hld_framework.md` (Week 7). You may have the **step names and times** on a sticky note; nothing else.
- Work on paper or a whiteboard app. Draw the diagram; don't just describe it.
- If you sit it alone: talk out loud, write as you go, and **you** choose the 2 deep dives. Then grade yourself with the rubric.
- Every "what if X fails?" gets the 4-part answer: **failure → impact / SPOF → fix → how**.

---

## The question

> **"Design Instagram."**

That's all an interviewer will say. The rest is yours to ask. (If you're with me, I'll answer your questions. If you're alone, use these answers, but only **after** you've written your own questions down.)

<details><summary>Interviewer's answers to the usual questions (open after you've written your questions)</summary>

- **Core features:** post a photo with a caption; follow / unfollow users; a **home feed** of recent posts from the people you follow; **like** a post and see its like count. That's the scope for 45 minutes.
- **Out of scope:** video / reels, stories, comments, direct messages, search, ads, ranking with machine learning. (A feed sorted by time is fine.)
- **Scale:** 500 million daily active users. About 100 million new photos per day. A typical user opens the feed about 10 times a day.
- **Photos:** a few MB from the phone; the app shows smaller versions.
- **Latency:** the feed should load in under ~500 ms. A new post may take a few seconds to appear in followers' feeds.
- **Consistency:** a like count that's a little behind is fine. A post must never be lost once the user sees "posted".
- **Celebrities:** some accounts have 100M+ followers.

</details>

---

<details><summary>🔑 Rubric + model answer (open only after the 45 minutes)</summary>

## Rubric (14 marks; **pass = 10, all 7 steps reached, and the deep dives ≥ 2.5 / 4**)

| Step | Marks | Full marks look like |
|---|---|---|
| 1. Requirements | 2 | 3–5 functional features **and** an explicit out-of-scope list; non-functional: scale, latency, availability vs consistency (and which wins **where**), durability of posts |
| 2. Estimates | 2 | Upload QPS, feed QPS (avg + peak), photo storage per year, and one sentence on what the numbers **decide** (e.g. "read-heavy → cache + CDN", "PBs → object store, not a DB") |
| 3. API | 1.5 | 4–5 endpoints with request / response; pagination on the feed (cursor); idempotency key on create-post |
| 4. Data model | 2 | Entities + key fields + **access patterns**, then the storage choice **because of** them; where photos live vs where metadata lives |
| 5. Diagram + paths | 2 | A diagram with LB, services, cache, DB, object store, CDN, queue; walk **one write path** (upload) and **one read path** (feed) |
| 6. Deep dives (2) | 4 | 2 marks each: a real bottleneck, a fix, the trade-off, numbers. Strong picks: feed fan-out + celebrities; photo upload pipeline; hot like counters; a failure (cache / DB primary / a region) with the 4-part answer |
| 7. Wrap-up | 0.5 | Monitoring (feed latency p99, upload errors, queue lag), what you'd do next |

Common ways to lose marks: designing before asking anything; storing images in the database; one diagram box called "backend"; numbers that never change a decision; "we'd use Kafka" with no reason; no mention of celebrities when the feed is the core feature; no SPOF talk.

---

## Model answer (one good one; yours can differ)

### 1. Requirements
- **Functional:** upload a photo + caption; follow / unfollow; home feed (newest first, paginated); like / unlike + like count.
- **Out of scope:** video, stories, comments, DMs, search, ranking, ads.
- **Non-functional:** 500M DAU; feed p99 < 500 ms; **availability over consistency** for feed and likes (a post appearing a few seconds late or a like count off by a few is fine); **durability** for posts and photos (never lose an acknowledged upload); read-heavy.

### 2. Estimates (1 day ≈ 10⁵ s)
| Quantity | Working | Result |
|---|---|---|
| Uploads | 100M / 10⁵ s | ≈ **1,000 /s** avg, ~3,000 /s peak |
| Feed loads | 500M × 10 = 5B / 10⁵ s | ≈ **50,000 /s** avg, ~150,000 /s peak |
| Read : write | 50,000 : 1,000 | ≈ **50 : 1** → read-optimised: precomputed feeds + caches |
| Photo storage | 100M × ~2 MB (original + 3 resized sizes) | ≈ 200 TB/day → **~70 PB/year** → object store, never the DB |
| Post metadata | 100M × ~1 KB | ≈ 100 GB/day → ~36 TB/year → must be **sharded** |
| Image egress | 5B feed loads × ~10 images × ~200 KB | ≈ 10 PB/day ≈ 100 GB/s → only a **CDN** can serve that |
| Likes | say 1B/day | ≈ 10,000 /s, and very uneven (celebrity posts) |

### 3. API
```
POST   /v1/media/upload-url                       → { uploadUrl, mediaId }     (pre-signed URL for the object store)
POST   /v1/posts      { mediaId, caption }        → { postId }                 (Idempotency-Key header: a retry doesn't post twice)
GET    /v1/feed?cursor=<postId>&limit=20          → { posts: [...], nextCursor }
POST   /v1/users/{id}/follow    DELETE /v1/users/{id}/follow
POST   /v1/posts/{id}/like      DELETE /v1/posts/{id}/like     → 204
```
Cursor pagination, not page numbers: new posts arrive at the top all the time, and offsets would repeat or skip posts.

### 4. Data model
| Data | Key fields | Access pattern | Store |
|---|---|---|---|
| Photos (bytes) | `mediaId` → object | write once, read many, huge | **Object storage** (S3-like) + **CDN** in front |
| Posts | `postId` (time-sortable), `userId`, `mediaKey`, `caption`, `createdAt` | "posts by user X, newest first"; get post by id | Sharded DB, **shard key `userId`** (a user's posts on one shard) |
| Follows | `(followerId, followeeId)` | "who follows X?" (fan-out), "whom does X follow?" | Sharded table, stored **both ways** (by follower and by followee) |
| Likes | `(postId, userId)` primary key | "did I like it?", count per post | Sharded by `postId`; the **count** kept separately (deep dive 2) |
| Home feed | `userId` → list of recent `postId`s | read the first 20, very often | **Redis list per user**, capped at ~500 ids |

### 5. Diagram

```mermaid
flowchart TD
    C[Mobile app] --> CDN[CDN: photos]
    CDN --> OS[(Object storage)]
    C --> LB[Load balancer]
    LB --> API[API servers, stateless]
    API --> PS[Post service]
    API --> FS[Feed service]
    API --> LS[Like service]
    API --> GS[Follow service]
    PS --> PDB[(Posts DB, sharded by userId)]
    PS --> K[[Kafka: post-created]]
    K --> FO[Fan-out workers]
    K --> RS[Resize workers]
    RS --> OS
    FO --> GS
    FO --> FC[(Feed cache: Redis list per user)]
    FS --> FC
    FS --> PC[(Post cache: Redis)]
    PC --> PDB
    GS --> GDB[(Follows DB)]
    LS --> LC[(Like counters: Redis)]
    LS --> LDB[(Likes DB, sharded by postId)]
    C -. uploads bytes with pre-signed URL .-> OS
```

**Write path (upload):** app asks for an upload URL → uploads the photo **directly to object storage** (the bytes never pass through our API servers) → `POST /posts` with the `mediaId` → post row written (the user sees "posted" only after this commit: durability) → `post-created` event on Kafka → resize workers make thumbnails; fan-out workers push the `postId` to each follower's feed list.

**Read path (feed):** `GET /feed` → feed service reads the first 20 ids from the user's Redis list → fetches the post details from the post cache (misses go to the DB) → returns them with **CDN URLs**; the app loads the images from the CDN.

### 6. Deep dives (pick 2)

**A. Feed fan-out and celebrities.** Fan-out on write (push the new `postId` into every follower's list) makes reads cheap: one Redis read per feed load, which is what 150k loads/s needs. But a celebrity with 100M followers turns one post into 100M Redis writes (at 1M writes/s, ~2 minutes of one worker pool's time, and celebrities post often). **Hybrid:** fan-out on write for normal users; for accounts above ~1M followers, **don't** fan out: at read time, the feed service merges the user's precomputed list with the latest posts of the few celebrities they follow (each celebrity's recent posts are cached and hot). Trade-off: reads get a bit more work, writes stop exploding. Also: only fan out to **active** users; inactive ones get their feed built when they come back.

**B. Hot like counters.** 10k likes/s on average, but a celebrity post can get 100k likes in a minute: one row `UPDATE posts SET likes = likes + 1` becomes a hot row lock. Fix: the `(postId, userId)` row makes a like idempotent (a double tap can't count twice); the **count** lives in Redis (`INCR`), and a worker writes counts back to the DB every few seconds. For the very hottest posts, split the counter into N sub-keys and sum them on read. Trade-off: the count is a few seconds behind (agreed in requirements).

**C. Failure: the feed cache (Redis) node dies** (4-part answer). **Failure:** one Redis shard is lost. **Impact:** those users' feeds are empty or slow, and all their reads fall through to the posts DB at once (a thundering herd that can take the DB down). **Fix:** Redis replicas with automatic failover; on a miss, **rebuild** the feed from the follows list + recent posts of each followee, with request coalescing (one rebuild per user, not one per request) and a rate limit on rebuilds. **How:** consistent hashing for the feed shards so a lost node moves only its keys; alert on cache hit-rate drop.

**D. Failure: the posts DB primary of one shard dies.** **Impact:** uploads for users on that shard fail (reads still work from replicas). **Fix:** promote a replica (automatic failover); the client retries `POST /posts` with the **same idempotency key**, so a post that was committed just before the crash isn't created twice. **How:** synchronous replication to at least one replica, so an acknowledged post is never lost.

### 7. Wrap-up
Monitor feed p99 latency, upload error rate, Kafka consumer lag (fan-out delay), CDN hit rate. Next: ranking instead of pure time order; video (transcoding pipeline); multiple regions.

</details>
