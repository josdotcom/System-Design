# Week 7 Job Skills: SQL window functions · Spring Security and JWT · AI-code drill #4

This is the lighter week, so SQL has 2 problems, not 3.

| Part | When | Time |
|---|---|---|
| §1 SQL: read the notes once, then 1 problem a day | Mon, Wed | 15 min each |
| §2 Spring Boot: notes + a task on your SecureAuth repo | Sat | 60 min |
| §3 AI-code drill | Sun | 15 min |

---

## 1. SQL: window functions (ranking)

### 1.1 What a window function is
`GROUP BY` squashes each group into one row. A window function computes something over a group of rows **and keeps every row**.

```sql
runs(id, runner, club, minutes)
1  Asha   Red   50
2  Bilal  Red   45
3  Chen   Red   45
4  Divya  Blue  40
5  Esha   Blue  52
```

```sql
SELECT runner, club, minutes,
       AVG(minutes) OVER (PARTITION BY club) AS club_avg
FROM runs;
-- Asha  Red  50  46.67
-- Bilal Red  45  46.67
-- Chen  Red  45  46.67
-- Divya Blue 40  46.00
-- Esha  Blue 52  46.00
```

| Part | Meaning |
|---|---|
| `OVER (…)` | "this is a window function" |
| `PARTITION BY club` | the groups (like `GROUP BY`, but rows are kept). Leave it out to use the whole table as one group |
| `ORDER BY minutes` | the order inside each group; ranking needs it |

### 1.2 The three ranking functions
`… OVER (ORDER BY minutes)` on the Red club plus Divya, fastest first:

| runner | minutes | `ROW_NUMBER()` | `RANK()` | `DENSE_RANK()` |
|---|---|---|---|---|
| Divya | 40 | 1 | 1 | 1 |
| Bilal | 45 | 2 | 2 | 2 |
| Chen | 45 | 3 | 2 | 2 |
| Asha | 50 | 4 | 4 | 3 |

| Function | On a tie | Use it when |
|---|---|---|
| `ROW_NUMBER()` | still gives different numbers (the order between tied rows is arbitrary) | you want exactly one row per position |
| `RANK()` | same number, then **skips** (1, 2, 2, 4) | sports-style ranking |
| `DENSE_RANK()` | same number, **no gap** (1, 2, 2, 3) | "top 3 different values", "2nd highest value" |

### 1.3 Top N per group
"The 2 fastest times in each club, with ties."
```sql
SELECT club, runner, minutes
FROM (
    SELECT club, runner, minutes,
           DENSE_RANK() OVER (PARTITION BY club ORDER BY minutes) AS rnk
    FROM runs
) ranked
WHERE rnk <= 2;
```
You can't write `WHERE DENSE_RANK() OVER (…) <= 2` directly. `WHERE` runs before `SELECT` (Week 4, §1.1), and window functions are computed in the `SELECT` step. So you compute the rank in an inner query and filter in the outer one.

The same query with a **CTE** (`WITH`), which names the inner query first and reads top to bottom:
```sql
WITH ranked AS (
    SELECT club, runner, minutes,
           DENSE_RANK() OVER (PARTITION BY club ORDER BY minutes) AS rnk
    FROM runs
)
SELECT club, runner, minutes FROM ranked WHERE rnk <= 2;
```

### 1.4 Problems
Say before you write: **what is the partition, what is the order, and which of the three functions handles ties the way the problem wants?**

| Day | Problem | Uses |
|---|---|---|
| Mon | #178 Rank Scores (M) | §1.2 |
| Wed | #185 Department Top Three Salaries (H) | §1.3 + a join |

---

## 2. Spring Security and JWT (Sat, 60 min)

This is your strongest topic: SecureAuth is an auth service. After today you should be able to explain it in the words an interviewer expects.

### 2.1 Two different questions
| | Question | Fails with |
|---|---|---|
| **Authentication** | Who are you? | 401 |
| **Authorization** | Are you allowed to do this? | 403 |

### 2.2 Where security runs
```mermaid
flowchart TD
    A[HTTP request] --> B[Security filter chain]
    B -->|no or bad token| X[401]
    B -->|valid token, not allowed| Y[403]
    B -->|allowed| C[DispatcherServlet]
    C --> D[Controller]
```
Security is a chain of **filters** that run before the request reaches any controller (Week 4, §2.4). In ASP.NET Core this is `UseAuthentication()` and `UseAuthorization()` in the middleware pipeline.

### 2.3 The configuration
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()          // login and register are open
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```
| Line | Why |
|---|---|
| `STATELESS` | the server keeps no session; every request carries its own token. Any server can handle any request (Week 2 HLD, stateless services) |
| `csrf.disable()` | CSRF attacks ride on cookies the browser sends by itself. A token sent in the `Authorization` header is not sent automatically, so the protection isn't needed for this kind of API |
| `permitAll()` on `/auth/**` | you can't require a token to get a token |

Older code extends `WebSecurityConfigurerAdapter`. That class was removed in Spring Security 6; the `SecurityFilterChain` bean above is the current way.

### 2.4 Passwords
- Never store the password. Store a **hash** from a slow, salted algorithm: BCrypt, or Argon2.
- **Salted:** a random value is mixed in, so two users with the same password get different hashes, and precomputed hash tables are useless.
- **Slow on purpose:** a cost setting makes each guess expensive for an attacker who stole the table.
- Check with `passwordEncoder.matches(rawPassword, storedHash)`. You never decode a hash.
- SHA-256 or MD5 alone are wrong answers here: they are fast, which helps the attacker.

### 2.5 JWT
A JWT is three Base64 parts joined by dots: `header.payload.signature`.

| Part | Holds |
|---|---|
| Header | the signing algorithm |
| Payload (the claims) | `sub` (who), `exp` (expiry), `iat` (issued at), roles |
| Signature | header + payload signed with the server's secret key |

- It is **signed, not encrypted**. Anyone can read the payload, so no passwords or secrets go in it. Nobody can change it without the key, because the signature would no longer match.
- The server checks a token with the key alone, without a database or session lookup. That is the point: it scales with stateless servers.
- **The price: you can't take a token back.** It stays valid until `exp`. The usual answers: short-lived access tokens (about 15 minutes) plus a long-lived **refresh token** stored on the server, which can be deleted; or a denylist of revoked token ids in Redis with a TTL equal to the token's remaining life (Week 3 HLD).

### 2.6 The login and request flow
1. `POST /auth/login` with email + password. The service loads the user, runs `passwordEncoder.matches`, and returns a signed JWT.
2. The client sends `Authorization: Bearer <token>` on every later request.
3. A custom filter (it extends `OncePerRequestFilter`) reads the header, checks the signature and expiry, and puts the user into the `SecurityContextHolder`.
4. The rules from §2.3 (or `@PreAuthorize("hasRole('ADMIN')")` on a method) decide 200 or 403.

> **Interview answer, "How does authentication work in your project?":** "Login checks the password against a BCrypt hash and returns a short-lived signed JWT. Every request carries it in the Authorization header. A filter in the security chain verifies the signature and expiry and sets the user for that request, so the service keeps no session and any instance can serve any request. Logout and revocation are handled by …" (finish this with what SecureAuth really does).

### 2.7 Task: your 2-minute SecureAuth answer (30 min)
Open the code and answer from what is really there.

1. Where is the password hashed, and with which algorithm and cost?
2. What is in the token payload? What is the expiry? Where does the signing key come from (and is it in the repo)?
3. Which class reads the token on each request? Where is it added to the filter chain?
4. What happens on logout? Can a stolen token still be used afterwards, and for how long?
5. Give one request that returns 401 and one that returns 403.
6. **Write, then say out loud with a timer, the 2-minute answer to "Tell me about SecureAuth"**: what it does, the flow in §2.6 with your class names, one design decision and its trade-off, one thing you would improve. Send it to me. This is the answer you'll give in every interview.

---

## 3. AI-code drill #4 (Sun, 15 min)

**The prompt given to the AI:** "Write a Java class that issues login tokens that expire after 15 minutes."

```java
import java.util.HashMap;
import java.util.Map;

public class TokenStore {
    private static final long TTL_MS = 15 * 60 * 1000;
    private final Map<String, Long> issuedAt = new HashMap<>();

    public String issue(String userId) {
        String token = userId + "-" + System.currentTimeMillis();
        issuedAt.put(token, System.currentTimeMillis());
        return token;
    }

    public boolean isValid(String token) {
        long issued = issuedAt.get(token);
        return System.currentTimeMillis() - issued > TTL_MS;
    }

    public void revoke(String token) {
        issuedAt.remove(token);
    }
}
```

**Your job (15 min):**
1. Find **at least 4 problems**. For each: the call or situation, what happens, what should happen. One of them must be a **security** problem.
2. How would you test "a token is invalid after 15 minutes" without waiting 15 minutes? What has to change in the class? (Week 6 `lld_notes.md` §2.)
3. Write 4 test cases as `calls → expected result`.
4. Fix the class. Compile and run your tests.

<details><summary>🔑 Answer key (open only after you send your list)</summary>

| # | Problem | How it shows | Fix |
|---|---|---|---|
| 1 | The check is backwards | a token issued 1 second ago → `isValid` is false; a token issued 20 minutes ago → true | `now - issued < TTL_MS` |
| 2 | Unknown or revoked token | `isValid("abc")` → `NullPointerException` (unboxing `null`) | `Long issued = issuedAt.get(token); if (issued == null) return false;` |
| 3 | **Security:** the token can be guessed | it is the user id plus the time. An attacker who knows a user id tries the milliseconds around a login | a random token: `UUID.randomUUID()` or bytes from `SecureRandom` |
| 4 | Expired tokens are never removed | the map grows with every login until the process runs out of memory | remove on a failed check, plus a periodic clean-up |
| 5 | The clock is hard-wired | expiry can't be tested without waiting 15 minutes | pass a `Clock` (or a `LongSupplier`) in the constructor; tests move it forward |
| 6 | Two tokens for the same user in the same millisecond are equal | the second `issue` overwrites the first | fixed by #3 |
| 7 | Not thread-safe | `HashMap` used from many request threads | `ConcurrentHashMap` |

Good tests (with an injected clock): valid right after issue; still valid at 14 min 59 s; invalid at exactly 15 min (decide and state the boundary); unknown token → false; revoked token → false.

</details>
