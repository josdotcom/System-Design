# Week 8 Job Skills: SQL LAG, LEAD and running totals · Spring Boot testing + interview questions · AI-code drill #5

Friday is a short day this week, so SQL has 2 problems.

| Part | When | Time |
|---|---|---|
| §1 SQL: read the notes once, then 1 problem a day | Mon, Wed | 15 min each |
| §2 Spring Boot: notes + a task on your SecureAuth repo | Sat | 60 min |
| §3 AI-code drill | Sun | 15 min |

---

## 1. SQL: looking at neighbouring rows

Last week's window functions ranked rows. These two read **other rows** in the window.

```sql
readings(id, sensor, day, temp)
1  A  1  30
2  A  2  30
3  A  3  30
4  A  4  35
5  A  5  33
```

### 1.1 LAG and LEAD
`LAG(col)` is the value from the previous row in the window's order. `LEAD(col)` is the value from the next row. With no such row the result is `NULL`.

```sql
SELECT day, temp,
       LAG(temp)  OVER (PARTITION BY sensor ORDER BY day) AS prev_temp,
       LEAD(temp) OVER (PARTITION BY sensor ORDER BY day) AS next_temp
FROM readings;
-- 1  30  NULL  30
-- 2  30  30    30
-- 3  30  30    35
-- 4  35  30    33
-- 5  33  35    NULL
```
`LAG(temp, 2)` goes two rows back.

**Use:** "days hotter than the day before".
```sql
WITH with_prev AS (
    SELECT day, temp, LAG(temp) OVER (PARTITION BY sensor ORDER BY day) AS prev_temp
    FROM readings
)
SELECT day FROM with_prev WHERE temp > prev_temp;     -- day 4
```
Day 1 has `prev_temp = NULL`, the comparison is unknown, and the row is dropped. That is what we want here. As in Week 7, the window value is computed in an inner query (a CTE) and filtered outside.

### 1.2 Running total
Add `ORDER BY` inside `OVER` to an aggregate and it becomes "everything up to and including this row".
```sql
SELECT day, temp,
       SUM(temp) OVER (PARTITION BY sensor ORDER BY day) AS running_total
FROM readings;
-- 1  30   30
-- 2  30   60
-- 3  30   90
-- 4  35  125
-- 5  33  158
```
**Use:** "the last day on which the running total is still at most 100" → filter `running_total <= 100`, then take the row with the largest `day` (`ORDER BY day DESC LIMIT 1`) → day 3.

If two rows have the same `ORDER BY` value they get the same running total, so order by a column that is unique.

### 1.3 Which tool, for the whole SQL block
| The problem says | Tool | Week |
|---|---|---|
| "with X if it exists" | `LEFT JOIN` | 4 |
| a row compared with another row of the same table | self join | 4 |
| "per customer", "for each department" → one row each | `GROUP BY` + aggregate | 5 |
| a condition on a count or a sum | `HAVING` | 5 |
| "who never…", "with no…" | `NOT EXISTS` / `LEFT JOIN … IS NULL` | 6 |
| "the highest in each group, with its details" | subquery with `MAX`, or a rank | 6, 7 |
| "top N per group", "Nth highest" | `DENSE_RANK()` + outer filter | 7 |
| "compared with the previous row", "in a row" | `LAG` / `LEAD` | 8 |
| "running total", "cumulative" | `SUM() OVER (ORDER BY …)` | 8 |

### 1.4 Problems
| Day | Problem | Uses |
|---|---|---|
| Mon | #180 Consecutive Numbers (M) | §1.1 (you need the previous row **and** the one before it) |
| Wed | #1204 Last Person to Fit in the Bus (M) | §1.2 |

---

## 2. Spring Boot: tests, running it, and the question bank (Sat, 60 min)

### 2.1 Unit test: a service with its dependencies faked
JUnit 5 runs tests. Mockito makes fake objects. In .NET terms: xUnit + Moq.
```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository userRepository;        // a fake
    @InjectMocks UserService userService;       // the real class, built with the fake

    @Test
    void getUser_throws_whenIdIsUnknown() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUser(99L));

        verify(userRepository).findById(99L);
    }
}
```
| Piece | Does |
|---|---|
| `when(…).thenReturn(…)` | tells the fake what to answer |
| `assertEquals`, `assertThrows` | checks the result |
| `verify(…)` | checks the fake was called |

No Spring starts here, so the test takes milliseconds. This works only because the service takes its dependencies through the constructor (Week 4, §2.2).

### 2.2 The Spring test annotations
| Annotation | Starts | Use for | Speed |
|---|---|---|---|
| none (plain JUnit + Mockito) | nothing | business rules in services | fastest |
| `@WebMvcTest(UserController.class)` | the web layer only; you call it with `MockMvc` | status codes, JSON shape, validation | fast |
| `@DataJpaTest` | JPA + a test database | repository queries | medium |
| `@SpringBootTest` | the whole application | a few end-to-end flows | slow |

Have many unit tests, some slice tests, and few full tests. Inside a Spring test, a bean is replaced by a fake with `@MockitoBean` (called `@MockBean` before Spring Boot 3.4).

A test is only worth having if it can fail. Check the edges (empty, not found, duplicate, the boundary value), not only the happy path.

### 2.3 Running it for real
| Thing | What to know |
|---|---|
| Packaging | `mvn package` builds one runnable jar with Tomcat inside; `java -jar app.jar` starts it |
| Docker | the image is a JRE + that jar. Config comes from environment variables, so the same image runs in every environment |
| Actuator | `spring-boot-starter-actuator` adds `/actuator/health`, which the load balancer calls to decide if this instance gets traffic (Week 2 HLD), plus metrics |
| Config and secrets | `application.yml` for defaults, environment variables for anything secret. Secrets never go into git |
| Kafka (Week 6 HLD) | send with `KafkaTemplate.send(topic, key, value)`; consume with a method marked `@KafkaListener(topics = "…", groupId = "…")`. The listener must be idempotent, because a message can arrive twice |
| Calling another service | `RestClient` or `WebClient`. Always set a timeout; retry only what is safe to retry |

### 2.4 The question bank
These are the Spring Boot questions asked most at 1–3 years of experience. Every one was covered in Weeks 4–8. Say each answer out loud in 30–45 seconds, then say **"quiz me on Spring Boot"** and I'll pick five.

| # | Question | Where |
|---|---|---|
| 1 | What is Spring Boot, and how is it different from Spring? | Wk 4 §2.4 |
| 2 | What does `@SpringBootApplication` do? | Wk 4 §2.2 |
| 3 | What is a bean? What is the IoC container? | Wk 4 §2.2 |
| 4 | Constructor vs field injection: which and why? | Wk 4 §2.2 |
| 5 | What is the default bean scope, and what does it mean for thread safety? | Wk 4 §2.2, Wk 6 §2.5 |
| 6 | `@Component` vs `@Service` vs `@Repository` vs `@RestController`? | Wk 4 §2.2 |
| 7 | How does a request get from the network to your controller method? | Wk 4 §2.4 |
| 8 | JPA vs Hibernate vs Spring Data JPA? | Wk 5 §2.1 |
| 9 | What does `@Transactional` do? When does it not roll back? When is it ignored? | Wk 5 §2.4 |
| 10 | What is the N+1 problem and how do you fix it? | Wk 5 §2.5 |
| 11 | Lazy vs eager loading: defaults and trade-off? | Wk 5 §2.5 |
| 12 | Why use DTOs? How do you validate a request? | Wk 6 §2.1–§2.2 |
| 13 | How do you handle exceptions across the whole API? | Wk 6 §2.3 |
| 14 | 401 vs 403? | Wk 6 §2.4, Wk 7 §2.1 |
| 15 | How does JWT authentication work? How do you revoke a token? | Wk 7 §2.5–§2.6 |
| 16 | How are passwords stored, and why not SHA-256? | Wk 7 §2.4 |
| 17 | `@WebMvcTest` vs `@SpringBootTest`? | Wk 8 §2.2 |
| 18 | How do you keep different settings for dev and production? | Wk 4 §2.1, Wk 8 §2.3 |

### 2.5 Task: one real test in SecureAuth (30 min)
1. What does your CI run today? How many tests are there, and which of the four kinds in §2.2 are they?
2. Write **one unit test** in the style of §2.1 for the login service: a wrong password must fail and must not produce a token. Mock the repository and the password encoder.
3. Add a second test for the edge you care about most (unknown email, locked user, expired token: your choice). Push both, and check the CI run is green.
4. Out loud: questions 1, 5, 9, 10 and 15 from the bank.

---

## 3. AI-code drill #5 (Sun, 15 min)

**Context you need.** JDBC is Java's low-level database API (what JPA uses underneath). A `Connection` is one open link to the database and comes from a **pool** of limited size, for example 10. Code that takes a connection must give it back by closing it. A `Statement` runs SQL text, and a `ResultSet` is the rows that come back: `next()` moves to the next row, `getInt` and `getString` read a column.

**The prompt given to the AI:** "Write a Java method that returns the total order amount for each customer in a given city."

```java
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;

public class OrderReportDao {
    private final DataSource dataSource;

    public OrderReportDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Total order amount per customer for one city. */
    public Map<String, Integer> totalsByCity(String city) throws SQLException {
        Connection con = dataSource.getConnection();
        Statement st = con.createStatement();
        ResultSet customers = st.executeQuery(
            "SELECT id, name FROM customers WHERE city = '" + city + "'");

        Map<String, Integer> totals = new HashMap<>();
        while (customers.next()) {
            Statement st2 = con.createStatement();
            ResultSet rs = st2.executeQuery(
                "SELECT SUM(amount) FROM orders WHERE customer_id = " + customers.getInt("id"));
            rs.next();
            totals.put(customers.getString("name"), rs.getInt(1));
        }
        return totals;
    }
}
```

**Your job (15 min):**
1. Find **at least 4 problems**: one security, one that takes the service down after some calls, one performance, one wrong result.
2. For the security problem, write the exact value of `city` an attacker would send.
3. For the performance problem: how many queries run for a city with 500 customers? Write the **single SQL query** that returns the same data (Weeks 4 and 5 SQL).
4. Rewrite the method. You don't need a database to check it compiles.

<details><summary>🔑 Answer key (open only after you send your list)</summary>

| # | Problem | How it shows | Fix |
|---|---|---|---|
| 1 | **SQL injection:** the city is glued into the SQL text | `city = "x' OR '1'='1"` returns every customer; worse inputs can read other tables | `PreparedStatement` with `WHERE c.city = ?` and `ps.setString(1, city)` |
| 2 | **Connection leak:** nothing is closed | each call keeps one connection; after 10 calls the pool is empty and every request in the service hangs | try-with-resources: `try (Connection con = …; PreparedStatement ps = …; ResultSet rs = …) { … }` |
| 3 | **N+1 queries** | 500 customers → 501 queries | one query with a join and `GROUP BY` |
| 4 | **Wrong result:** the map key is the name | two customers called "Rahul" in one city → one overwrites the other | key by customer id (return id, name, total) |
| 5 | Money in `int` | totals above about 2.1 billion overflow | `long` paise / `getLong` |

The single query:
```sql
SELECT c.id, c.name, IFNULL(SUM(o.amount), 0) AS total
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.id
WHERE c.city = ?
GROUP BY c.id, c.name;
```
`LEFT JOIN` keeps customers with no orders (total 0), which the original code also returned. An `INNER JOIN` would silently drop them.

</details>
