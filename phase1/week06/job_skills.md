# Week 6 Job Skills: SQL subqueries · Spring validation and errors · AI-code drill #3

| Part | When | Time |
|---|---|---|
| §1 SQL: read the notes once, then 1 problem a day | Mon, Wed, Fri | 15 min each |
| §2 Spring Boot: notes + a task on your SecureAuth repo | Sat | 60 min |
| §3 AI-code drill | Sun | 15 min |

---

## 1. SQL: subqueries

A subquery is a query inside another query. There are three shapes.

```sql
riders(id, name, city_id)        trips(id, rider_id, fare)
1  Asha   1                      10  1  250
2  Bilal  1                      11  1  400
3  Chen   2                      12  3  400
4  Divya  2
```

### 1.1 A subquery that returns one value
```sql
SELECT * FROM trips
WHERE fare > (SELECT AVG(fare) FROM trips);      -- average = 350 → trips 11 and 12
```
If the inner query finds no rows, its value is `NULL`.

### 1.2 A subquery that returns a list: IN and NOT IN
```sql
SELECT name FROM riders
WHERE id IN (SELECT rider_id FROM trips);         -- Asha, Chen: riders with a trip
```

**The NOT IN trap.** If the list contains even one `NULL`, `NOT IN` returns **no rows at all**, because "is 2 different from NULL?" is unknown (Week 4, §1.2).
```sql
WHERE id NOT IN (SELECT rider_id FROM trips)                              -- breaks if any rider_id is NULL
WHERE id NOT IN (SELECT rider_id FROM trips WHERE rider_id IS NOT NULL)   -- safe
```

### 1.3 Three ways to say "rows with no match"
All three return Bilal and Divya (riders with no trip).

```sql
-- 1. NOT IN (mind the NULL trap)
SELECT name FROM riders WHERE id NOT IN (SELECT rider_id FROM trips WHERE rider_id IS NOT NULL);

-- 2. NOT EXISTS: for each rider, does at least one trip row exist?
SELECT r.name FROM riders r
WHERE NOT EXISTS (SELECT 1 FROM trips t WHERE t.rider_id = r.id);

-- 3. LEFT JOIN and keep the rows where nothing matched
SELECT r.name FROM riders r
LEFT JOIN trips t ON t.rider_id = r.id
WHERE t.id IS NULL;
```
In version 2 the inner query uses `r.id` from the outer query. That is a **correlated subquery**: think of it as running once per outer row.

### 1.4 "The biggest in each group"
A common question: the highest fare **in each city**, with the rider's name. `GROUP BY city_id` gives you the highest fare, but not which rider had it. Find the maximum per group in a subquery, then keep the rows that equal it.
```sql
SELECT r.city_id, r.name, t.fare
FROM trips t
JOIN riders r ON r.id = t.rider_id
WHERE (r.city_id, t.fare) IN (
    SELECT r2.city_id, MAX(t2.fare)
    FROM trips t2 JOIN riders r2 ON r2.id = t2.rider_id
    GROUP BY r2.city_id
);
-- 1 | Asha | 400
-- 2 | Chen | 400
```
`(a, b) IN (SELECT x, y …)` compares two columns at once. If two riders tie for the top fare, both come back, which is usually what the problem wants.

### 1.5 Small tools you'll need
| Tool | What it does |
|---|---|
| `SELECT DISTINCT fare` | removes duplicate values |
| `ORDER BY fare DESC LIMIT 1 OFFSET 2` | skip 2 rows, take 1 → the 3rd row |
| `IFNULL(x, 0)` | `x`, or 0 when `x` is NULL |
| `SELECT (subquery) AS name` | a subquery used as a column; gives NULL when it finds nothing |

### 1.6 Problems
| Day | Problem | Uses |
|---|---|---|
| Mon | #183 Customers Who Never Order | §1.3 (try two of the three ways) |
| Wed | #176 Second Highest Salary (M) | §1.1, §1.5. Check: what is returned when there is only one salary? |
| Fri | #184 Department Highest Salary (M) | §1.4 |

---

## 2. Spring Boot: requests in, errors out (Sat, 60 min)

This week's HLD covers API design. This is the same topic at code level: what your service accepts, what it returns, and what it does when the input is wrong.

### 2.1 DTOs: don't send your entities over HTTP
A DTO (data transfer object) is a small class that describes one request or one response. A Java `record` is ideal for it.
```java
public record RegisterRequest(String email, String password) {}
public record UserResponse(Long id, String email) {}
```
| Why not return the `@Entity` itself? |
|---|
| It leaks fields: a `User` entity has `passwordHash` |
| Your API changes every time a table changes |
| Lazy relationships get loaded while writing JSON, which is an accidental N+1 (Week 5) |

### 2.2 Validation
Add `spring-boot-starter-validation`, put rules on the DTO, and `@Valid` on the parameter.
```java
public record RegisterRequest(
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8, max = 72) String password
) {}

@PostMapping("/register")
public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) { ... }
```
If a rule fails, Spring throws `MethodArgumentNotValidException` before your method runs, and the client gets a 400. Common rules: `@NotNull`, `@NotBlank`, `@Size`, `@Min`, `@Max`, `@Email`, `@Pattern`. In .NET these are the DataAnnotations (`[Required]`, `[StringLength]`) and `ModelState`.

Validation on the DTO checks the **shape** of the input. Rules that need the database ("this email is already taken") belong in the service.

### 2.3 One place for errors
Without this, every controller has try/catch blocks and each one returns a different error shape.
```java
public record ApiError(String code, String message) {}

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiError> notFound(UserNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError("USER_NOT_FOUND", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest().body(new ApiError("INVALID_INPUT", "check the request fields"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e) {
        return ResponseEntity.internalServerError().body(new ApiError("INTERNAL", "something went wrong"));
    }
}
```
The service throws a plain exception and knows nothing about HTTP. The advice class turns it into a status code. In ASP.NET Core this is exception-handling middleware with `ProblemDetails`.

Never send a stack trace or a raw SQL error to the client: it tells an attacker how your system is built.

### 2.4 Status codes you must be able to pick
| Code | Meaning | Example |
|---|---|---|
| 200 | OK | a successful GET |
| 201 | Created | POST made a new user |
| 204 | No Content | DELETE worked, nothing to return |
| 400 | Bad Request | blank email, malformed JSON |
| 401 | Unauthorized | no token, or a bad token: "who are you?" |
| 403 | Forbidden | valid token, not allowed: "I know you, and no" |
| 404 | Not Found | no user with that id |
| 409 | Conflict | email already registered |
| 429 | Too Many Requests | rate limit hit |
| 500 | Internal Server Error | a bug or an unhandled exception on our side |

4xx means the client must change the request. 5xx means the client may retry later. That difference decides what gets retried, which connects to this week's idempotency keys.

### 2.5 Singleton beans and threads
A `@Service` is one object shared by all request threads (Week 4). So this is a bug:
```java
@Service
public class ReportService {
    private String currentUser;                 // shared by every request!
    public Report build(String user) { this.currentUser = user; ... }
}
```
Two requests at once overwrite each other's `currentUser`. Keep request data in parameters and local variables. Fields of a bean should be `final` dependencies or thread-safe objects.

> **Interview answer, "How do you handle errors in a Spring Boot API?":** "Input is validated on the request DTO with `@Valid`. Services throw domain exceptions. One `@RestControllerAdvice` maps each exception to a status code and a fixed error body, so every endpoint fails the same way and nothing internal leaks."

### 2.6 Task: SecureAuth's edges (30 min)
1. For the **register** endpoint, write what the API returns today (status code + body) for: a blank email, an email that is already registered, a valid request.
2. For **login** with a wrong password: which status code, and does the message reveal whether the email exists? Should it?
3. Is there a `@RestControllerAdvice`? If not, list where errors are handled now.
4. Does any endpoint return an `@Entity` directly? Which fields would a client see that it shouldn't?
5. Does any `@Service` or `@Component` have a field that is not `final`? Is it safe with two requests at once?

Pick the worst thing you found and fix it in the repo. That fix is a real story for interviews.

---

## 3. AI-code drill #3 (Sun, 15 min)

**The prompt given to the AI:** "Write a wallet service in Java with deposit and transfer. Transfers must be safe to retry."

```java
import java.util.HashMap;
import java.util.Map;

public class WalletService {
    private final Map<String, Double> balances = new HashMap<>();

    public void deposit(String userId, double amount) {
        balances.put(userId, balances.getOrDefault(userId, 0.0) + amount);
    }

    /** Moves `amount` rupees from one wallet to another. Safe to retry. */
    public boolean transfer(String fromId, String toId, double amount) {
        double fromBalance = balances.get(fromId);
        if (fromBalance > amount) {
            balances.put(fromId, fromBalance - amount);
            double toBalance = balances.get(toId);
            balances.put(toId, toBalance + amount);
            return true;
        }
        return false;
    }

    public double balance(String userId) {
        return balances.get(userId);
    }
}
```

**Your job (15 min):**
1. Find **at least 4 bugs**. For each: the call, what happens, what should happen. At least one of them must be a way to **lose or steal money**.
2. The comment says "safe to retry". The client sends a transfer, the network drops the reply, and the client sends it again. What happens? What must the method receive to make a retry safe? (`hld_notes.md` §6.)
3. Write 5 test cases as `calls → expected balances`.
4. Fix the class. Compile and run your tests.

<details><summary>🔑 Answer key (open only after you send your list)</summary>

| # | Bug | Call that shows it | Fix |
|---|---|---|---|
| 1 | Money in `double` | `deposit("a", 0.1)` then `deposit("a", 0.2)` → 0.30000000000000004 | `long` paise (`lld_notes.md` §4) |
| 2 | `>` instead of `>=` | balance 500, `transfer(a, b, 500)` → false; sending the whole balance should work | `fromBalance >= amount` |
| 3 | **Money disappears:** the sender is debited before the receiver is checked | `transfer("a", "nobody", 100)` → `a` loses 100, then `NullPointerException` | check both wallets exist **before** changing anything |
| 4 | **Stealing:** a negative amount passes the check | `transfer("a", "b", -100)` → `a` gains 100 and `b` loses 100 | reject `amount <= 0` (in `deposit` too) |
| 5 | Unknown sender or unknown user in `balance` | `transfer("nobody", "b", 10)` → `NullPointerException` | return false / throw a clear exception; `getOrDefault` in `balance` |
| 6 | Not safe to retry | the same transfer sent twice moves the money twice | take a `requestId`; keep the ids already done; a repeat returns the first result without moving money |
| 7 | Not thread-safe | two transfers from `a` at once can both pass the balance check | lock around check + debit + credit (`lld_notes.md` §6) |

Also worth saying: `transfer(a, a, 100)` should be rejected or be a no-op.

Good tests: full balance, one paisa more than the balance, unknown receiver (sender's balance must not change), negative amount, the same `requestId` twice (balances change once).

</details>
