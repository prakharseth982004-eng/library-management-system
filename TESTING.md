# Testing and Quality Assurance

This document records how the Library Management System was tested, the problems that were found and fixed, and the known limitations.

## How to run the tests
```
javac -d out *.java
java -cp out LibraryTests
```
Expected last line: `Total: 57 | Passed: 57 | Failed: 0`

## Test strategy
| Type | What it checks | Tests |
|------|----------------|-------|
| Unit tests | One class or method alone (data classes, validation, search) | 11 |
| Integration tests | Service, data classes and file storage working together (issue, return, fine, save and reload) | 12 |
| Edge case and system tests | Boundary values and wrong data (day 7 and day 8, damaged files, special characters) | 6 |
| Operations tests | Backup and restore of data | 2 |
| JSON tests | Reading and writing JSON, escaping, broken input | 4 |
| Web API tests | Real HTTP requests to the REST API and the web page, status codes, special characters, large and broken requests | 20 |
| Performance tests | Speed and correctness with 2000 books | 2 |
| Manual user tests | Running the menu with normal and wrong inputs | done by hand |

## Test cases
| ID | Description | Expected result |
|----|-------------|-----------------|
| U1 | Add two books | Ids are 1 and 2 |
| U2 | New book | Available |
| U3 | Book to line and back | Same values |
| U4 | Member to line and back | Same values |
| U5 | IssueRecord to line and back | Same values, active or returned |
| U6 | Empty title | Rejected |
| U7 | Blank member name | Rejected |
| U8 | Title with the `\|` character | Character removed |
| U9 | Search with capital letters | Book found |
| U10 | Search by author | Book found |
| U11 | Search with no match | Empty list |
| I1 | Issue a book | Book becomes unavailable |
| I2 | Issue an issued book | Rejected |
| I3 | Unknown book id | Rejected |
| I4 | Unknown member id | Rejected |
| I5 | Return on time | Fine Rs 0, book available |
| I6 | Return 3 days late | Fine Rs 6 |
| I7 | Return a book that is not issued | Rejected |
| I8 | Member borrows a 4th book | Rejected (limit is 3) |
| I9 | Borrow again after a return | Allowed |
| I10 | Close and reopen the program | Books, members and records are loaded |
| I11 | Issued status after reopening | Kept |
| I12 | New id after reopening | Continues correctly |
| E1 | Return on exactly day 7 | No fine |
| E2 | Return on day 8 | Fine Rs 2 |
| E3 | Return date before issue date | Rejected |
| E3b | Book status after rejected return | Still issued |
| E4 | Damaged data file | Clear error, no crash |
| E5 | Title with `\|` saved and reloaded | Correct title |
| D1 | Backup | Copies of all data files are created |
| D2 | Restore from a backup | Data from backup time is loaded |
| D2 | Restore from a backup | Data from backup time is loaded |
| J1 | Read a flat JSON object | Values are correct |
| J2 | Write quotes and backslashes | Escaped correctly |
| J3 | Read escaped characters | Correct text |
| J4 | Read nested or broken JSON | Rejected |
| W1 | GET /api/health | 200 and status ok |
| W2 | POST /api/books | 201 and the new id |
| W3 | GET /api/books | New book is listed |
| W4 | POST a book with an empty title | 400 with an error message |
| W5 | POST /api/members | 201 |
| W6 | POST /api/issue | Book becomes unavailable |
| W7 | Issue the same book again | 400, "already issued" |
| W8 | GET /api/issued | Book and member names shown |
| W9 | POST /api/return on time | 200 and fine 0 |
| W10 | Search by keyword | Match found; empty list when nothing matches |
| W11 | Unknown address | 404 |
| W12 | DELETE /api/books | 405 |
| W13 | Request body is not JSON | 400 |
| W14 | Title with quotes and backslash | Saved and returned correctly |
| W15 | GET / | Web page served as HTML |
| W16 | POST /api/backup | 200 |
| W17 | Request body larger than 10 KB | 413 |
| W18 | Text instead of a number for bookId | 400 |
| W19 | Page source | Never uses innerHTML |
| W20 | Health counts | Correct numbers of books and members |
| P1 | Add 2000 books | Less than 3 seconds |
| P2 | Reload 2000 books | All 2000 present |

## Bugs found and fixed
| ID | Problem found | Fix |
|----|---------------|-----|
| BUG-1 | A damaged line in a data file crashed the program with `NumberFormatException` | The loading code now reports a clear `LibraryException` message |
| BUG-2 | A book could be returned with a date before its issue date | Such a return is rejected and the book stays issued |
| BUG-3 | The program crashed with `NoSuchElementException` when the input stream was closed | The menu now exits safely |
| BUG-4 | Every add operation rewrote all data files, so adding 2000 books took about 910 ms | New books and members are appended to the file, which now takes about 100 ms (about 9 times faster; exact times depend on the computer) |

## Known limitations
- Data is stored in plain text files, not in a database.
- Two people cannot use the same data files at the same time.
- Two members can have the same name.
- Searching with an empty keyword shows all books.
- The web edition has no login and handles one request at a time. It is meant for one librarian on a trusted computer.

## Manual and browser testing of the web page
The web page was also tested in a real browser: adding a book, issuing, returning, searching and backup all worked and the counters updated correctly. A book title containing `<img src=x onerror=alert(1)>` was shown as plain text and no script ran. No errors appeared in the browser console, and the page has no horizontal scrolling on a phone-size screen (390 px wide).
