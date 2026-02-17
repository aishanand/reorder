# Audiobooks — DataTables RowReorder + Pin to Top

A Spring Boot + PostgreSQL application demonstrating DataTables RowReorder with a "pin to top" checkbox per row.

## Features

- 100 pre-seeded audiobooks in PostgreSQL
- Drag-and-drop row reordering (persisted via JDBC batch update + fractional indexing)
- Per-row checkbox to instantly pin any book(s) to the top of the list
- Bulk Pin / Unpin toolbar buttons
- Pinned rows highlighted with a purple left border
- Dark UI with genre colour badges

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| PostgreSQL | 13+ |

---

## Quick Start

### 1. Create the database

```sql
CREATE DATABASE audiobooksdb;
```

### 2. Configure credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/audiobooksdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3. Run

```bash
mvn spring-boot:run
```

The app auto-creates the table and seeds 100 rows on first start.

### 4. Open in browser

```
http://localhost:8080
```

---

## REST API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/audiobooks` | All books ordered (pinned first, then by readOrder) |
| POST | `/api/audiobooks?action=create` | Create a new book |
| POST | `/api/audiobooks?action=edit` | Edit book fields |
| POST | `/api/audiobooks?action=remove` | Delete books |
| POST | `/api/audiobooks/reorder` | Bulk update readOrder (used by drag-drop) |
| POST | `/api/audiobooks/pin` | Pin or unpin books by ID list |

### Pin Request Body

```json
{
  "ids": [3, 7, 12],
  "pinned": true
}
```

### Reorder Request Body (form-encoded)

```
data[1][readOrder]=1
data[3][readOrder]=2
data[2][readOrder]=3
```

---

## Database Schema

```sql
CREATE TABLE audiobook (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    author       VARCHAR(255) NOT NULL,
    genre        VARCHAR(100) NOT NULL,
    duration_min INT          NOT NULL,
    read_order   DOUBLE PRECISION NOT NULL DEFAULT 0,  -- fractional for O(1) reorder
    pinned       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);
```

**Why `DOUBLE PRECISION` for `read_order`?**
Fractional indexing: inserting between positions 3 and 4 assigns 3.5 — only **one row** needs updating per drag. The app auto-normalises back to integers if floating-point precision erodes after many reorders.

---

## Architecture

```
src/main/
├── java/com/example/audiobooks/
│   ├── AudiobooksApplication.java    # entry point
│   ├── controller/
│   │   └── AudiobookController.java  # REST endpoints
│   ├── service/
│   │   └── AudiobookService.java     # business logic, batch updates
│   ├── repository/
│   │   └── AudiobookRepository.java  # Spring Data JPA queries
│   ├── entity/
│   │   └── Audiobook.java            # JPA entity
│   └── dto/
│       ├── AudiobookDto.java         # DataTables response shape (DT_RowId)
│       └── DataTablesResponse.java   # { "data": [...] } wrapper
└── resources/
    ├── application.properties
    ├── schema.sql                    # DDL (runs on startup)
    ├── data.sql                      # 100 seed rows (skipped if table not empty)
    └── static/
        └── index.html                # Self-contained frontend
```
