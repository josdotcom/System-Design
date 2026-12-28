# HLD Day 1: How a request travels (notes closed, from memory)

Start time: 17:28 (Mon, Dec 28)
End time: 18:04 · Time taken: 36 min (including reading the notes)

## 1. The flow
The user types `shop.com/cart` and presses Enter. Write every step in order, and which box (component) it goes through, until the page shows.
Draw it on paper or as arrows here, for example `Browser -> ... -> ...`.
See this - C:\Users\anu\Desktop\Prep\System-Design\phase1\week01\day1\image.png

## 2. One or two lines on each
- DNS: A server that converts readable domain address to IPs
- TCP vs UDP: TCP -> transmission control protocol - a serial reliable connection that cares about order of data packets eg - chat application , UDP -> Unified datagram protocol is a unreliable but fast connection protocol which do not care about the order but its fast and sometimes drops packet too used in video calls games etc
- TLS / HTTPS: TLS is enctrytion on transport layer - Transport layer security , HTTPS -> Hypertext transfer protocol (secured)
- CDN: Content delivery network which caches/ downloads the the region specific data for regional users 
- Load balancer (L4 vs L7): Dont know
- Stateless server: Stateless server are server that do not store any session on server so adding and removing a server is absolutely a piece of cake


## 3. The user is in India and the servers are in the US. What changes, and what do you do about it?
The latency will be high because of continent accross travel for a request. you can put a cdn to store the frequently access data used by indian user.

---
## Claude's review (after you say done)

**Result:** 36 min · flow in the right order, but it stops halfway (no response or render) · concepts: 2 solid, 3 partly right, 1 blank

**Good**
- The order is exactly right: DNS → TCP → TLS → HTTP → CDN → load balancer → app servers → Redis → DB.
- Cache drawn correctly: Redis first, the DB only on a cache miss.
- Multiple app servers behind the load balancer: correct.
- TCP vs UDP: the right trade-off (reliable and ordered vs fast and lossy), with good examples.
- Stateless server: correct, and you said why it matters (adding and removing servers is easy).
- "Don't know" for the load balancer: honest, and better than guessing.
- India question: latency and a CDN are both correct.

**Fix**
- The flow stops at the DB. It's missing the response back and the browser rendering the page, then fetching JS/CSS/images.
- CDN step: static files are answered at the CDN. Only dynamic requests (like `/cart`) go on to the load balancer.
- UDP stands for **User** Datagram Protocol, not "Unified".
- DNS is a system of servers, not one server. Add that answers are cached (browser, OS, resolver) for the TTL.
- TLS also **proves the server's identity** with a certificate. HTTPS = HTTP sent over TLS; you only spelled out the acronym.
- CDN: it caches the **same** content close to every region, not "region-specific data".
- Load balancer: learn the one-liner below. It comes up in every HLD round.
- India: a CDN only speeds up static files. The cart is dynamic, so you also need servers in an India region.
- Stateless server: say where the session goes instead (a cookie/JWT, or Redis).

**Verdict:** the flow is strong. The one-liners need a second pass: load balancer, CDN and TLS.

---

## Refined answer

### 1. The flow
1. **DNS:** the browser needs shop.com's IP. It checks the browser cache, then the OS cache, then asks a resolver, which asks root → `.com` → shop.com. Each answer is cached for its TTL. The IP returned is usually a CDN edge near the user.
2. **TCP handshake** with that IP, so there's a reliable connection.
3. **TLS handshake:** the server proves who it is with its certificate, and both sides agree on an encryption key.
4. **HTTP request:** `GET /cart`, carrying the cookie/JWT that says which user this is.
5. **CDN edge:** static files (JS, CSS, images) are answered right here. `/cart` is dynamic (it's this user's cart), so it goes on to the origin.
6. **Load balancer** picks one app server, for example App server 2.
7. **App server** checks Redis for `cart:user42`. Hit: use it. Miss: read Postgres, then put the result in Redis for next time.
8. **Response** goes back: app server → load balancer → CDN → browser (for example 200 OK with the cart data).
9. **Browser renders** the page, then fetches the JS/CSS/images it needs, mostly from the CDN.

```
Browser --1 DNS--> resolver (root -> .com -> shop.com) --IP--> Browser
Browser --2 TCP, 3 TLS, 4 GET /cart--> CDN edge --static: answered here
                                      CDN edge --dynamic--> Load balancer --> App server 1 / 2 / 3
                                                            App server --> Redis (hit) | Postgres (miss)
Response: App server -> LB -> CDN -> Browser --> render, then fetch assets
```

### 2. One-liners
- **DNS:** a distributed system that turns a name into an IP address. Answers are cached at every layer (browser, OS, resolver) for as long as their TTL says. Also used for routing: GeoDNS sends users to the nearest region.
- **TCP vs UDP:** TCP (Transmission Control Protocol) is connection-based, reliable and ordered; lost packets are resent. HTTP/1.1 and HTTP/2 use it. UDP (User Datagram Protocol) has no connection, no resend and no ordering, so it's faster. Video calls, games, DNS and QUIC/HTTP/3 use it.
- **TLS / HTTPS:** TLS (Transport Layer Security) encrypts the traffic and proves the server's identity with a certificate. HTTPS is just HTTP sent over TLS.
- **CDN:** servers spread around the world, close to users, that cache static (sometimes dynamic) content. This cuts latency for users and load on your own servers.
- **Load balancer (L4 vs L7):** spreads incoming requests across many servers so no single one is overloaded. **L4** works at the TCP level (IP and port). It doesn't read the request, so it's very fast. **L7** reads the HTTP request, so it can route by path, header or cookie (for example `/api` → API servers, `/images` → image servers).
- **Stateless server:** keeps no user session in its own memory, so any server can handle any request and you can add or remove servers freely. The session lives in a cookie/JWT on the client, or in a shared store like Redis.

### 3. India user, US servers
- **What changes:** every round trip crosses the ocean, so latency jumps. A page needs several round trips (DNS, TCP, TLS, then the request), so the delay adds up.
- **What to do:**
  1. A **CDN** with edges in India for static files.
  2. A **regional deployment:** app servers, with a copy of the data, in an India region for dynamic data like the cart.
  3. **GeoDNS** to send Indian users to the India region.

