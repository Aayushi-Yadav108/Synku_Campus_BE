# Unit Tests Documentation

## Overview
This directory contains comprehensive unit tests for the Synkup Campus Backend application.

## Test Structure

### Controller Tests
- `CampusControllerTest.java` - Tests campus registration and profile endpoints
- `CourseControllerTest.java` - Tests course management endpoints
- `LandingControllerTest.java` - Tests public landing page endpoints
- `CorsTest.java` - Tests CORS configuration to prevent cross-origin errors

### Service Tests
- `CampusServiceTest.java` - Tests campus registration business logic
- `CourseServiceTest.java` - Tests course management business logic

### Utility Tests
- `EmailValidatorTest.java` - Tests email validation utility
- `CampusNameValidatorTest.java` - Tests campus name validation utility

### Configuration Tests
- `WebConfigTest.java` - Tests CORS configuration

## Running Tests

### Run all tests
```bash
mvn test
```

### Run specific test class
```bash
mvn test -Dtest=CampusControllerTest
```

### Run tests with coverage report
```bash
mvn clean test jacoco:report
```
This generates coverage report at: `target/site/jacoco/index.html`

### Run tests with coverage check
```bash
mvn clean test jacoco:check
```
This runs tests and checks if coverage meets minimum thresholds (50% line coverage).

### View coverage report
After running `mvn test jacoco:report`, open:
```
target/site/jacoco/index.html
```
in your browser to view detailed coverage report.

### Coverage thresholds
- Minimum 80% line coverage per package
- Minimum 80% branch coverage per package
- Minimum 80% line coverage per class
- Minimum 80% branch coverage per class

## CORS Configuration

CORS is configured in `WebConfig.java` to prevent cross-origin errors. The configuration:
- Allows multiple origins (localhost:3000, 4200, 5173, 5174,5500)
- Supports all HTTP methods (GET, POST, PUT, DELETE, OPTIONS, PATCH)
- Allows all headers
- Enables credentials
- Sets max age to 3600 seconds

Configuration can be customized via `application.properties`:
```properties
cors.allowed-origins=http://localhost:3000,http://localhost:4200
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS,PATCH
cors.allowed-headers=*
cors.max-age=3600
```

## Test Coverage

Current test coverage includes:
- ✅ Campus registration and profile management
- ✅ Course CRUD operations
- ✅ Landing page endpoints
- ✅ CORS configuration
- ✅ Validation utilities

## Future Enhancements

- Add integration tests
- Add tests for Faculty, Company, Notification services
- Add tests for file upload functionality
- Add tests for pagination
- Add performance tests

