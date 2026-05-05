# Contributing to Spring Boot CRUD Microservice

Thank you for considering contributing to this project! This document provides guidelines and instructions for contributing.

## Code of Conduct

- Be respectful and professional
- Provide constructive feedback
- Focus on the code, not the person
- Help others learn and grow

## Getting Started

### Prerequisites

- Java 11+
- Maven 3.6+
- Git
- IDE of your choice (IntelliJ IDEA, Eclipse, VS Code)

### Development Setup

```bash
# Clone the repository
git clone https://github.com/sujall18/springboot-devops.git
cd springboot-devops

# Create a feature branch
git checkout -b feature/your-feature-name

# Install dependencies
mvn clean install

# Run the application
mvn spring-boot:run

# Run tests
mvn test
```

## Development Workflow

### 1. Before You Start

- Check existing issues and pull requests to avoid duplication
- Open an issue to discuss major changes before implementing
- Ensure your local branch is up-to-date with `main`

### 2. Code Style & Standards

#### Naming Conventions

```java
// Classes: PascalCase
public class ProductService { }

// Methods & variables: camelCase
public List<Product> getProducts() { }
private String productName;

// Constants: UPPER_SNAKE_CASE
private static final String DEFAULT_PROFILE = "dev";
```

#### Code Organization

```java
// 1. Package declaration
package com.javatechie.crud.example.service;

// 2. Imports (organized and grouped)
import org.springframework.stereotype.Service;
import com.javatechie.crud.example.entity.Product;

// 3. Class declaration and JavaDoc
/**
 * Service for managing Product operations.
 */
public class ProductService { }

// 4. Instance variables
private ProductRepository repository;

// 5. Constructor
public ProductService() { }

// 6. Public methods (organized by functionality)
public Product saveProduct(Product product) { }

// 7. Private helper methods
private void validateProduct(Product product) { }
```

#### Formatting

```bash
# Run code formatting (if configured)
mvn spring-javaformat:apply

# Or use IDE's code formatting (Ctrl+Alt+L in IntelliJ)
```

### 3. Logging

Use structured logging for consistency:

```java
// Good: Includes relevant information
logger.info("Creating new product: {}", product.getName());
logger.error("Failed to update product with ID: {}", id, exception);

// Avoid: Too verbose or insufficient information
logger.debug("Entering method");
logger.error("Error occurred");
```

### 4. Error Handling

```java
// Good: Specific exception with message
throw new IllegalArgumentException("Product not found with ID: " + id);

// Good: Using Optional properly
Product product = repository.findById(id)
    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

// Avoid: Swallowing exceptions
try {
    // code
} catch (Exception e) {
    // Silent failure - BAD!
}
```

### 5. Validation

Add validation constraints to entity fields:

```java
@NotBlank(message = "Product name is required")
private String name;

@Positive(message = "Price must be greater than zero")
private double price;
```

## Testing Requirements

### Unit Tests

Write unit tests for all service methods:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ProductServiceTest

# Run with coverage report
mvn test jacoco:report
```

### Test Coverage

- Minimum target: 80% code coverage
- Test both success and failure scenarios
- Use meaningful test names describing what is being tested

### Writing Tests

```java
@Test
void testSaveProductSuccess() {
    // Arrange: Set up test data
    Product product = new Product(0, "Laptop", 5, 55000.0);
    when(repository.save(any())).thenReturn(product);
    
    // Act: Execute the method
    Product result = service.saveProduct(product);
    
    // Assert: Verify the result
    assertNotNull(result);
    assertEquals("Laptop", result.getName());
}

@Test
void testUpdateProductNotFound() {
    // Test error scenarios
    assertThrows(IllegalArgumentException.class, () -> {
        service.updateProduct(new Product(999, "Test", 0, 0));
    });
}
```

## Commit Guidelines

### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- `feat`: A new feature
- `fix`: A bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting, missing semicolons, etc.)
- `refactor`: Code refactoring without feature changes
- `test`: Adding or updating tests
- `chore`: Build process, dependencies, or tooling changes

### Scope

The scope specifies what part of the code is affected:
- `controller`
- `service`
- `repository`
- `entity`
- `exception`
- `config`

### Examples

```bash
# Good commits
git commit -m "feat(controller): add product search endpoint"
git commit -m "fix(service): handle null product in update method"
git commit -m "test(service): add comprehensive ProductService tests"
git commit -m "docs: update README with API documentation"

# Avoid
git commit -m "fixed stuff"
git commit -m "updates"
git commit -m "WIP"
```

### Commit Body

Include details about why the change was made:

```
fix(service): prevent NullPointerException in updateProduct

The updateProduct method did not validate that the product
exists before attempting to update it. Added existsById
check and throw IllegalArgumentException with descriptive
message.

Fixes #123
```

## Pull Request Process

### Before Submitting

1. Ensure all tests pass:
   ```bash
   mvn clean test
   ```

2. Check code formatting:
   ```bash
   mvn spring-javaformat:apply
   ```

3. Update documentation if needed (README, ARCHITECTURE.md)

4. Update CHANGELOG.md with your changes

### PR Title Format

Use the same format as commit messages:
```
feat(controller): add product pagination support
fix(service): handle concurrent updates safely
```

### PR Description Template

```markdown
## Description
Brief description of what this PR does

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Added unit tests
- [ ] Added integration tests
- [ ] All tests pass locally

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Comments added for complex logic
- [ ] Documentation updated
- [ ] No new warnings generated
- [ ] Tests added/updated

## Related Issues
Fixes #123
```

### Review Process

1. Code review focuses on:
   - Correctness and logic
   - Test coverage
   - Code style and standards
   - Performance considerations
   - Security implications

2. Address feedback constructively:
   - Push additional commits for changes
   - Respond to comments
   - Re-request review when ready

## Common Contributions

### Adding a New Feature

1. Create a feature branch:
   ```bash
   git checkout -b feature/new-feature
   ```

2. Implement the feature:
   - Controller method
   - Service logic
   - Repository method (if needed)
   - Entity validation (if needed)

3. Add tests:
   - Unit tests for service
   - Integration tests for controller

4. Update documentation:
   - README.md (API endpoints)
   - ARCHITECTURE.md (design decisions)
   - CHANGELOG.md

### Fixing a Bug

1. Create a fix branch:
   ```bash
   git checkout -b fix/bug-description
   ```

2. Reproduce the bug with a test:
   ```java
   @Test
   void testBugScenario() {
       // Test that reproduces the bug
   }
   ```

3. Fix the bug:
   - Minimal changes to fix the issue
   - Don't refactor unrelated code

4. Verify the fix:
   ```bash
   mvn test
   ```

### Updating Documentation

1. Update relevant files:
   - README.md for user-facing changes
   - ARCHITECTURE.md for design changes
   - Code comments for complex logic

2. Keep documentation in sync with code

## Project Structure

```
springboot-devops/
├── src/
│   ├── main/
│   │   ├── java/com/javatechie/crud/example/
│   │   │   ├── controller/       # REST endpoints
│   │   │   ├── service/          # Business logic
│   │   │   ├── repository/       # Data access
│   │   │   ├── entity/           # Domain models
│   │   │   └── exception/        # Exception handling
│   │   └── resources/
│   │       └── application*.yml  # Configuration
│   └── test/
│       └── java/com/javatechie/crud/example/
│           ├── controller/       # Controller tests
│           └── service/          # Service tests
├── k8s/                          # Kubernetes manifests
├── .github/workflows/            # CI/CD pipelines
├── pom.xml                       # Maven configuration
├── Dockerfile                    # Docker configuration
└── README.md                     # Project documentation
```

## Common Tasks

### Running the Application

```bash
# Development (H2 database)
mvn spring-boot:run

# Production (MySQL database)
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

### Running Tests

```bash
# All tests
mvn test

# Specific test class
mvn test -Dtest=ProductServiceTest

# With coverage
mvn clean test jacoco:report
open target/site/jacoco/index.html
```

### Building Docker Image

```bash
docker build -t spring-crud:latest .
docker run -p 8080:8080 spring-crud:latest
```

### Deploying to Kubernetes

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/deploy-v1.0.yaml
kubectl port-forward svc/crud-svc 8080:80
curl http://localhost:8080/v1/products
```

## Performance Considerations

When implementing features:

1. **Database queries**: Minimize N+1 queries
2. **Collection operations**: Use streams efficiently
3. **Logging**: Avoid logging in tight loops
4. **Connection pooling**: Rely on HikariCP configuration
5. **Caching**: Consider caching for frequently accessed data

## Security Considerations

When implementing features:

1. **Input validation**: Always validate user input
2. **SQL injection**: Use parameterized queries (automatic with JPA)
3. **Authentication**: Implement Spring Security for protected endpoints
4. **Logging**: Never log sensitive information (passwords, tokens)
5. **Dependencies**: Keep dependencies updated for security patches

## Getting Help

- Check existing issues: https://github.com/sujall18/springboot-devops/issues
- Review documentation: README.md, ARCHITECTURE.md
- Start discussions for major changes
- Ask in pull request comments

## Recognition

Contributors will be:
- Listed in CHANGELOG.md for significant changes
- Recognized in project documentation
- Credited as collaborators

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

Thank you for contributing! Your improvements help make this project better.
