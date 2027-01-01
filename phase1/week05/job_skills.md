# Week 5 Job Skills: SQL grouping · Spring Data JPA · AI-code drill #2

| Part | When | Time |
|---|---|---|
| §1 SQL: read the notes once, then 1 problem a day | Mon, Wed, Fri | 15 min each |
| §2 Spring Boot: notes + a task on your SecureAuth repo | Sat | 60 min |
| §3 AI-code drill | Sun | 15 min |

---

## 1. SQL: GROUP BY, aggregates and HAVING

### 1.1 Aggregates
An aggregate turns many rows into one value.

```sql
payments(id, user_id, amount, status, paid_on)
1  7  500   OK      2026-11-03
2  7  NULL  FAILED  2026-11-09
3  8  200   OK      2026-11-20
4  7  300   OK      2026-12-01
```

| Expression | Result on these 4 rows | Note |
|---|---|---|
| `COUNT(*)` | 4 | counts rows |
| `COUNT(amount)` | 3 | **skips NULL** |
| `COUNT(DISTINCT user_id)` | 2 | counts different values |
| `SUM(amount)` | 1000 | skips NULL |
| `AVG(amount)` | 333.33 | 1000 / 3, not / 4: NULL rows are left out |
| `MAX(amount)`, `MIN(amount)` | 500, 200 | |

### 1.2 GROUP BY
`GROUP BY` puts rows with the same value into one group, and the aggregate runs once per group.
```sql
SELECT user_id, COUNT(*) AS payments, SUM(amount) AS total
FROM payments
GROUP BY user_id;
-- 7 | 3 | 800
-- 8 | 1 | 200
```
**Rule:** every column in `SELECT` is either in `GROUP BY` or inside an aggregate. `SELECT user_id, status, COUNT(*) … GROUP BY user_id` is wrong: user 7 has two statuses, so which one should be printed?

### 1.3 WHERE vs HAVING
| | Filters | Runs | Can use aggregates? |
|---|---|---|---|
| `WHERE` | rows | before grouping | no |
| `HAVING` | groups | after grouping | yes |

```sql
SELECT user_id, COUNT(*) AS ok_payments
FROM payments
WHERE status = 'OK'            -- drop failed rows first
GROUP BY user_id
HAVING COUNT(*) >= 2;          -- keep users with 2 or more OK payments
-- 7 | 2
```

### 1.4 Counting only some rows inside a group
Sometimes one query needs two counts with different conditions, for example "all payments, and the OK ones, per user". A `WHERE` would remove rows from both counts. Put the condition inside the aggregate.
```sql
SELECT user_id,
       COUNT(*)                                           AS all_payments,
       SUM(CASE WHEN status = 'OK' THEN 1 ELSE 0 END)     AS ok_payments,
       SUM(CASE WHEN status = 'OK' THEN amount ELSE 0 END) AS ok_amount
FROM payments
GROUP BY user_id;
-- 7 | 3 | 2 | 800
-- 8 | 1 | 1 | 200
```
`CASE WHEN condition THEN a ELSE b END` is SQL's if/else.

### 1.5 Grouping by month
`DATE_FORMAT(paid_on, '%Y-%m')` turns `2026-11-03` into the text `2026-11`. You can group by it.
```sql
SELECT DATE_FORMAT(paid_on, '%Y-%m') AS month, COUNT(*) AS payments
FROM payments
GROUP BY DATE_FORMAT(paid_on, '%Y-%m');
-- 2026-11 | 3
-- 2026-12 | 1
```

### 1.6 Problems
Say before you write: **what is one group, and is each filter on rows (`WHERE`) or on groups (`HAVING`)?**

| Day | Problem | Uses |
|---|---|---|
| Mon | #182 Duplicate Emails | §1.2, §1.3 |
| Wed | #570 Managers with at Least 5 Direct Reports (M) | Week 4 self join + §1.3 |
| Fri | #1193 Monthly Transactions I (M) | §1.4, §1.5 |

---

## 2. Spring Data JPA (Sat, 60 min)

Last week: controller → service → repository. This week is the repository and what sits under it. It's the Spring counterpart of EF Core.

### 2.1 The names
| EF Core | Spring |
|---|---|
| entity class | `@Entity` class |
| `DbContext` | `EntityManager` (you rarely touch it directly) |
| `DbSet<User>` + LINQ | `interface UserRepository extends JpaRepository<User, Long>` |
| `.Include(x => x.Orders)` | `JOIN FETCH` or `@EntityGraph` |
| `SaveChanges()` | the transaction commits and Hibernate writes the changes |
| Migrations | Flyway or Liquibase |

**JPA** is the standard (the annotations and interfaces). **Hibernate** is the library that implements it. **Spring Data JPA** sits on top and writes the repository code for you.

### 2.2 An entity
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // the database generates the id
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @OneToMany(mappedBy = "user")                         // one user, many orders
    private List<Order> orders = new ArrayList<>();
}

@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")                         // the foreign key column lives here
    private User user;
}
```
The side with `@JoinColumn` owns the foreign key. `mappedBy = "user"` on the other side says "I'm only the mirror of the `user` field in `Order`". From Spring Boot 3 these annotations come from `jakarta.persistence` (older code uses `javax.persistence`).

### 2.3 A repository with no implementation
```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);                 // query built from the method name
    List<User> findByCityAndActiveTrue(String city);

    @Query("SELECT u FROM User u WHERE u.createdAt >= :since") // JPQL: class and field names, not table names
    List<User> findRecent(@Param("since") LocalDate since);
}
```
You get `save`, `findById` (returns `Optional`), `findAll`, `deleteById` and `count` for free. `findByEmail` becomes `SELECT … FROM users WHERE email = ?`.

### 2.4 @Transactional
```java
@Transactional
public void placeOrder(Long userId, OrderRequest request) {
    Order order = orderRepository.save(new Order(...));
    inventoryService.reserve(request.items());      // throws → the order insert is rolled back too
}
```
Three facts interviewers ask for:
1. All database work inside the method is one transaction: all of it commits or none (the A of ACID, Week 4 HLD).
2. By default it rolls back on a `RuntimeException`, **not** on a checked exception. Use `@Transactional(rollbackFor = Exception.class)` if you need both.
3. Spring adds the transaction through a wrapper object (a proxy) around your bean. A method calling another `@Transactional` method **of the same class** skips the wrapper, so the annotation on the second method does nothing.

### 2.5 Lazy loading and the N+1 problem
| Relationship | Default fetch |
|---|---|
| `@ManyToOne`, `@OneToOne` | EAGER (loaded with the row) |
| `@OneToMany`, `@ManyToMany` | LAZY (loaded when first touched) |

```java
List<User> users = userRepository.findAll();          // 1 query
for (User u : users) {
    System.out.println(u.getOrders().size());         // 1 more query per user
}
```
100 users → 1 + 100 = **101 queries**. That is the N+1 problem, and it is the most asked JPA question.

| Fix | How |
|---|---|
| Fetch in one query | `@Query("SELECT u FROM User u LEFT JOIN FETCH u.orders")` |
| Same, without writing JPQL | `@EntityGraph(attributePaths = "orders")` on the repository method |
| You only need a count | write a `GROUP BY` query that returns the numbers (this week's SQL) |

To see the SQL Hibernate runs, set `spring.jpa.show-sql=true`. `spring.jpa.hibernate.ddl-auto` controls what Hibernate does to the schema at start-up: `validate` (check only, right for production), `update`, `create-drop` (tests).

> **Interview answer, "What is the N+1 problem?":** "Loading a list with one query and then touching a lazy relationship on each item runs one more query per item, so N items cost N+1 queries. I find it by turning on SQL logging, and fix it with a JOIN FETCH or an entity graph so the data comes in one query."

### 2.6 Task: SecureAuth's data layer (30 min)
1. List the `@Entity` classes and the relationships between them (one-to-many, many-to-one), with the column that holds each foreign key.
2. Pick one repository method that is built from its name. Write the SQL you expect it to run.
3. Find one service method that writes to more than one table (or would, if you added an audit row). Is it `@Transactional`? What breaks if it isn't and the second write fails?
4. Is there any place that loads a list and then reads a lazy relationship in a loop? If yes, how many queries does it run for 50 rows?
5. Out loud, under 60 seconds: the interview answer for N+1, using an example from your own project or the one above.

---

## 3. AI-code drill #2 (Sun, 15 min)

**The prompt given to the AI:** "Write a thread-safe Java class that counts page visits."

```java
import java.util.HashMap;
import java.util.Map;

/** Thread-safe counter of page visits. */
public class VisitCounter {
    private final Map<String, Integer> visits = new HashMap<>();
    private int total = 0;

    public void record(String page) {
        if (!visits.containsKey(page)) {
            visits.put(page, 0);
        }
        visits.put(page, visits.get(page) + 1);
        total++;
    }

    public int count(String page) {
        return visits.get(page);
    }

    public int total() {
        return total;
    }

    public Map<String, Integer> snapshot() {
        return visits;
    }
}
```

**Your job (15 min):**
1. The comment says "thread-safe". Is it? Name every line that is unsafe when 100 threads call `record` at once, and what goes wrong.
2. Find **2 more bugs** that show up even with a single thread. Give the input for each.
3. Write the test you would run to prove the thread-safety bug: how many threads, how many calls each, and the number you expect at the end.
4. Fix the class using this week's `lld_notes.md` §5 tools. Compile and run your test.

<details><summary>🔑 Answer key (open only after you send your list)</summary>

| # | Bug | How it shows | Fix |
|---|---|---|---|
| 1 | `HashMap` is not safe for use by many threads, and `containsKey` → `put` → `get` → `put` is check-then-act: two threads read the same count and both write count + 1 | 100 threads × 1,000 `record("home")` → `count("home")` is below 100,000 | `ConcurrentHashMap<String, Integer>` with `visits.merge(page, 1, Integer::sum)`, or `ConcurrentHashMap<String, AtomicInteger>` |
| 2 | `total++` is read, add, write: three steps, so updates are lost | same test → `total()` is below 100,000 | `AtomicInteger total` + `incrementAndGet()` (or `LongAdder`) |
| 3 | `count` of a page never seen | `count("about")` → `NullPointerException` (unboxing `null` into `int`) | `visits.getOrDefault(page, 0)` |
| 4 | `snapshot` hands out the real map | `counter.snapshot().clear()` wipes the counter | `return Map.copyOf(visits)` or `new HashMap<>(visits)` |

Also acceptable: `synchronized` on every method fixes 1 and 2 in a simpler way (slower under load; say that trade-off). Making only `record` synchronized is not enough, because `count` and `snapshot` still read the map without the lock.

The test: 100 threads, each calls `record("home")` 1,000 times, wait for all of them (`join` or an executor), then expect exactly 100,000 for both `count("home")` and `total()`. Run it several times: a race may pass by luck once.

</details>
