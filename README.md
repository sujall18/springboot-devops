# Spring Boot CRUD Microservice

A production-ready Spring Boot REST API demonstrating best practices in microservice architecture, containerization, and cloud-native deployment.

## Overview

This project implements a comprehensive CRUD microservice for product management with:
- RESTful API design with versioning
- Docker containerization with multi-stage builds
- Kubernetes deployment with auto-scaling
- CI/CD pipeline with GitHub Actions
- Comprehensive testing and quality assurance
- Production-ready configuration management

---

## Features

- ✅ **RESTful API**: CRUD operations with proper HTTP status codes and error handling
- ✅ **Input Validation**: Request validation with meaningful error messages
- ✅ **Exception Handling**: Global exception handler with standardized error responses
- ✅ **API Versioning**: Multiple API versions (`/v1`, `/v2`) for backward compatibility
- ✅ **Logging**: Structured logging for debugging and monitoring
- ✅ **Docker**: Multi-stage build for optimized production images
- ✅ **Kubernetes**: Deployment manifests with HPA and health checks
- ✅ **CI/CD**: Automated testing and deployment with GitHub Actions
- ✅ **API Documentation**: Interactive Swagger/OpenAPI documentation
- ✅ **Testing**: Unit and integration tests with high code coverage
- ✅ **Database Support**: H2 (development) and MySQL (production)

---

## Tech Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Java 11 |
| **Framework** | Spring Boot 2.2.4 |
| **Build Tool** | Maven |
| **Database** | H2 (dev), MySQL (prod) |
| **ORM** | Spring Data JPA |
| **Validation** | Spring Validation |
| **Testing** | JUnit 5, Mockito |
| **API Docs** | SpringDoc OpenAPI 1.6.x |
| **Containerization** | Docker |
| **Orchestration** | Kubernetes |
| **CI/CD** | GitHub Actions |
| **Code Quality** | SonarQube, CheckStyle |

---

## Project Structure

```
springboot-devops/
├── src/
│   ├── main/
│   │   ├── java/com/javatechie/crud/example/
│   │   │   ├── SpringBootCrudExample2Application.java
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java
│   │   │   ├── service/
│   │   │   │   └── ProductService.java
│   │   │   ├── repository/
│   │   │   │   └── ProductRepository.java
│   │   │   ├── entity/
│   │   │   │   └── Product.java
│   │   │   ├── dto/
│   │   │   │   └── ProductDTO.java
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── config/
│   │   │       └── ApplicationConfig.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   └── test/
│       └── java/com/javatechie/crud/example/
│           ├── controller/
│           ├── service/
│           └── integration/
├── k8s/
│   ├── namespace.yaml
│   ├── deploy-v1.0.yaml
│   └── ingress.yaml
├── .github/
│   └── workflows/
│       └── ci-cd.yml
├── Dockerfile
├── pom.xml
├── CHANGELOG.md
├── CONTRIBUTING.md
├── ARCHITECTURE.md
└── README.md
```

---

## API Endpoints

### v1 API (Base Version)

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|-------------|
| GET | `/v1/products` | List all products | 200 |
| POST | `/v1/products` | Create a new product | 201 |
| GET | `/v1/products/{id}` | Get product by ID | 200, 404 |
| PUT | `/v1/products/{id}` | Update product | 200, 404 |
| DELETE | `/v1/products/{id}` | Delete product | 204, 404 |
| GET | `/v1/products/search` | Search by name | 200, 400 |

### v2 API (Enhanced Version)

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|-------------|
| GET | `/v2/products` | List with pagination | 200 |
| POST | `/v2/products` | Create product with validation | 201 |
| GET | `/v2/products/search` | Advanced search with filters | 200, 400 |

### Health & Monitoring

| Endpoint | Description |
|----------|-------------|
| `/actuator/health` | Service health check |
| `/actuator/metrics` | Metrics and monitoring |
| `/swagger-ui.html` | Interactive API documentation |

---

## Quick Start

### Prerequisites

- Java 11+
- Maven 3.6+
- Docker & Docker Compose (optional)
- Kubernetes cluster (Minikube for local development)

### Local Development

```bash
# Clone repository
git clone https://github.com/sujall18/springboot-devops.git
cd springboot-devops

# Run with Maven
mvn clean spring-boot:run

# Build JAR
mvn clean package

# Run with Docker
docker build -t spring-crud:latest .
docker run -p 8080:8080 spring-crud:latest
```

### Access the Application

```bash
# API
curl http://localhost:8080/v1/products

# Health Check
curl http://localhost:8080/actuator/health

# Swagger UI
open http://localhost:8080/swagger-ui.html
```

### Example API Usage

**Create a Product:**
```bash
curl -X POST http://localhost:8080/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "quantity": 5,
    "price": 55000.0
  }'
```

**Get All Products:**
```bash
curl http://localhost:8080/v1/products
```

**Search Products:**
```bash
curl "http://localhost:8080/v1/products/search?keyword=Laptop"
```

**Update Product:**
```bash
curl -X PUT http://localhost:8080/v1/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Gaming Laptop",
    "quantity": 3,
    "price": 75000.0
  }'
```

**Delete Product:**
```bash
curl -X DELETE http://localhost:8080/v1/products/1
```

---

## Kubernetes Deployment

### Prerequisites

```bash
minikube start
kubectl create namespace springboot-app
```

### Deploy to Kubernetes

```bash
# Apply namespace and configurations
kubectl apply -f k8s/namespace.yaml

# Deploy application
kubectl apply -f k8s/deploy-v1.0.yaml

# Port forward to access locally
kubectl port-forward svc/crud-svc 8080:80 -n default

# Access application
curl http://localhost:8080/v1/products
```

### Check Deployment Status

```bash
# View pods
kubectl get pods

# View services
kubectl get svc

# View logs
kubectl logs -f deployment/crud

# Check HPA status
kubectl get hpa
```

---

## Testing

```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn test jacoco:report

# View coverage report
open target/site/jacoco/index.html

# Run specific test class
mvn test -Dtest=ProductServiceTest

# Run with SonarQube analysis
mvn sonar:sonar -Dsonar.host.url=http://localhost:9000
```

---

## CI/CD Pipeline

This project uses GitHub Actions for automated testing and deployment:

1. **Code Quality**: Runs tests and code analysis on every push
2. **Build**: Creates optimized Docker images
3. **Security**: Scans dependencies for vulnerabilities
4. **Deployment**: Auto-deploys to staging/production

See `.github/workflows/ci-cd.yml` for workflow configuration.

---

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-----------|---------|
| `SPRING_PROFILES_ACTIVE` | Active profile (dev/prod) | dev |
| `DB_URL` | Database connection URL | H2 |
| `DB_USERNAME` | Database username | sa |
| `DB_PASSWORD` | Database password | (empty) |
| `SERVER_PORT` | Application port | 8080 |

### Application Profiles

- **Development** (`application-dev.yml`): H2 in-memory database, debug logging
- **Production** (`application-prod.yml`): MySQL, optimized configuration

```bash
# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

---

## Architecture

This microservice follows a layered architecture pattern:

```
┌─────────────────────────────────────┐
│       REST Controller Layer          │
│  (HTTP Requests/Responses)           │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│       Service Layer                  │
│  (Business Logic & Validation)       │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│       Repository Layer               │
│  (Database Abstraction)              │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│       Database Layer                 │
│  (H2/MySQL)                          │
└──────────────────────────────────────┘
```

For detailed architecture documentation, see `ARCHITECTURE.md`.

---

## Contributing

Contributions are welcome! Please see `CONTRIBUTING.md` for guidelines on:
- Code style and conventions
- Testing requirements
- Commit message format
- Pull request process

---

## Performance Considerations

- **Connection Pooling**: HikariCP for optimal database connections
- **Caching**: Spring Cache abstraction for frequently accessed data
- **Async Processing**: Optional async endpoint handling for long operations
- **Kubernetes HPA**: Auto-scales based on CPU utilization

---

## Monitoring & Logging

The application provides comprehensive monitoring through:

- **Spring Boot Actuator**: Health, metrics, and application insights at `/actuator`
- **Structured Logging**: SLF4J with JSON output support
- **Container Health Checks**: Built-in health endpoint in Docker/Kubernetes
- **Custom Metrics**: Business-specific metrics for product operations

---

## Security Considerations

- Input validation on all endpoints
- SQL injection protection via parameterized queries (JPA)
- XSS protection through Spring Security defaults
- CORS configuration for safe cross-origin requests
- Secure password handling in production

---

## Troubleshooting

### Application won't start
```bash
mvn clean install
mvn spring-boot:run -X
```

### Port already in use
```bash
# Change port in application.yml
# Or kill the process on port 8080
lsof -i :8080
kill -9 <PID>
```

### Database connection issues
- Verify database is running
- Check `application-prod.yml` credentials
- Ensure database URL is correct

### Kubernetes deployment fails
```bash
kubectl describe pod <pod-name>
kubectl logs <pod-name>
```

---

## Future Enhancements

- [ ] Add pagination for product listing
- [ ] Implement caching layer (Redis)
- [ ] Add batch operations
- [ ] GraphQL API alongside REST
- [ ] Event-driven architecture with message queues
- [ ] Database migration with Flyway
- [ ] Advanced search with Elasticsearch

---

## License

This project is open source and available under the MIT License.

---

## Author

**Sujal Gaddam**

- GitHub: [@sujall18](https://github.com/sujall18)
- Email: sujal.gaddam@example.com

---

## Support

For issues, questions, or suggestions:
1. Check existing issues on GitHub
2. Review the `ARCHITECTURE.md` for design decisions
3. See `CONTRIBUTING.md` for development guidelines
4. Open a new issue with detailed description

---

## Acknowledgments

- Spring Boot documentation and best practices
- Kubernetes community guidelines
- Open source community contributions
