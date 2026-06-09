# Book Library API

A REST API for managing a book library, built with Spring Boot 4. Designed as a trainee assessment project.

---

## Tech Stack

| Layer     | Technology                          |
|-----------|-------------------------------------|
| Language  | Java 25 (LTS)                       |
| Framework | Spring Boot 4.0.6                   |
| Security  | Spring Security — HTTP Basic Auth   |
| Database  | H2 (in-memory, seeded on startup)   |
| Build     | Maven                               |
| Tests     | JUnit 5 + Mockito                   |

---

## Prerequisites

### 1 — Java 25

**macOS / Linux — recommended via SDKMAN**

[SDKMAN](https://sdkman.io) manages multiple Java versions and works on macOS, Linux, and Windows (via Git Bash or WSL).

```bash
# Install SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# Install Java 25 (OpenJDK build)
sdk install java 25-open

# Verify
java -version
```

**Windows — direct download**

Download and install the Eclipse Temurin JDK 25 (.msi) from:
https://adoptium.net/temurin/releases/?version=25

After installation, verify in a new terminal:
```
java -version
```

### 2 — Maven

**Via SDKMAN (macOS / Linux)**
```bash
sdk install maven
mvn -version
```

**Windows** — download from https://maven.apache.org/download.cgi and follow the installation guide.

### 3 — IDE (recommended)

[IntelliJ IDEA Community Edition](https://www.jetbrains.com/idea/download/) — free, detects the JDK automatically, excellent Spring Boot support.

### 4 — Postman

Download from https://www.postman.com/downloads/ — used to make API calls and explore the endpoints.

---

## Getting Started

### Clone

```bash
git clone https://github.com/<your-username>/book-library.git
cd book-library
```

### Build

```bash
mvn clean install
```

This compiles the code and runs all tests. A `BUILD SUCCESS` message means everything is working.

### Run

```bash
mvn spring-boot:run
```

The application starts on **http://localhost:8080**. The database is seeded with 8 books on every start.

---

## Authentication

All API endpoints require **HTTP Basic Authentication**.

| Field    | Value      |
|----------|------------|
| Username | `admin`    |
| Password | `password` |

---

## API Endpoints

Base URL: `http://localhost:8080/api/books`

| Method   | Path              | Description              | Request Body | Success |
|----------|-------------------|--------------------------|--------------|---------|
| `GET`    | `/api/books`      | List all books           | —            | 200     |
| `GET`    | `/api/books/{id}` | Get a single book        | —            | 200     |
| `POST`   | `/api/books`      | Create a new book        | JSON         | 201     |
| `PUT`    | `/api/books/{id}` | Replace an existing book | JSON         | 200     |
| `DELETE` | `/api/books/{id}` | Delete a book            | —            | 204     |

### Request body (POST / PUT)

```json
{
  "title": "The Pragmatic Programmer",
  "author": "David Thomas",
  "isbn": "978-0-13-595705-9",
  "genre": "Technology",
  "publishedYear": 2019
}
```

### Error responses

| Status | Situation                         |
|--------|-----------------------------------|
| 400    | Validation failed (missing fields)|
| 401    | No credentials provided           |
| 404    | Book not found                    |
| 409    | Duplicate ISBN                    |

---

## Sample curl Commands

List all books:
```bash
curl -u admin:password http://localhost:8080/api/books
```

Get book by ID:
```bash
curl -u admin:password http://localhost:8080/api/books/1
```

Create a new book:
```bash
curl -u admin:password -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Refactoring","author":"Martin Fowler","isbn":"978-0-13-468599-1","genre":"Technology","publishedYear":2018}'
```

Update a book:
```bash
curl -u admin:password -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"The Pragmatic Programmer","author":"David Thomas","isbn":"978-0-13-595705-9","genre":"Technology","publishedYear":2019}'
```

Delete a book:
```bash
curl -u admin:password -X DELETE http://localhost:8080/api/books/1
```

---

## Using Postman

A ready-to-import Postman collection is included in the project root: `book-library.postman_collection.json`

1. Open Postman
2. Click **Import** (top left)
3. Drag and drop `book-library.postman_collection.json`
4. All requests are pre-configured with Basic Auth (`admin` / `password`)
5. Make sure the application is running before sending requests

---

## H2 Database Console

The H2 browser console lets you inspect and query the in-memory database directly.

1. Make sure the app is running
2. Open http://localhost:8080/h2-console in your browser
3. Use these connection settings:

| Field        | Value                   |
|--------------|-------------------------|
| JDBC URL     | `jdbc:h2:mem:bookdb`    |
| User Name    | `sa`                    |
| Password     | *(leave empty)*         |

4. Click **Connect** — you should see the `BOOKS` table in the left panel

---

## Running Tests

```bash
mvn test
```

Test results are printed to the console. You can also find an HTML report at:
`target/surefire-reports/`

---

## Project Structure

```
src/
├── main/
│   ├── java/com/example/booklibrary/
│   │   ├── BookLibraryApplication.java   ← entry point
│   │   ├── config/SecurityConfig.java    ← basic auth setup
│   │   ├── controller/BookController.java
│   │   ├── dto/BookRequest.java          ← input payload
│   │   ├── dto/BookResponse.java         ← output payload
│   │   ├── entity/Book.java              ← database entity
│   │   ├── exception/                    ← error handling
│   │   ├── repository/BookRepository.java
│   │   └── service/BookService.java      ← business logic
│   └── resources/
│       ├── application.properties
│       └── data.sql                      ← seed data
└── test/
    └── java/com/example/booklibrary/
        ├── controller/BookControllerTest.java
        └── service/BookServiceTest.java
```
