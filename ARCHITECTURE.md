# Architecture Documentation

## Overview

This document describes the architecture of the Spring Boot CRUD microservice, including design decisions, layering, and key components.

## Architecture Pattern

The application follows a **Layered (N-Tier) Architecture Pattern** with clear separation of concerns:

```
┌─────────────────────────────────────┐
│   API Layer (REST Controllers)      │
│   - Request handling                │
│   - HTTP status code mapping        │
│   - Input validation (@Valid)       │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Service Layer (Business Logic)    │
│   - CRUD operations                 │
│   - Business rules enforcement      │
│   - Error handling                  │
│   - Logging                         │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Repository Layer (Data Access)    │
│   - Database abstraction (JPA)      │
│   - Query methods                   │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Database Layer                    │
│   - H2 (development)                │
│   - MySQL (production)              │
└──────────────────────────────────────┘
```

## Layers & Responsibilities

### 1. Controller Layer (`controller/`)

**Responsibility**: Handle HTTP requests and responses

**Key Class**: `ProductController`

**Responsibilities**:
- Receive HTTP requests
- Validate input using `@Valid` annotation
- Delegate to service layer
- Return appropriate HTTP status codes
- Handle routing with versioning (`/v1/`, `/v2/`)

**Design Decisions**:
- RESTful endpoint naming (`/v1/products` instead of `/v1/addProduct`)
- Proper HTTP methods (POST for create, PUT for update, DELETE for delete)
- Consistent response structure using `ResponseEntity`
- Global exception handling (see Exception Handler)

### 2. Service Layer (`service/`)

**Responsibility**: Implement business logic

**Key Class**: `ProductService`

**Responsibilities**:
- Implement CRUD operations
- Validate business rules
- Enforce data consistency
- Logging for debugging and monitoring
- Transaction management (inherited from Spring)
- Error handling with meaningful exceptions

**Design Decisions**:
- Null-safety checks before operations
- Throws `IllegalArgumentException` for invalid operations
- Structured logging using SLF4J
- Search functionality implemented in service

**Example Business Logic**:
```java
public Product updateProduct(Product product) {
    // Verify product exists before updating
    Product existingProduct = repository.findById(product.getId())
        .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    
    // Update fields
    existingProduct.setName(product.getName());
    // ...
    
    return repository.save(existingProduct);
}
```

### 3. Repository Layer (`repository/`)

**Responsibility**: Abstract database access

**Key Interface**: `ProductRepository extends JpaRepository<Product, Integer>`

**Responsibilities**:
- Provide CRUD operations via JpaRepository
- Define custom query methods
- Handle database interactions transparently

**Design Decisions**:
- Extend `JpaRepository` for automatic CRUD methods
- Define only necessary custom methods (`findByName`)
- Let JPA handle SQL generation and parameterized queries (SQL injection protection)

### 4. Entity Layer (`entity/`)

**Responsibility**: Represent domain objects

**Key Class**: `Product`

**Responsibilities**:
- Define data model
- Include validation constraints
- Map to database table

**Validation Constraints**:
```java
@NotBlank(message = "Product name is required")
private String name;

@PositiveOrZero(message = "Quantity cannot be negative")
private int quantity;

@Positive(message = "Price must be greater than zero")
private double price;
```

**Design Decisions**:
- Use Lombok annotations (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`) to reduce boilerplate
- Validation annotations provide automatic input validation
- Single-valued ID generation for simplicity

### 5. Exception Handling (`exception/`)

**Responsibility**: Centralized error handling

**Key Classes**:
- `GlobalExceptionHandler`: Centralized exception handling
- `ErrorResponse`: Standardized error response format

**Exception Handling Strategy**:

```
Request
  ↓
Controller → Service
  ↓
Error occurs (MethodArgumentNotValidException, IllegalArgumentException, etc.)
  ↓
GlobalExceptionHandler catches and processes
  ↓
ErrorResponse formatted and returned with appropriate HTTP status
```

**Benefits**:
- Consistent error responses across all endpoints
- Centralized logging of errors
- Proper HTTP status codes (400 for bad request, 404 for not found, 500 for server errors)
- Validation errors include detailed field information

## Cross-Cutting Concerns

### 1. Logging

**Implementation**: SLF4J with Logback (Spring Boot default)

**Strategy**:
- **DEBUG level**: Entry/exit of methods, detailed operations
- **INFO level**: Business-significant events (product created, deleted, updated)
- **WARN level**: Unexpected but recoverable conditions (product not found)
- **ERROR level**: System errors that need attention (database failures)

**Configuration** (`application.yml`):
```yaml
logging:
  level:
    com.javatechie: DEBUG
    org.springframework.web: DEBUG
```

### 2. Validation

**Implementation**: Bean Validation API with Spring Validation

**Levels**:
- **Entity-level**: Constraints on entity fields (`@NotBlank`, `@Positive`, etc.)
- **Method-level**: Input validation using `@Valid` on controller parameters

**Error Response**:
```json
{
  "timestamp": "2024-05-05T10:30:00",
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "name": "Product name is required",
    "price": "Price must be greater than zero"
  },
  "path": "/v1/products"
}
```

### 3. Transaction Management

**Implementation**: Spring's declarative transaction management

**Scope**: Service layer methods (inherited via `@Transactional`)

**Behavior**:
- Automatically wraps service methods in transactions
- Commits on successful completion
- Rollback on exceptions

## API Versioning

**Strategy**: URL-based versioning

**Current Versions**:
- **v1**: Base CRUD operations
- **v2**: Planned enhancements (pagination, advanced filtering)

**Endpoint Example**:
```
/v1/products        → Version 1 endpoint
/v2/products        → Version 2 endpoint (future)
```

**Benefits**:
- Clear version identification in URLs
- Allows maintaining multiple API versions simultaneously
- Smooth migration path for clients

## Configuration Management

**Environment-Specific Profiles**:

### Development (`application-dev.yml`)
- H2 in-memory database
- DDL: `create-drop` (reset on each startup)
- Debug logging enabled
- Full SQL logging for development

### Production (`application-prod.yml`)
- MySQL external database
- DDL: `validate` (schema must pre-exist)
- Optimized connection pooling (HikariCP)
- Minimal logging
- Compression enabled
- File-based logging with rotation

**Activation**:
```bash
# Development (default)
mvn spring-boot:run

# Production
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

## Testing Strategy

### Unit Tests (`ProductServiceTest`)
- Mock the repository layer
- Test business logic in isolation
- Verify service behavior and error handling
- Coverage: All service methods with multiple test cases

### Integration Tests (`ProductControllerTest`)
- Test controller with mocked service
- Verify HTTP status codes and response formats
- Test input validation
- Verify error responses

### Test Database
- H2 in-memory database for tests
- Automatic schema creation/cleanup
- Fast test execution

## Deployment Architecture

### Docker
- **Multi-stage build**: Separate build and runtime images
- **Base image**: Alpine JRE (minimal, ~200MB)
- **Health checks**: Built-in health endpoint for container orchestration

### Kubernetes
- **Deployment**: Manages pod replicas
- **Service**: Exposes pods internally and externally
- **HPA (Horizontal Pod Autoscaler)**: Auto-scales based on CPU utilization
- **Readiness/Liveness Probes**: Built via Spring Boot Actuator

### CI/CD Pipeline
- **GitHub Actions**: Automated testing and deployment
- **Build**: Maven compilation and packaging
- **Test**: JUnit tests with coverage reporting
- **Quality**: Code scanning and dependency checks
- **Artifact**: Docker image publishing

## Database Schema

### PRODUCT_TBL

| Column | Type | Constraints |
|--------|------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT |
| name | VARCHAR(255) | NOT NULL |
| quantity | INT | NOT NULL, >= 0 |
| price | DOUBLE | NOT NULL, > 0 |

## Performance Considerations

### 1. Connection Pooling (Production)
```yaml
hikari:
  maximum-pool-size: 20
  minimum-idle: 5
  connection-timeout: 30000
```

### 2. Batch Processing
```yaml
hibernate:
  jdbc:
    batch_size: 20
```

### 3. Response Compression
```yaml
server:
  compression:
    enabled: true
    min-response-size: 1024
```

### 4. Pagination (Future)
When implementing pagination:
```java
// Use Spring Data's Pageable interface
Page<Product> getProducts(Pageable pageable);
```

## Security Considerations

### 1. Input Validation
- All user inputs validated at controller/entity level
- Prevents invalid data from entering the system
- Rejects SQL injection attempts (JPA parameterization)

### 2. Exception Handling
- Avoids exposing internal error details to clients
- Generic messages for production errors
- Detailed logging for developers

### 3. Future Security Enhancements
- Spring Security for authentication/authorization
- HTTPS/TLS enforcement
- CORS configuration
- API key or JWT token validation

## Scalability

### Horizontal Scaling
- Stateless services (no session storage)
- Database connections via connection pooling
- Kubernetes HPA for automatic scaling

### Vertical Scaling
- Configurable thread pools
- Batch processing for bulk operations
- Connection pool optimization

## Monitoring & Observability

### Spring Boot Actuator Endpoints
- `/actuator/health`: Service health status
- `/actuator/metrics`: Application metrics
- `/actuator/info`: Application information

### Logging
- Structured logging with timestamps and log levels
- Error tracking and debugging information
- Performance monitoring through logs

### Future Enhancements
- Distributed tracing (Spring Cloud Sleuth)
- Metrics collection (Micrometer)
- Log aggregation (ELK stack, Splunk)

## Summary

This architecture balances simplicity with best practices:
- **Clear separation of concerns**: Each layer has specific responsibilities
- **Maintainability**: Changes localized to appropriate layers
- **Testability**: Layers can be tested in isolation
- **Scalability**: Stateless design enables horizontal scaling
- **Production-readiness**: Proper error handling, logging, validation
- **Developer experience**: Clear patterns and conventions
