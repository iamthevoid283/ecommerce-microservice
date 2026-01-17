# E-Commerce Microservices Learning Project

A learning-focused microservices e-commerce system built with Spring Boot 3.x, Java 21, PostgreSQL, and Docker.

## 🎯 Purpose

This project is designed for **learning and experimenting** with:
- Microservices architecture patterns
- Spring Boot 3.x features
- Database design with PostgreSQL
- Service-to-service communication
- Docker containerization
- AI-assisted development workflows

**Note**: This is NOT a production-ready system.

## 🏗️ Architecture

### Microservices

1. **User Service** (`user-service`) - User authentication and profile management
   - Port: 8081
   - Database: `user_db`

2. **Product Service** (`product-service`) - Product catalog and inventory
   - Port: 8082
   - Database: `product_db`

3. **Order Service** (`order-service`) - Order processing and management
   - Port: 8083
   - Database: `order_db`

4. **Payment Service** (`payment-service`) - Payment processing (mock)
   - Port: 8084
   - Database: `payment_db`

5. **Notification Service** (`notification-service`) - Notifications (mock)
   - Port: 8085
   - Database: `notification_db`

### Infrastructure

- **API Gateway** (`api-gateway`) - Single entry point and routing
  - Port: 8080

- **Common Module** (`common`) - Shared utilities, DTOs, and exceptions

## 🛠️ Tech Stack

- **Language**: Java 21
- **Framework**: Spring Boot 3.2.1
- **Build Tool**: Gradle 8.x
- **Database**: PostgreSQL 16
- **Containerization**: Docker & Docker Compose
- **Libraries**: Lombok, Spring Data JPA, Spring Validation

## 📋 Prerequisites

- Java 21 (JDK)
- Docker & Docker Compose
- Gradle 8.x (or use the wrapper)

## 🚀 Getting Started

### 1. Clone the repository

```bash
cd /home/sotatek/Projects/ecommerce
```

### 2. Build all services

```bash
./gradlew clean build
```

### 3. Start infrastructure (PostgreSQL databases)

```bash
docker-compose up -d
```

### 4. Run individual services

```bash
# User Service
./gradlew :user-service:bootRun

# Product Service
./gradlew :product-service:bootRun

# ... and so on
```

### 5. Access the API Gateway

```
http://localhost:8080
```

## 📁 Project Structure

```
ecommerce-microservices/
├── common/                 # Shared utilities and DTOs
├── api-gateway/           # API Gateway service
├── user-service/          # User management service
├── product-service/       # Product catalog service
├── order-service/         # Order processing service
├── payment-service/       # Payment processing service
├── notification-service/  # Notification service
├── docker-compose.yml     # Docker orchestration
├── build.gradle           # Root build configuration
└── settings.gradle        # Multi-module settings
```

## 🎓 Learning Path

1. **Phase 1**: Foundation - User Service + Database
2. **Phase 2**: Core Services - Product & Order Services
3. **Phase 3**: Advanced - Payment & Notification Services
4. **Phase 4**: Production Practices - Monitoring, Testing, Documentation

## 📝 License

This is a learning project - feel free to use and modify as needed.
