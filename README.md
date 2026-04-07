# Customer Management System

REST API for managing customer/client records with a web-based UI.

## Tech Stack

- **Spring Boot 3.2.0** - Application framework
- **Java 17** - Programming language
- **Gradle 8.5** - Build system
- **PostgreSQL** - Production database
- **H2** - Testing database
- **Spring Security** - Authentication
- **Thymeleaf** - Web templates
- **MapStruct** - DTO mapping
- **TestNG** - Testing framework

## Project Structure

```
src/
├── main/java/com/example/customers/
│   ├── Application.java           # Entry point
│   ├── config/                    # Security configuration
│   ├── controller/                 # REST endpoints
│   ├── dto/                        # Data transfer objects
│   ├── entity/                     # JPA entities
│   ├── repository/                 # Data access
│   └── service/                    # Business logic
└── test/                           # Unit & integration tests
```

## Features

- Full CRUD operations for clients
- Client-Address relationship (one-to-one)
- Input validation with Jakarta Bean Validation
- Form-based authentication with Spring Security
- Responsive web UI
- Docker support

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/clients` | Get all clients |
| GET | `/api/clients/{id}` | Get client by ID |
| POST | `/api/clients` | Create new client |
| PUT | `/api/clients/{id}` | Update client |
| DELETE | `/api/clients/{id}` | Delete client |

## Getting Started

### Prerequisites

- Java 17+
- PostgreSQL (or Docker)

### Build

```bash
./gradlew build
```

### Run Tests

```bash
./gradlew test
```

### Run Application

```bash
# Set required environment variables
export DATABASE_PASSWORD=your_password
export APP_ADMIN_PASSWORD=your_password

# Run
./gradlew bootRun
```

Access at http://localhost:8080

### Docker

```bash
docker-compose up
```

## Configuration

Environment variables:
- `DATABASE_PASSWORD` - PostgreSQL password
- `APP_ADMIN_USER` - Admin username (default: admin)
- `APP_ADMIN_PASSWORD` - Admin password (required)

## Code Quality

```bash
./gradlew check  # Run checkstyle + spotbugs + tests
```
