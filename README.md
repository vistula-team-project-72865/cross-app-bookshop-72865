# Bookshop 72865 – Cross-Application REST API Integration

Team Project – IT · Vistula University · Practical assignment *Cross-Application REST API Integration*

| | |
|---|---|
| **Student** | Maist – **72865** – GitHub `vistula-team-project-72865` |
| **Partner** | Bhavika – **73586** – GitHub `vistula-team-project-73586` |
| **This application (live)** | https://cross-app-bookshop-72865.onrender.com |
| **Partner application (live)** | **TODO – partner URL** |
| **Partner GitHub repository** | **TODO – partner repo** |
| **CI** | [![CI](https://github.com/vistula-team-project-72865/cross-app-bookshop-72865/actions/workflows/ci.yml/badge.svg)](https://github.com/vistula-team-project-72865/cross-app-bookshop-72865/actions/workflows/ci.yml) |

> The app runs on Render's free plan: after a period without traffic the first request can take ~50 s while the server wakes up.

## Description

**Bookshop 72865** is an online bookshop that sells its **own books** and also shows the products of an
**external supplier** – the partner's shop (73586) – like a marketplace with third-party sellers.

- **Our books** – full CRUD (add, edit, delete, search) stored in **our own PostgreSQL database**.
- **External supplier products** – fetched **by our backend** from the partner's REST API
  (`GET {partner}/api/products`) and shown in a separate, clearly marked section.
- Our own books are published for the partner at **`GET /api/products`** in the shared JSON format
  ([docs/API-CONTRACT.md](docs/API-CONTRACT.md)).
- If the partner is down, the shop keeps working: the external section shows
  *"Partner API is temporarily unavailable"* and, if available, the last successfully fetched products (marked as stale).

## Architecture

```mermaid
flowchart LR
    subgraph A["Bookshop 72865 (this repo) – Render"]
        UA["Web page<br/>Our books + External supplier products"] -->|"/api/books, /api/external-products"| BA["Spring Boot backend"]
        BA -->|JPA + Flyway| DA[("PostgreSQL<br/>Supabase, schema bookshop")]
    end
    subgraph B["Partner shop 73586 – own repo, own hosting"]
        UB["Web page<br/>Our products + External supplier products"] --> BB["Partner backend"]
        BB --> DB[("Partner's own database")]
    end
    BA -- "GET /api/products (REST, JSON)" --> BB
    BB -- "GET /api/products (REST, JSON)" --> BA
```

- Each application has **its own database**; neither touches the other's database.
- The two backends talk **only via REST** (backend-to-backend, not from the browser).
- `/api/products` returns **only local products**, so the applications never call each other in a loop.

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.0 (Web MVC, Data JPA, Validation, Actuator) |
| Partner client | Spring `RestClient` on the JDK `HttpClient` – connect timeout 5 s, read timeout 15 s |
| Database | PostgreSQL 17 (Supabase, schema `bookshop`), migrations with Flyway |
| Front-end | Static HTML + CSS + vanilla JavaScript served by Spring Boot |
| Tests | JUnit 5, Testcontainers (real PostgreSQL), fake partner server (JDK `HttpServer`) |
| CI / hosting | GitHub Actions · Docker on Render (free) |

### Code structure

```
src/main/java/pl/vistula/bookshop/
├── book/       Book entity, repository (JPQL search), service, /api/books CRUD controller
├── product/    ProductDto (shared contract) + /api/products for the partner
├── partner/    PartnerClient (REST call), ExternalProductService (timeout/fallback/cache),
│               /api/external-products for our web page
└── common/     error handling (problem details), /api/info
src/main/resources/
├── db/migration/   V1 table book, V2 demo books
├── static/         index.html, app.js, styles.css
└── application.yml
```

## REST API

Base URL: `https://cross-app-bookshop-72865.onrender.com` (or `http://localhost:8080` locally).

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/products` | **Public API for the partner** – our books in the shared format |
| `GET` | `/api/products/{id}` | one product (404 if missing) |
| `GET` | `/api/external-products` | partner's products fetched by our backend (+ status) |
| `GET` | `/api/books?q=` | our books (optional search in title/author) |
| `GET` | `/api/books/{id}` | one book |
| `POST` | `/api/books` | create a book → `201 Created` + `Location` |
| `PUT` | `/api/books/{id}` | update a book |
| `DELETE` | `/api/books/{id}` | delete a book → `204 No Content` |
| `GET` | `/api/info` | app name, student IDs, partner URL |
| `GET` | `/actuator/health` | health check (used by Render) |

### `GET /api/products` – what the partner reads

```bash
curl https://cross-app-bookshop-72865.onrender.com/api/products
```

```json
[
  {
    "id": 4,
    "name": "Clean Code",
    "description": "by Robert C. Martin – A handbook of agile software craftsmanship.",
    "price": 129.00,
    "currency": "PLN",
    "stock": 4,
    "category": "Books",
    "supplier": "Bookshop 72865"
  }
]
```

### `GET /api/external-products` – partner's products, fetched by our backend

Partner reachable:

```json
{
  "available": true,
  "stale": false,
  "partner": "Partner shop 73586",
  "source": "https://<partner-app>/api/products",
  "fetchedAt": "2026-12-11T12:00:03.512+01:00",
  "message": null,
  "products": [
    { "id": 1, "name": "USB-C Cable", "description": "1 m braided cable", "price": 19.99,
      "currency": "PLN", "stock": 40, "category": "Electronics", "supplier": "Partner shop 73586" }
  ]
}
```

Partner down (our shop keeps working):

```json
{
  "available": false,
  "stale": true,
  "partner": "Partner shop 73586",
  "source": "https://<partner-app>/api/products",
  "fetchedAt": "2026-12-11T12:00:03.512+01:00",
  "message": "Partner API is temporarily unavailable (ResourceAccessException). Showing the last known products.",
  "products": [ "…last known products…" ]
}
```

### `POST /api/books`

```bash
curl -X POST https://cross-app-bookshop-72865.onrender.com/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Pan Tadeusz","author":"Adam Mickiewicz","description":"Epic poem","price":25.00,"stock":3}'
```

```json
{ "id": 9, "title": "Pan Tadeusz", "author": "Adam Mickiewicz", "description": "Epic poem",
  "price": 25.00, "stock": 3, "createdAt": "2026-12-11T12:05:00+01:00", "updatedAt": "2026-12-11T12:05:00+01:00" }
```

Invalid input → `400 Bad Request`:

```json
{ "type": "about:blank", "title": "Bad Request", "status": 400, "detail": "Validation failed",
  "instance": "/api/books",
  "errors": { "title": "must not be blank", "price": "must be greater than or equal to 0.00", "stock": "must not be null" } }
```

Unknown id → `404 Not Found`:

```json
{ "type": "about:blank", "title": "Not Found", "status": 404, "detail": "Book 999 not found", "instance": "/api/books/999" }
```

## Database

One table in our own schema, created by Flyway ([V1](src/main/resources/db/migration/V1__create_book.sql)) and filled with 8 demo books ([V2](src/main/resources/db/migration/V2__seed_books.sql)):

| Column | Type | Constraint |
|---|---|---|
| `id` | `BIGSERIAL` | primary key |
| `title` | `VARCHAR(200)` | not null |
| `author` | `VARCHAR(120)` | not null |
| `description` | `VARCHAR(1000)` | |
| `price` | `NUMERIC(10,2)` | not null, `>= 0` |
| `stock` | `INTEGER` | not null, `>= 0` |
| `created_at`, `updated_at` | `TIMESTAMPTZ` | not null |

## Run locally

Requirements: **JDK 21**, **Maven 3.9+**, **Docker** (for PostgreSQL and the tests).

```bash
git clone https://github.com/vistula-team-project-72865/cross-app-bookshop-72865.git
cd cross-app-bookshop-72865

docker compose up -d              # PostgreSQL on localhost:5432 (db/user/password: bookshop)
mvn spring-boot:run               # http://localhost:8080
```

Optionally point it at the partner (any URL that serves `/api/products`):

```bash
PARTNER_API_URL=https://<partner-app> mvn spring-boot:run
```

Run the tests (they start their own PostgreSQL with Testcontainers – Docker must be running):

```bash
mvn verify
```

### Configuration (environment variables)

| Variable | Default | Purpose |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/bookshop` | JDBC URL of **our** database |
| `SPRING_DATASOURCE_USERNAME` / `_PASSWORD` | `bookshop` / `bookshop` | database credentials (set on Render, never committed) |
| `DB_SCHEMA` | `public` | schema for our tables (`bookshop` on Supabase) |
| `PARTNER_API_URL` | *(empty)* | base URL of the partner app, e.g. `https://partner.onrender.com` |
| `PARTNER_NAME` | `Partner shop 73586` | display name of the partner |
| `PORT` | `8080` | HTTP port (set automatically by Render) |

## Tests

`mvn verify` runs 11 integration tests against a real PostgreSQL (Testcontainers) – all green in
[GitHub Actions](https://github.com/vistula-team-project-72865/cross-app-bookshop-72865/actions/workflows/ci.yml):

| Test class | What it proves |
|---|---|
| `BookApiTest` | full CRUD, search, `400` validation errors, `404` problem details |
| `ProductApiTest` | `/api/products` follows the shared contract and contains only local data |
| `ExternalProductsTest` | partner **up** → its products are shown; partner **down** → clear message, last known data, local shop still works |
| `NotConfiguredPartnerTest` | no `PARTNER_API_URL` → clear "not configured" message |

The partner is simulated by a small JDK `HttpServer` inside the test, so the tests do not depend on the real partner.

## Deployment (Render + Supabase)

- **Render** web service (free), runtime **Docker** ([Dockerfile](Dockerfile)), region Frankfurt,
  health check `/actuator/health`. Connected as a public Git repository, so a new commit is deployed with *Manual Deploy → Deploy latest commit*.
- **Database:** Supabase PostgreSQL, our own schema `bookshop` (session pooler URL with `currentSchema=bookshop`).
  Flyway creates the table and demo data on the first start.
- Environment variables as in the table above; the password exists only in Render's settings.

## Screenshots

Taken from the live application by the [Screenshots workflow](.github/workflows/screenshots.yml) (Playwright).

| | |
|---|---|
| Whole page – **local** books (green) and **external** supplier products (orange) | ![Full page](docs/screenshots/01-full-page.png) |
| Our books – CRUD on our own database | ![Our books](docs/screenshots/02-our-books.png) |
| External supplier products – fetched from the partner's API | ![External](docs/screenshots/03-external-supplier-products.png) |
| Validation error from the API shown in the form | ![Validation](docs/screenshots/04-validation-error.png) |
| `GET /api/products` – our public API for the partner | ![API products](docs/screenshots/05-api-products.png) |
| `GET /api/external-products` – partner data with status | ![API external](docs/screenshots/06-api-external-products.png) |

## Partner

The partner application is built and deployed independently by Bhavika (73586) in her own repository.
The shared JSON format is described in [docs/API-CONTRACT.md](docs/API-CONTRACT.md).

## References

- Spring Boot reference – https://docs.spring.io/spring-boot/
- Spring Framework `RestClient` – https://docs.spring.io/spring-framework/reference/integration/rest-clients.html
- RFC 9457 Problem Details for HTTP APIs – https://www.rfc-editor.org/rfc/rfc9457
- Flyway – https://documentation.red-gate.com/flyway
- Testcontainers – https://java.testcontainers.org/
- Render Docker deploys – https://render.com/docs/docker
