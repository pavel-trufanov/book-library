# Trainee Task — Book Library API

Welcome! This is your first hands-on task as part of joining the development team. You will run a working Spring Boot application, explore how a REST API works, and then make your first code change.

Don't worry if things are unfamiliar — that's the point. Read carefully, try things out, and ask questions when you get stuck.

---

## What You Will Do

1. Set up your development environment
2. Clone and run the application
3. Explore the API using Postman
4. Browse the database using the H2 console
5. Implement a small but real feature: **a "search books by title" endpoint**
6. Write a test for your change
7. Open a Pull Request with your work

---

## Step 1 — Set Up Your Environment

Follow the **Prerequisites** section in [README.md](./README.md) to install:

- Java 25
- Maven
- IntelliJ IDEA (recommended IDE)
- Postman

When you're done, verify everything works:

```bash
java -version     # should print version 25.x
mvn -version      # should print Apache Maven 3.x
```

---

## Step 2 — Fork and Clone the Repository

> **Important:** You need to *fork* the repository before cloning, because you don't have direct push access to the original.

1. Open the repository page on GitHub
2. Click the **Fork** button (top right) — this creates your own copy under your GitHub account
3. Clone **your fork**:

```bash
git clone https://github.com/<YOUR-USERNAME>/book-library.git
cd book-library
```

4. Build the project to confirm everything compiles:

```bash
mvn clean install
```

You should see `BUILD SUCCESS` at the end.

5. Run the application:

```bash
mvn spring-boot:run
```

You should see a line like:
```
Started BookLibraryApplication in X.XXX seconds
```

The app is now running on http://localhost:8080.

---

## Step 3 — Explore the API with Postman

1. Import the Postman collection: open Postman, click **Import**, and drag in the file `book-library.postman_collection.json` from the project root
2. All requests are pre-configured with Basic Auth (username: `admin`, password: `password`)
3. Try each request in order and observe the responses:

| What to try                       | What to look for                              |
|-----------------------------------|-----------------------------------------------|
| **GET All Books**                 | A JSON array with 8 books                     |
| **GET Book by ID** (e.g. id=1)    | A single book object                          |
| **GET Book by ID** (e.g. id=999)  | A 404 error with a message                    |
| **POST Create Book** (new ISBN)   | A 201 response with the newly created book    |
| **PUT Update Book** (id=1)        | A 200 response with the updated fields        |
| **DELETE Book** (id=1)            | A 204 No Content (empty body — that's normal) |
| **GET All Books** again           | Notice the deleted book is gone               |

Questions to think about as you explore:
- What happens if you send a POST without the `title` field?
- What is the difference between POST and PUT?
- Why does DELETE return no body?

---

## Step 4 — Explore the Database with H2 Console

While the app is running, open http://localhost:8080/h2-console in your browser.

Use these settings to connect:

| Field    | Value                 |
|----------|-----------------------|
| JDBC URL | `jdbc:h2:mem:bookdb`  |
| Username | `sa`                  |
| Password | *(leave empty)*       |

Once connected, try running some SQL in the console:

```sql
-- See all books
SELECT * FROM BOOKS;

-- See only available books
SELECT * FROM BOOKS WHERE AVAILABLE = TRUE;

-- Preview your task: find books whose title contains "the" (case-insensitive).
-- This is the same kind of search you'll expose through the API.
SELECT * FROM BOOKS WHERE LOWER(TITLE) LIKE LOWER('%the%');
```

---

## Step 5 — Your Task: Search Books by Title

### The problem

The API can list *all* books (`GET /api/books`) and fetch *one* book by its id (`GET /api/books/{id}`), but there is no way to **search** for books. As the library grows, a user will want to type part of a title — e.g. "the" or "clean" — and get back just the books that match.

**Your task is to add a new endpoint, `GET /api/books/search?title=...`, that returns every book whose title contains the given text (case-insensitive).**

### How the request flows

A request travels through three layers, and you'll touch each one:

```
HTTP request → BookController → BookService → BookRepository → database
```

The **repository** part is already done for you. Open `BookRepository.java` and read the provided method:

```java
List<Book> findByTitleContainingIgnoreCase(String title);
```

This is a Spring Data JPA *derived query* — Spring writes the SQL from the method name, so there's no body to implement. Your job is to expose it through the service and a new controller endpoint.

### What to implement

You will make changes in **two files**:

**1. `BookService.java`**

Add a method that calls the repository method above and maps the results to `BookResponse` objects:

> Tip: the existing `getAllBooks()` method is almost identical — the only difference is which repository method you call. Use it as a template.

**2. `BookController.java`**

Add the new endpoint. It should read the search text from a **query parameter** called `title` and pass it to your new service method:

You'll need to add the import `org.springframework.web.bind.annotation.RequestParam`.

> Note: `@RequestParam String title` reads the `?title=...` part of the URL — that's different from `@PathVariable`, which reads a value *inside* the path (like the `{id}` in `/api/books/{id}`).

### Expected behaviour after your changes

```bash
# Search for books whose title contains "the" (case-insensitive)
curl -u admin:password "http://localhost:8080/api/books/search?title=the"
# → 200 OK
# [
#   { "title": "The Pragmatic Programmer", ... },
#   { "title": "The Hobbit", ... },
#   { "title": "The Great Gatsby", ... }
# ]

# A search with no matches returns an empty array (still 200 OK)
curl -u admin:password "http://localhost:8080/api/books/search?title=zzz"
# → 200 OK
# []
```

### Tests to write

Write at least **two tests** for your change. There are `TODO` comments showing exactly where they go:

1. In `BookControllerTest.java` — `GET /api/books/search?title=clean` returns **200** with the matching books. The `BookService` is mocked, so you decide what `searchBooksByTitle(...)` returns and then assert on the JSON response. (The existing `getAllBooks_returns200WithList` test is a good template.)

2. In `BookServiceTest.java` — `searchBooksByTitle(...)` asks the repository for matches and maps them to `BookResponse` objects. (Mock `bookRepository.findByTitleContainingIgnoreCase(...)`, as the other service tests mock the repository.)

---

## Step 6 — Open a Pull Request

When your implementation and tests are complete:

1. Create a new branch from `main`:

```bash
git checkout -b feature/search-books-by-title
```

2. Commit your changes with a clear message:

```bash
git add .
git commit -m "Add search-books-by-title endpoint"
```

3. Push to your fork:

```bash
git push origin feature/search-books-by-title
```

4. Go to GitHub, open your fork, and click **Compare & pull request**

5. Set the **base repository** to the original repo and **base branch** to `main`

6. In the PR description, include:
   - What you changed and why
   - Which files you modified
   - A short description of how you tested it (manual Postman test + unit tests)

---

## Helpful Resources

| Resource                                 | What it covers                        |
|------------------------------------------|---------------------------------------|
| https://sdkman.io                        | Installing Java and Maven             |
| https://spring.io/guides                 | Spring Boot getting started guides    |
| https://www.baeldung.com/spring-boot     | Practical Spring Boot tutorials       |
| https://www.baeldung.com/spring-data-jpa | Spring Data JPA and derived queries   |
| https://junit.org/junit5/docs/current/user-guide | JUnit 5 test writing guide |
| https://site.mockito.org                 | Mockito mocking framework             |
| https://www.postman.com/learning-center  | Learning Postman                      |

---

## Questions?

If you get genuinely stuck — not just uncomfortable, but actually blocked — reach out. Part of this task is learning to navigate unfamiliar code independently, but you don't have to do it alone.

Good luck!
