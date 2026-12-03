# Project Plan: Library Management System (Capstone)

## 1. Goal
Build a complete library system that a small library can really use: manage books and members, issue and return books with fines, and use it either from a console or from a web browser. The project must be tested, documented, released with a version number and easy to run.

## 2. Requirements
### Functional requirements
| ID | Requirement |
|----|-------------|
| F1 | Add and view books |
| F2 | Add and view members |
| F3 | Issue a book to a member (only if it is available) |
| F4 | A member can hold at most 3 books at a time |
| F5 | Return a book and calculate the fine (7 days allowed, Rs 2 per extra day) |
| F6 | Search books by title or author |
| F7 | Show all issued books |
| F8 | Save data in files so nothing is lost when the program closes |
| F9 | Backup of all data |
| F10 | Web page and REST API for the same features (web edition) |

### Non-functional requirements
| ID | Requirement |
|----|-------------|
| N1 | Wrong input must never crash the program or damage data |
| N2 | Only the Java standard library is used, so there is nothing to install except Java 17 |
| N3 | Every rule is covered by automated tests |
| N4 | Activity and errors are written to a log file |
| N5 | The web edition listens only on the local computer by default |
| N6 | Releases are built and tested automatically |

## 3. Technology choices and reasons
| Choice | Reason |
|--------|--------|
| Java 17, standard library only | No dependency problems; runs anywhere with Java |
| `com.sun.net.httpserver.HttpServer` | A web server built into the JDK, so no framework is needed |
| Plain HTML, CSS and JavaScript page | Works in every browser and needs no build tools |
| Text files for storage | Simple and easy to back up; a database can be added later |
| GitHub Actions | Free automatic build, test and release |

## 4. Architecture
```
Browser (HTML + CSS + JavaScript)
        |  HTTP + JSON
        v
  WebServer (REST API)            Main (console menu)
        \                         /
         v                       v
          LibraryService  (all business rules)
                  |
                  v
          DataStore  (text files + backups)
```
| Part | Responsibility |
|------|----------------|
| `Book`, `Member`, `IssueRecord` | Data classes (model) |
| `LibraryService` | Rules: availability, limit of 3 books, fines, search, backup, logging |
| `DataStore` | Reading, writing, appending and backing up the data files |
| `Json` | Writing and reading small JSON messages without a library |
| `WebServer` | REST API: routes, validation, status codes, error messages |
| `WebPage` | The web page that is sent to the browser |
| `Main` | Console menu, web mode, settings, logging |
| `LibraryException` | Clear error messages for users |

## 5. REST API
| Method | Path | Purpose | Success | Errors |
|--------|------|---------|---------|--------|
| GET | `/` | Web page | 200 | 405 |
| GET | `/api/health` | Status, version and counts | 200 | 405 |
| GET | `/api/books?q=` | List or search books | 200 | 405 |
| POST | `/api/books` | Add a book `{"title","author"}` | 201 | 400, 413 |
| GET | `/api/members` | List members | 200 | 405 |
| POST | `/api/members` | Add a member `{"name"}` | 201 | 400, 413 |
| POST | `/api/issue` | Issue a book `{"bookId","memberId"}` | 200 | 400 |
| POST | `/api/return` | Return a book `{"bookId"}` | 200 (with fine) | 400 |
| GET | `/api/issued` | List issued books | 200 | 405 |
| POST | `/api/backup` | Create a backup | 200 | 500 |

Errors are always sent as `{"error":"message"}`.

## 6. Milestones
| Version / phase | What was done |
|-----------------|---------------|
| Phase 1 | Environment, Git and GitHub setup, Hello World |
| Phase 2 | Core Java concepts and a small console Library Manager |
| Phase 3 | Library Management System v1.0 (layers, files, custom exception, tests) |
| Phase 4 | 31 tests, four bugs found and fixed, faster saving, `TESTING.md` |
| Phase 5 | Logging, backup, settings, GitHub Actions pipeline, release v1.0.0 |
| Phase 6 (capstone) | Web edition: REST API, web page, 57 tests, release v2.0.0 |

## 7. Decisions and risks
| Topic | Decision |
|-------|----------|
| Two requests at once | The web server handles one request at a time, so the data can never be changed by two requests together. This is enough for a small library. |
| Public access | The server listens on `127.0.0.1` by default. Another address must be set on purpose with `LIBRARY_HOST`. |
| Script injection | The page shows data with `textContent` and never with `innerHTML`; the server also sends a Content-Security-Policy header. |
| Large requests | Requests bigger than 10 KB are rejected with 413. |
| Damaged data files | The program stops with a clear message and writes the problem to the log. Backups can be restored. |
| No login | The system is meant for one librarian on a trusted computer. Login is future work. |

## 8. Future work
- Store data in MySQL with JDBC.
- Login for the librarian and roles.
- Overdue report and email reminders.
- Edit and delete for books and members.
- A React front end that uses the same REST API.
