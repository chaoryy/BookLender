# Booklender

A small office book lending app: employees borrow and return books, and everyone can see who has what.

## Features

- Registration, login and logout (cookie sessions, 10 minutes)
- Book list with statuses, and a page for each book with its cover and description
- Taking and returning books (no more than 2 at a time)
- Employee list, employee pages, current and previous books
- Loan history with due dates and overdue loans

## Tech stack

Java 23, `com.sun.net.httpserver`, FreeMarker, Gson, Maven, Tailwind CSS (loaded from a CDN).

## How to run

1. Clone the repository: `git clone https://github.com/chaoryy/BookLender.git`
2. Open it in IntelliJ IDEA as a Maven project (JDK 23).
3. Run `Main` with the project root as the working directory.
4. Open http://localhost:9889

## Test account

| Email | Password |
|---|---|
| alex.morgan@example.com | password123 |

## Project structure

```
src/main/java
  models/       entities and view models
  repository/   data access
  service/      business logic and sessions
  server/       HTTP server and handlers
  utils/        JSON, cookies, form parsing
templates/      FreeMarker templates
data/           JSON storage
```
