# FakeStore Products Spring Boot Backend

A Spring Boot REST API backend that matches the exact [FakeStore API](https://fakestoreapi.com/products) product schema and provides:

- Live FakeStore API integration (`RestClient`) and idempotent MySQL sync (`POST /products/sync`)
- Full Product CRUD operations (`POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}`)
- Input validation using `@Valid` and Jakarta Bean Validation annotations (including nested `rating`)
- Centralized exception handling via `GlobalExceptionHandler` (`@RestControllerAdvice`)
- Appropriate HTTP status codes (`200`, `201`, `400`, `404`, `502`, `500`)
- Pagination and sorting using Spring Data JPA (`Pageable` / `Page<Product>`)
- Search and category filtering endpoints
- Ready-to-import Postman collection in `postman/FakeStore-Products-API.postman_collection.json`

## Tech Stack

- Java 21+ / Spring Boot 4.2.1
- Spring Web MVC & `RestClient`
- Spring Data JPA & Hibernate
- Spring Validation (`jakarta.validation`)
- MySQL 8

## Product JSON Schema (Matches FakeStore API)

```json
{
  "id": 1,
  "title": "Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops",
  "price": 109.95,
  "description": "Your perfect pack for everyday use and walks in the forest. Stash your laptop (up to 15 inches) in the padded sleeve.",
  "category": "men's clothing",
  "image": "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_t.png",
  "rating": {
    "rate": 3.9,
    "count": 120
  }
}
```

## API Endpoints

| Method | Endpoint | Description | Success Status |
| --- | --- | --- | --- |
| `POST` | `/products/sync` | Fetch all products from FakeStore API and upsert into MySQL | `200 OK` |
| `GET` | `/products/fakestore` | Fetch live products directly from FakeStore API | `200 OK` |
| `GET` | `/products/fakestore/{id}` | Fetch a single live product from FakeStore API | `200 OK` |
| `POST` | `/products` | Create a new product (validated with `@Valid`) | `201 Created` |
| `GET` | `/products` | Get all products from MySQL | `200 OK` |
| `GET` | `/products/{id}` | Get a product by ID | `200 OK` |
| `PUT` | `/products/{id}` | Update a product by ID (validated with `@Valid`) | `200 OK` |
| `DELETE` | `/products/{id}` | Delete a product by ID | `200 OK` |
| `GET` | `/products/pagination?page=0&size=5&sortBy=id&direction=asc` | Paginated and sorted products | `200 OK` |
| `GET` | `/products/search?title=...` | Exact match search by title | `200 OK` |
| `GET` | `/products/search/contains?title=...` | Case-insensitive partial title search | `200 OK` |
| `GET` | `/products/categories` | List all distinct categories | `200 OK` |
| `GET` | `/products/category/{category}` | Filter products by category | `200 OK` |

### Allowed `sortBy` Fields for Pagination

`id`, `title`, `price`, `category`, `rating.rate`, `rating.count` (`direction`: `asc` or `desc`).

## Error Response Format

All exceptions are handled by `GlobalExceptionHandler` and return a consistent JSON structure:

```json
{
  "timestamp": "2026-12-29T16:40:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for request body",
  "path": "/products",
  "validationErrors": {
    "title": "Title is required",
    "price": "Price must be greater than 0"
  }
}
```

## Configuration

Update `src/main/resources/application.properties` if your local MySQL credentials differ:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/items?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=username
spring.datasource.password={db_password}
fakestore.api.base-url=https://fakestoreapi.com
```

## Running Locally

```bash
mvn spring-boot:run
```

## Testing with Postman

1. Open Postman and click **Import**.
2. Select `postman/FakeStore-Products-API.postman_collection.json`.
3. Run **Sync All FakeStore Products to DB** first to populate MySQL with all 20 FakeStore products.
4. Test all CRUD, pagination, search, category, and validation/error requests.
