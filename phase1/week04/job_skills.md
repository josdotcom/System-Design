# Week 4 Job Skills: SQL joins · Spring Boot core · AI-code drill #1

**Why this file exists.** On Dec 31 we checked the course against the job market. Three things were missing for someone applying to Java backend roles right now: SQL queries, Spring Boot, and checking AI-written code. From this week each week has one `job_skills.md` with all three. It adds about 2 hours to the week.

| Part | When | Time |
|---|---|---|
| §1 SQL: read the notes once, then 1 problem a day | Mon, Wed, Fri | 15 min each |
| §2 Spring Boot: notes + a task on your own SecureAuth repo | Sat | 60 min |
| §3 AI-code drill | Sun | 15 min |

---

## 1. SQL: SELECT, NULL and JOINs

You write SQL at work, so this is a refresher with the interview traps added. Practise on LeetCode: **Problems → Database**, language **MySQL**.

### 1.1 The order SQL runs in
You write `SELECT` first, but the database runs it late.

| Run order | Clause | What it does |
|---|---|---|
| 1 | `FROM` + `JOIN` | builds the rows to work with |
| 2 | `WHERE` | drops rows |
| 3 | `GROUP BY` | makes groups (Week 5) |
| 4 | `HAVING` | drops groups (Week 5) |
| 5 | `SELECT` | picks the columns |
| 6 | `ORDER BY` | sorts |
| 7 | `LIMIT` | cuts |

This is why a name you create in `SELECT` (`price * qty AS total`) can't be used in `WHERE`: `WHERE` already ran.

### 1.2 NULL means "unknown", and it breaks comparisons
```sql
authors(id, name, city)
1  Asha   Pune
2  Bilal  NULL
3  Chen   Delhi
```

| Query | Rows returned | Why |
|---|---|---|
| `WHERE city = 'Pune'` | Asha | |
| `WHERE city <> 'Pune'` | Chen **only** | for Bilal, `NULL <> 'Pune'` is unknown, and unknown rows are dropped |
| `WHERE city = NULL` | nothing, ever | comparing with NULL is always unknown |
| `WHERE city IS NULL` | Bilal | the only correct NULL test |
| `WHERE city <> 'Pune' OR city IS NULL` | Bilal, Chen | "everyone not in Pune" needs both parts |

### 1.3 INNER JOIN vs LEFT JOIN
```sql
authors(id, name)        books(id, title, author_id)
1  Asha                  10  Rivers   1
2  Bilal                 11  Stones   1
3  Chen                  12  Clouds   3
```

```sql
SELECT a.name, b.title
FROM authors a
JOIN books b ON b.author_id = a.id;          -- INNER JOIN
```
Result: Asha–Rivers, Asha–Stones, Chen–Clouds. **Bilal is gone**, because he has no matching book.

```sql
SELECT a.name, b.title
FROM authors a
LEFT JOIN books b ON b.author_id = a.id;
```
Result: the same 3 rows **plus** Bilal–NULL. A LEFT JOIN keeps every row of the left table and fills the right side with NULL when nothing matches.

| Question in the problem | Join |
|---|---|
| "only the ones that have a match" | `INNER JOIN` |
| "all of X, with Y if it exists" / "report NULL if missing" | `LEFT JOIN` from X |

**Trap: `ON` vs `WHERE` with a LEFT JOIN.** A condition on the right table inside `WHERE` throws away the NULL rows and turns your LEFT JOIN back into an INNER JOIN.
```sql
LEFT JOIN books b ON b.author_id = a.id WHERE b.title LIKE 'R%'     -- Bilal and Chen disappear
LEFT JOIN books b ON b.author_id = a.id AND b.title LIKE 'R%'       -- all 3 authors stay
```

### 1.4 Self join: a table joined to itself
Use it when a row points to another row of the same table. Give the table two names.
```sql
staff(id, name, age, mentor_id)

SELECT s.name
FROM staff s
JOIN staff m ON m.id = s.mentor_id       -- s = the person, m = their mentor
WHERE s.age > m.age;                     -- people older than their mentor
```

### 1.5 Problems
Before you write a query, say two things (this is the SQL version of the checklist): **which tables and which join, and why**, and **what happens to rows with no match or a NULL**.

| Day | Problem | Uses |
|---|---|---|
| Mon | #584 Find Customer Referee | §1.2 |
| Wed | #175 Combine Two Tables | §1.3 |
| Fri | #181 Employees Earning More Than Their Managers | §1.4 |

Send me the query and one line on why you chose that join.

---

## 2. Spring Boot core (Sat, 60 min)

Almost every Java backend posting for 2 years of experience asks for Spring Boot. You already know the same ideas from ASP.NET Core, and you have a real Spring Boot project (SecureAuth). The goal of these 5 weeks: you can explain your own project in Spring words, and answer the standard Spring Boot interview questions.

### 2.1 The same ideas, new names
| ASP.NET Core | Spring Boot |
|---|---|
| `Program.cs`, `builder.Services.Add…` | `@SpringBootApplication` class + component scanning |
| `.csproj` + NuGet | `pom.xml` (Maven) or `build.gradle` |
| Kestrel | embedded Tomcat, port 8080 (`server.port` changes it) |
| `[ApiController]` + `[Route("api/users")]` | `@RestController` + `@RequestMapping("/api/users")` |
| `[HttpGet("{id}")]`, `[HttpPost]` | `@GetMapping("/{id}")`, `@PostMapping` |
| `[FromRoute]`, `[FromQuery]`, `[FromBody]` | `@PathVariable`, `@RequestParam`, `@RequestBody` |
| `IActionResult`, `Ok(x)`, `NotFound()` | `ResponseEntity.ok(x)`, `ResponseEntity.notFound().build()` |
| `appsettings.json`, `appsettings.Development.json` | `application.properties` / `.yml`, `application-dev.properties` |
| `ASPNETCORE_ENVIRONMENT` | `spring.profiles.active` |
| middleware | filters and interceptors |

### 2.2 The container, beans and dependency injection
- A **bean** is an object that Spring creates and manages for you.
- Spring finds beans by scanning the packages under the main class for these annotations: `@Component` (general), `@Service` (business logic), `@Repository` (data access), `@RestController` (HTTP). They all mean "make a bean of this"; the different names tell the reader the layer.
- The **IoC container** (`ApplicationContext`) holds all the beans and hands each one the beans it needs. That is dependency injection, the D of SOLID from Week 2.
- `@SpringBootApplication` is three annotations in one: `@SpringBootConfiguration` (this class can define beans), `@EnableAutoConfiguration` (set things up from what is on the classpath, for example Tomcat when the web starter is there), `@ComponentScan` (scan this package and below).

```java
@Service
public class UserService {
    private final UserRepository userRepository;       // final: can't be swapped later

    public UserService(UserRepository userRepository) { // constructor injection
        this.userRepository = userRepository;
    }
}
```

| Injection style | Verdict |
|---|---|
| Constructor | **Use this.** Fields can be `final`, the object is never half-built, and a test can call `new UserService(fakeRepo)` without Spring |
| Field (`@Autowired` on a private field) | Works, but hides the dependencies and needs Spring or reflection to test |

**Scope.** A bean is a **singleton** by default: one object for the whole app, shared by every request thread. In ASP.NET Core you usually register services as scoped (one per request). So in Spring, never keep per-request data in a field of a `@Service`.

### 2.3 A REST endpoint
```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request));
    }
}
```

### 2.4 How one request travels
```mermaid
flowchart TD
    A[HTTP request] --> B[Embedded Tomcat]
    B --> C[Filters]
    C --> D[DispatcherServlet<br/>finds the matching method]
    D --> E[Controller<br/>HTTP in, HTTP out]
    E --> F[Service<br/>business rules]
    F --> G[Repository<br/>database access]
    G --> H[(Database)]
```
The controller should hold no business rules and the service should know nothing about HTTP. That is the S of SOLID applied to layers.

> **Interview answer, "What is Spring Boot?":** "Spring is a dependency injection container plus libraries for web, data and security. Spring Boot adds auto-configuration, starter dependencies and an embedded server, so a service runs from one `main` method with almost no setup. It's the Java counterpart of ASP.NET Core."

### 2.5 Task: read your own SecureAuth repo (30 min)
Open the SecureAuth code and send me the answers. Everything asked here is in §2.1–§2.4.

1. Which class has `@SpringBootApplication`? Which package is it in, and why does that package matter for finding beans?
2. Pick the **login** endpoint. Write its chain with the real class and method names: controller method → service method → repository method.
3. Find one constructor injection. What type is injected? How many objects of that type exist while the app runs?
4. Open `application.properties` (or `.yml`). Pick 3 settings and say what each one does.
5. Out loud, in under 60 seconds: "How does a login request reach your code?" Use the §2.4 words.

**Resume:** SecureAuth is your Spring Boot proof. It goes on the resume as a Spring Boot project, and its README (already on your list) should name the stack in the first lines.

---

## 3. AI-code drill #1 (Sun, 15 min)

Some companies now give you AI-written code in the online test or the interview and score how well you **check** it. The drill is the same every week: read the code, find what is wrong, and prove each bug with an input.

**The prompt given to the AI:** "Write a Java helper that returns one page of a list. Pages start at 1."

```java
import java.util.List;

public class Paginator {

    /** Returns page `pageNumber` (starting at 1) with `pageSize` items per page. */
    public static <T> List<T> page(List<T> items, int pageNumber, int pageSize) {
        int start = pageNumber * pageSize;
        int end = start + pageSize;
        return items.subList(start, end);
    }

    /** Returns how many pages are needed for `totalItems`. */
    public static int totalPages(int totalItems, int pageSize) {
        return totalItems / pageSize;
    }
}
```
`items.subList(a, b)` returns the items from index `a` up to, but not including, index `b`. It throws `IndexOutOfBoundsException` if `b` is larger than the list size or `a` is larger than `b`.

**Your job (15 min, no IDE for the first 10):**
1. Find **at least 3 bugs**. For each one write: the input, what the code does, what it should do.
2. Write **4 test cases** as `input → expected output` that you would run before trusting this code. Use a list of 10 items and a page size of 3 for at least two of them.
3. Fix the code. Then compile and run it with your 4 tests.

Send me the bug list first, then the fixed code.

<details><summary>🔑 Answer key (open only after you send your list)</summary>

| # | Bug | Input that shows it | Fix |
|---|---|---|---|
| 1 | Page 1 skips the first page: `start = pageNumber * pageSize` | 10 items, page 1, size 3 → returns items 4–6 | `start = (pageNumber - 1) * pageSize` |
| 2 | The last page is partial, and `end` runs past the list | 10 items, page 4, size 3 → `IndexOutOfBoundsException`, should return item 10 | `end = Math.min(start + pageSize, items.size())` |
| 3 | A page after the last one throws | 10 items, page 9, size 3 → exception, should return an empty list | if `start >= items.size()` return an empty list |
| 4 | `totalPages` rounds down | 10 items, size 3 → 3, should be 4 | `(totalItems + pageSize - 1) / pageSize` |
| 5 | No input checks | `pageSize = 0` → division by zero in `totalPages`; `pageNumber = 0` → negative `start` | throw `IllegalArgumentException` for `pageNumber < 1` or `pageSize < 1` |

Bonus: `subList` returns a view of the original list, so a caller who changes the page changes `items` too. `new ArrayList<>(items.subList(start, end))` returns a copy.

Good tests: page 1 (first item is item 1), the last partial page, one page past the end, an empty list, a list whose size is an exact multiple of the page size (9 items, size 3 → 3 pages, not 4).

</details>
