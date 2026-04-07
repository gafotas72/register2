# AGENTS.md - Developer Guidelines for register2

This document provides guidelines for agentic coding agents operating in this repository.

## Project Overview

- **Project Type**: Spring Boot 3.2.0 REST API with Thymeleaf frontend
- **Language**: Java 17
- **Build System**: Gradle
- **Database**: PostgreSQL (production), H2 (testing)
- **Package**: com.example.customers

## Build, Test & Lint Commands

```bash
# Build the project
./gradlew build

# Run all tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.example.customers.service.CustomerServiceTest"

# Run a single test method
./gradlew test --tests "com.example.customers.service.CustomerServiceTest.returnsAllCustomersAsDtos"

# Run tests with TestNG output directory
./gradlew test

# Checkstyle analysis
./gradlew checkstyleMain checkstyleTest

# SpotBugs analysis
./gradlew spotbugsMain spotbugsTest

# Run all checks (build + checkstyle + spotbugs)
./gradlew check

# Clean and rebuild
./gradlew clean build
```

## Code Style Guidelines

### Naming Conventions

- **Packages**: lowercase (e.g., `com.example.customers.service`)
- **Classes/Interfaces**: PascalCase (e.g., `CustomerController`, `CustomerDto`)
- **Methods**: camelCase (e.g., `findAllCustomers`, `ofId`)
- **Variables**: camelCase (e.g., `customerService`, `customerDto`)
- **Constants**: UPPER_SNAKE_CASE

### Import Organization

Imports should be organized in the following order with a blank line between groups:
1. External libraries (`java.*`, `jakarta.*`, `org.*`, `com.*`)
2. Blank line
3. Project imports (`com.example.customers.*`)

Example:
```java
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.customers.dto.CustomerDto;
import com.example.customers.service.CustomerService;
```

### Formatting Rules

- **Braces**: Required for all control structures (`if`, `else`, `for`, `while`, `do`)
- **Left curly brace**: End of line (eol)
- **Empty line separators**: Required between:
  - Package declaration
  - Import statements
  - Class/interface definitions
  - Method definitions
- **Whitespace**: Required around `if`, `else`, `for`, `while`, `do` keywords
- **Parentheses**: No padding inside parentheses (`method(arg)` not `method( arg )`)
- **Modifiers**: Follow standard modifier order

### Type Guidelines

- Use `var` instead of explicit types where possible
- Use Java records for immutable DTOs where appropriate
- Use Optional for nullable return values
- Validate input with Jakarta Bean Validation annotations

### Final modifier usage

- Make every unchanged variable, method parameter and class attribute final

### Error Handling

- Use `@ControllerAdvice` or `GlobalExceptionHandler` for centralized exception handling
- Return appropriate HTTP status codes (200, 201, 204, 400, 404, 500)
- Use `@Valid` for request body validation
- Handle repository `NotFoundException` gracefully

### Lombok Usage

- Use Lombok annotations to reduce boilerplate (`@Data`, `@Builder`, `@NoArgsConstructor`)
- Generate `@Entity` classes with `@Id`, `@GeneratedValue`
- Use `@Service` for service layer classes
- Use `@RestController` for REST endpoints

### MapStruct for Mappers

- Use MapStruct for DTO-Entity mapping
- Mapper interface generates implementation at compile time
- Place mappers in `com.example.customers.dto` package

### Security

- Use Spring Security for authentication
- Configure security in `SecurityConfig.java`
- Use `@PreAuthorize` for method-level security if needed

### Testing

- **Framework**: TestNG (not JUnit!)
- Use `@Mock` and `@MockBean` for mocking dependencies
- Use `@InjectMock` or constructor injection for test subjects
- Use `MockitoAnnotations.openMocks(this)` in `@BeforeMethod`
- Use TestNG assertions: `assertEquals`, `assertNotNull`, `assertTrue`, `assertNull`
- Use data providers for parameterized tests
- Use `@BeforeClass` and `@AfterClass` for class-level setup/teardown

Example test structure:
```java
@BeforeMethod
public void setUp() {
    MockitoAnnotations.openMocks(this);
    service = new CustomerService(repository, mapper);
}

@Test
public void testMethodName() {
    // test implementation
}
```

### Static Analysis Tools

This project uses:
- **Checkstyle**: Enforces coding standards (config in `config/checkstyle/checkstyle.xml`)
- **SpotBugs**: Finds potential bugs (config in `config/spotbugs/exclude.xml`)

Run checks before committing:
```bash
./gradlew check
```

### Database

- Use JPA annotations for entity mapping (`@Entity`, `@Table`, `@Id`, `@Column`)
- Use Spring Data JPA repositories
- Follow naming conventions for database tables and columns

### API Design

- Use RESTful conventions: `/api/resource` for collection, `/api/resource/{id}` for individual
- Use appropriate HTTP methods: GET (read), POST (create), PUT (update), DELETE (remove)
- Return DTOs, not entities, in API responses
- Use `@RequestBody` for POST/PUT bodies
