# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Input validation with Spring Validation and custom validation constraints
- Global exception handler with standardized error responses
- Comprehensive unit and integration tests with high code coverage
- API documentation with SpringDoc OpenAPI (Swagger)
- Environment-specific configuration (dev, prod)
- GitHub Actions CI/CD pipeline with automated testing and quality checks
- Professional documentation (README, ARCHITECTURE, CONTRIBUTING)
- Logging with SLF4J across all layers
- Search functionality with null-safety checks
- Kubernetes deployment with health checks and HPA

### Changed
- Refactored REST endpoints to follow RESTful conventions
- Endpoint paths changed from `/addProduct` to `/v1/products` with proper HTTP methods
- Improved ProductService with null-safety and error handling
- Enhanced Product entity with validation constraints
- Restructured exception handling for consistency

### Fixed
- Duplicate imports in ProductController
- Null pointer exception risk in ProductService.updateProduct
- Missing null checks before database operations
- Inconsistent error responses

### Deprecated
- Old endpoint naming convention (will be removed in v3.0.0)

## [v2.0.0] - 2025-06-30
### Added
- Error handling for missing/empty search query
- 404 if no products found

## [v1.1.0] - 2025-06-30
### Added
- `/products/search?keyword=...` endpoint for keyword-based search

## [v1.0.0] - 2025-06-30
### Added
- `/products` listing endpoint
- `/actuator/health` for service health
