# Library Management System

Spring Boot 3.5 service (Java 25, Gradle, PostgreSQL) for managing books, patrons and lending.


## REST API

| Area | Endpoint | Purpose |
|---|---|---|
| Books | `POST /api/books` | Add a book (`isbn,title,author,publicationYear,copies`) |
| | `GET /api/books`, `GET /api/books/{id}` | List / fetch |
| | `PUT /api/books/{id}` | Update details and copy count |
| | `DELETE /api/books/{id}` | Remove (soft delete; refused while copies are on loan) |
| | `GET /api/books/search?type=TITLE\|AUTHOR\|ISBN&q=...` | Search |
| Patrons | `POST /api/patrons`, `PUT /api/patrons/{id}` | Register / update (`name,email,membershipType,active`) |
| | `GET /api/patrons`, `GET /api/patrons/{id}` | List / fetch |
| | `GET /api/patrons/{id}/history` | Borrowing history, newest first |
| Lending | `POST /api/loans/checkout` | `{ "patronId": 1, "bookId": 1 }` |
| | `POST /api/loans/{loanId}/return` | Return a book |
| | `GET /api/loans/active`, `GET /api/loans/overdue` | Open / overdue loans |
| Inventory | `GET /api/inventory` | Totals: titles, copies, available, borrowed |
| | `GET /api/inventory/available`, `/borrowed` | Titles with copies on the shelf / out on loan |

# airtribe-training-library-management-system
