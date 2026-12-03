# Library Management System (Core Java)

A complete library system built with Core Java and only the Java standard library. Version **2.0.0** adds a **web edition**: a REST API and a web page, next to the original console application.

![Web edition screenshot](docs/screenshot.png)

## Features
- Add and view books and members
- Issue a book to a member (maximum 3 books per member)
- Return a book with automatic fine calculation (7 days allowed, Rs 2 per extra day)
- Search books by title or author
- Show all issued books
- Data is saved in text files, so it is not lost when the program closes
- Backup of all data
- Log file for monitoring (`logs` folder)
- Two ways to use it: **console menu** and **web page with REST API**

## Quick start
Requirements: Java JDK 17 or newer (check with `java -version`).

Download `library-management-system.jar` from the **Releases** section of this repository, then run:

Web edition (open http://127.0.0.1:8080 in your browser):
```
java -jar library-management-system.jar web
```
Another port (for example 9000):
```
java -jar library-management-system.jar web 9000
```
Console edition:
```
java -jar library-management-system.jar
```

## Run from the source code
```
javac -d out *.java
java -cp out Main web
```

## REST API
| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/health` | Status, version and counts |
| GET | `/api/books?q=java` | List or search books |
| POST | `/api/books` | Add a book `{"title":"..","author":".."}` |
| GET | `/api/members` | List members |
| POST | `/api/members` | Add a member `{"name":".."}` |
| POST | `/api/issue` | Issue a book `{"bookId":1,"memberId":1}` |
| POST | `/api/return` | Return a book `{"bookId":1}` |
| GET | `/api/issued` | List issued books |
| POST | `/api/backup` | Create a backup |

Example:
```
curl -X POST -H "Content-Type: application/json" -d "{\"title\":\"Clean Code\",\"author\":\"Robert Martin\"}" http://127.0.0.1:8080/api/books
```
Errors are returned as `{"error":"message"}` with a status code such as 400, 404, 405 or 413.

## Project structure
| File | Responsibility |
|------|----------------|
| `Book.java`, `Member.java`, `IssueRecord.java` | Data classes (model) |
| `LibraryService.java` | Business rules (issue, return, fine, search, backup) |
| `DataStore.java` | Saving, loading and backing up data files |
| `Json.java` | Small JSON writer and reader |
| `WebServer.java` | REST API |
| `WebPage.java` | The web page |
| `Main.java` | Console menu, web mode, settings and logging |
| `LibraryException.java` | Custom exception for clear error messages |
| `LibraryTests.java` | 57 automated tests |
| `PROJECT_PLAN.md` | Requirements, architecture, API specification and decisions |
| `TESTING.md` | Test documentation and bug report |
| `DEPLOYMENT.md` | Build, release, monitoring, backup and rollback guide |
| `.github/workflows/ci-cd.yml` | GitHub Actions pipeline: build, test, staging check, release |

## Tests
```
javac -d out *.java
java -cp out LibraryTests
```
57 automated tests cover unit, integration, edge case, backup, JSON, web API and performance scenarios. See [TESTING.md](TESTING.md).

## Settings (environment variables)
| Variable | Meaning | Default |
|----------|---------|---------|
| `LIBRARY_DATA_DIR` | Folder for the data files | `data` |
| `LIBRARY_LOG_DIR` | Folder for the log files | `logs` |
| `LIBRARY_HOST` | Address the web server listens on | `127.0.0.1` (this computer only) |
| `LIBRARY_PORT` | Port of the web server | `8080` |

See [DEPLOYMENT.md](DEPLOYMENT.md) for release, monitoring, backup and rollback, and [PROJECT_PLAN.md](PROJECT_PLAN.md) for the design.

## Concepts used
OOP (encapsulation, abstraction), layered design, collections, custom exceptions, file handling with java.nio, java.time, logging, REST API with the JDK HTTP server, HTML/CSS/JavaScript, automated testing, CI/CD with GitHub Actions.
