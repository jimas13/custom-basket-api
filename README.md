# basket
# Basket API

A RESTful shopping basket application built with Java, Spring Boot, Gradle, Hibernate/JPA and PostgreSQL.

The project follows **Onion Architecture** principles, separating business logic from infrastructure and presentation concerns.

## 1. Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Spring Boot 4.2.1 | Application framework |
| Gradle | Build and dependency management |
| Spring Web MVC | REST API |
| Hibernate | ORM implementation |
| Jakarta Persistence (JPA) | Persistence specification |
| PostgreSQL | Relational database |
| Flyway | Database schema migrations and seed data |
| Jakarta Validation | Request validation |
| springdoc-openapi | OpenAPI documentation and Swagger UI |
| JUnit 5 / Mockito | Unit testing |

**Architectural decision:** Spring Data JPA was deliberately excluded. Repository interfaces and implementations are explicitly defined using JPA's `EntityManager` to understand and control the Repository Pattern.

## 2. Project Architecture

The project uses a single Gradle module, with package-level separation of architectural layers.

```text
src/main/java/com/jimas13/basket/
│
├── BasketApplication.java
│
├── domain/
│   ├── product/
│   │   └── Product.java
│   ├── basket/
│   │   ├── Basket.java
│   │   └── BasketItem.java
│   └── exceptions/
│
├── application/
│   ├── basket/
│   │   └── BasketService.java
│   ├── product/
│   │   └── ProductService.java
│   ├── ports/
│   │   ├── BasketRepository.java
│   │   ├── ProductRepository.java
│   │   └── TransactionManager.java
│   └── exceptions/
│
├── infrastructure/
│   └── persistence/
│       ├── configuration/
│       │   ├── JpaConfiguration.java
│       │   └── InfrastructureConfiguration.java
│       ├── entities/
│       │   ├── ProductEntity.java
│       │   ├── BasketEntity.java
│       │   └── BasketItemEntity.java
│       ├── repositories/
│       │   ├── JpaProductRepository.java
│       │   └── JpaBasketRepository.java
│       └── transactions/
│           └── SpringTransactionManager.java
│
└── api/
    ├── controllers/
    │   ├── BasketController.java
    │   └── ProductController.java
    ├── dto/
    │   ├── requests/
    │   └── responses/
    ├── mappers/
    ├── exception/
    │   └── GlobalExceptionHandler.java
    └── configuration/
        ├── ApplicationServicesConfiguration.java
        └── OpenApiConfiguration.java
```

### Dependency Direction

The intended dependency direction is:

```text
API ───────────────> Application ───────────────> Domain
 │                         ▲
 │                         │
 └────> Infrastructure ────┘
                │
                └──────────────────────────────> Domain
```

- **Domain:** Contains business entities, business rules and domain exceptions. It has no dependency on Spring or Hibernate.
- **Application:** Contains use cases, application services, repository interfaces and transaction abstractions.
- **Infrastructure:** Implements persistence, transaction management and other technical integrations.
- **API:** Exposes REST endpoints, handles HTTP requests and responses, and acts as the composition root.

## 3. Domain Model

The application currently contains three main domain concepts.

### Product

Represents a catalog product.

Properties:
- ID
- Name
- Description
- Price

Products are immutable after construction and enforce basic business invariants, such as a non-empty name and a non-negative price.

### Basket

Represents a shopping basket and acts as an **Aggregate Root**.

Responsibilities:
- Add products.
- Remove products.
- Update product quantities.
- Calculate the basket total.
- Maintain consistency of its internal collection.

### BasketItem

Represents a product within a basket.

Properties:
- Product
- Quantity
- Unit price

The unit price is captured when the product is added to the basket. This preserves the original price even if the catalog price changes later.

The Basket aggregate controls modifications to its items rather than exposing its internal collection for direct modification.

## 4. Application Layer

Application services orchestrate use cases without depending on HTTP, Spring or database implementations.

### BasketService

Provides operations for:
- Creating a basket.
- Retrieving a basket.
- Adding products.
- Removing products.
- Updating item quantities.

### ProductService

Provides operations for:
- Creating products.
- Retrieving a product.
- Listing all products.

### Repository Pattern

Repository interfaces are defined in the Application layer:

```java
public interface ProductRepository {
    Optional<Product> findById(Long id);
    List<Product> findAll();
    Product save(Product product);
}
```

```java
public interface BasketRepository {
    Optional<Basket> findById(Long id);
    Basket save(Basket basket);
}
```

Infrastructure provides their implementations using Hibernate and `EntityManager`.

This keeps Application independent of the persistence technology.

### Transaction Management

A transaction abstraction is defined in Application:

```java
public interface TransactionManager {
    <T> T execute(Supplier<T> operation);
}
```

Infrastructure implements this abstraction using Spring's `TransactionTemplate`.

Application services establish transaction boundaries around complete use cases rather than individual database operations.

## 5. Infrastructure and Persistence

### JPA Configuration

JPA infrastructure is configured explicitly through `JpaConfiguration`.

It creates:
- `EntityManagerFactory`
- Shared `EntityManager`
- `JpaTransactionManager`

The Hibernate configuration is externalized through application properties.

Hibernate schema management is configured to use:

```properties
app.persistence.hibernate.ddl-auto=validate
```

Flyway owns schema creation and evolution. Hibernate validates the resulting schema instead of modifying it.

### Persistence Entities

Persistence entities are deliberately separate from domain objects.

| Domain model | Persistence model |
|---|---|
| Product | ProductEntity |
| Basket | BasketEntity |
| BasketItem | BasketItemEntity |

The persistence model uses JPA annotations and relationships.

The relationships are:

- Basket → One-to-Many → BasketItem
- BasketItem → Many-to-One → Basket
- BasketItem → Many-to-One → Product

Basket items use cascade operations and orphan removal through the Basket entity.

### Explicit Repository Implementations

`JpaProductRepository` and `JpaBasketRepository` implement the Application repository contracts.

They are responsible for:
- Loading persistence entities.
- Mapping persistence entities to domain objects.
- Mapping domain objects to persistence entities.
- Persisting and synchronizing changes.

The basket repository uses a synchronization strategy rather than deleting and recreating every basket item on each save.

It:
1. Loads the existing basket entity.
2. Matches persisted items against domain items using product IDs.
3. Updates existing quantities.
4. Inserts newly added items.
5. Removes items no longer present in the domain aggregate.

Hibernate dirty checking and orphan removal handle the resulting persistence changes.

## 6. Database and Flyway Migrations

The application uses PostgreSQL.

Database migrations are stored under:

```text
src/main/resources/db/migration/
```

Current migrations:

```text
V1__create_initial_schema.sql
V2__seed_products.sql
```

### V1 — Initial Schema

Creates the following tables:

- `products`
- `baskets`
- `basket_items`

It also defines:
- Primary keys.
- Foreign keys.
- Unique constraint on `(basket_id, product_id)`.
- Quantity and price check constraints.
- Product lookup index.

### V2 — Seed Products

Inserts five sample products:

- Mechanical Keyboard
- Wireless Mouse
- 27-inch Monitor
- USB-C Hub
- Laptop Stand

Flyway tracks executed migrations in `flyway_schema_history` and executes each versioned migration only once.

**Important:** Executed migrations should not be modified. New schema or data changes should be introduced through additional migrations.

## 7. Application Configuration

The current `application.properties` configuration:

```properties
spring.application.name=basket-api

spring.datasource.url=jdbc:postgresql://localhost:5432/basketdb
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

app.persistence.hibernate.ddl-auto=validate
app.persistence.hibernate.show-sql=true
app.persistence.hibernate.format-sql=true
```

The database password is provided through an environment variable rather than being hardcoded.

## 8. Dependency Injection and Bean Registration

Application services do not use Spring's `@Service` annotation.

Instead, dependencies are explicitly registered using `@Configuration` and `@Bean`.

`ApplicationServicesConfiguration` registers:
- BasketService.
- ProductService.
- Response mappers.

`InfrastructureConfiguration` registers:
- Repository implementations.
- Application transaction manager adapter.

This makes the composition root explicit and keeps Application services independent of Spring.

Constructor injection is used throughout the application.

## 9. REST API

The API exposes the following endpoints.

### Products

Base route: `/api/products`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/products` | Create a product |
| GET | `/api/products` | Retrieve all products |
| GET | `/api/products/{id}` | Retrieve a product by ID |

### Baskets

Base route: `/api/baskets`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/baskets` | Create a basket |
| GET | `/api/baskets/{basketId}` | Retrieve a basket |
| POST | `/api/baskets/{basketId}/items` | Add a product to a basket |
| PUT | `/api/baskets/{basketId}/items/{productId}` | Update item quantity |
| DELETE | `/api/baskets/{basketId}/items/{productId}` | Remove an item |

### DTOs

The API uses dedicated request and response DTOs.

Request DTOs include:
- `CreateProductRequest`
- `AddProductToBasketRequest`
- `UpdateBasketItemQuantityRequest`

Response DTOs include:
- `ProductResponse`
- `BasketResponse`
- `BasketItemResponse`

Domain and persistence objects are not directly exposed through HTTP endpoints.

Dedicated response mappers translate domain objects into API responses.

## 10. Validation and Exception Handling

Request validation uses Jakarta Validation.

Examples of validation annotations:

```java
@NotBlank
@Size(max = 150)
String name;
```

```java
@NotNull
@Positive
Long productId;
```

```java
@NotNull
@DecimalMin("0.00")
BigDecimal price;
```

Controllers use `@Valid` to trigger request validation.

### Centralized Exception Handling

`GlobalExceptionHandler` uses Spring's `@RestControllerAdvice` to handle exceptions across controllers.

The application uses `ProblemDetail` for standardized error responses based on RFC 9457.

Expected HTTP status codes:

| Scenario | HTTP status |
|---|---|
| Successful request | 200 OK |
| Resource created | 201 Created |
| Resource not found | 404 Not Found |
| Invalid request or validation failure | 400 Bad Request |
| Unexpected server error | 500 Internal Server Error |

Application-specific exceptions distinguish missing resources from invalid business operations.

Domain exceptions protect business invariants independently of the HTTP layer.

## 11. OpenAPI Documentation

The project uses `springdoc-openapi` to generate an OpenAPI specification from the Spring MVC controllers, DTOs and annotations.

Swagger UI provides an interactive interface for exploring and testing endpoints.

Available URLs:

| Resource | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| OpenAPI YAML | `http://localhost:8080/v3/api-docs.yaml` |

`OpenApiConfiguration` defines API metadata such as title, version and description.

Controllers use OpenAPI annotations to document operations, endpoint descriptions and expected responses.

## 12. Running the Application

### Prerequisites

- JDK 25
- PostgreSQL
- Gradle (or the included Gradle Wrapper)

### Database Setup

Create the PostgreSQL database:

```sql
CREATE DATABASE basketdb;
```

Set the database password environment variable.

Linux/macOS:

```bash
export DB_PASSWORD=your_password
```

Windows PowerShell:

```powershell
$env:DB_PASSWORD="your_password"
```

### Run the Application

Using the Gradle Wrapper:

```bash
./gradlew bootRun
```

On Windows:

```powershell
.\gradlew.bat bootRun
```

Flyway automatically executes pending migrations during application startup.

### Build the Project

```bash
./gradlew clean build
```

## 13. Testing

The project includes JUnit 5 and Mockito for unit testing.

The intended testing strategy is:

1. Domain unit tests to verify business rules and invariants.
2. Application service unit tests using mocked repository dependencies.
3. Integration tests to verify database persistence, transaction behavior and application wiring.
4. API/controller tests to verify HTTP behavior, validation and response serialization.

Integration and controller testing are planned for the final development stage.

## 14. Current Design Decisions and Future Improvements

The following improvements are intentionally left for subsequent development:

- Optimistic concurrency control using JPA `@Version`.
- More specific domain exceptions for invalid operations.
- Additional domain and application unit tests.
- Integration and controller tests.
- Spring profiles for development and production.
- Improved externalized configuration and secret management.
- Structured logging and Spring Boot Actuator.
- Production-oriented health checks and monitoring.
- Exporting and version-controlling the generated OpenAPI specification.

---

## Architecture Goals

The main objective of this project is to explore how to build a maintainable Java Spring Boot application using concepts familiar from Clean/Onion Architecture.

The implementation deliberately favors explicit abstractions and dependency registration over framework conveniences, making the responsibilities of each architectural layer visible and understandable.
