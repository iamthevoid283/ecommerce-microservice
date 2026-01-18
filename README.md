# E-Commerce Microservices

A comprehensive e-commerce platform built with Spring Boot microservices architecture.

## Quick Start

```bash
# Start all databases
docker-compose up -d

# Build the project
./gradlew clean build

# Run a specific service
./gradlew :user-service:bootRun
```

## Documentation

All project documentation is available in the [`docs/`](./docs) directory:

| Document | Description |
|----------|-------------|
| [ARCHITECTURE.md](./docs/ARCHITECTURE.md) | System architecture with diagrams |
| [PROJECT_STRUCTURE.md](./docs/PROJECT_STRUCTURE.md) | Detailed project structure |
| [QUICKSTART.md](./docs/QUICKSTART.md) | Quick start guide (Vietnamese) |
| [TEST_CASES.md](./docs/TEST_CASES.md) | API test cases & examples |
| [README.md](./docs/README.md) | Detailed README |
| [SECURITY.md](./docs/SECURITY.md) | Security & authentication |
| [SETUP_COMPLETE.md](./docs/SETUP_COMPLETE.md) | Setup completion guide |

## Services

| Service | Port | Description |
|---------|------|-------------|
| API Gateway | 8080 | Single entry point |
| User Service | 8081 | User management |
| Product Service | 8082 | Product catalog |
| Order Service | 8083 | Order processing |
| Payment Service | 8084 | Payment processing |
| Notification Service | 8085 | Notifications |

## Tech Stack

- **Java 21** + **Spring Boot 3.2.1**
- **PostgreSQL 16** (Database per service)
- **Docker** & **Docker Compose**
- **Gradle 8.5** (Multi-module)

## License

MIT
