# Quick Start Guide

## Prerequisites
- Java 21 installed
- Docker and Docker Compose installed
- Gradle (or use the wrapper)

## Step 1: Start PostgreSQL Databases

```bash
docker-compose up -d
```

This will start:
- 5 PostgreSQL databases (one for each service)
- pgAdmin on http://localhost:5050 (admin@ecommerce.com / admin)

Database ports:
- user-db: 5432
- product-db: 5433
- order-db: 5434
- payment-db: 5435
- notification-db: 5436

## Step 2: Build All Services

```bash
./gradlew clean build
```

## Step 3: Run Services

### Option A: Run all services individually in separate terminals

```bash
# Terminal 1 - User Service
./gradlew :user-service:bootRun

# Terminal 2 - Product Service
./gradlew :product-service:bootRun

# Terminal 3 - Order Service
./gradlew :order-service:bootRun

# Terminal 4 - Payment Service
./gradlew :payment-service:bootRun

# Terminal 5 - Notification Service
./gradlew :notification-service:bootRun

# Terminal 6 - API Gateway
./gradlew :api-gateway:bootRun
```

### Option B: Run a single service for testing

```bash
./gradlew :user-service:bootRun
```

## Step 4: Test the Services

### Direct Service Access
```bash
# User Service health check
curl http://localhost:8081/api/users/health
```

### Through API Gateway
```bash
# User Service through gateway
curl http://localhost:8080/api/users/health
```

## Service Ports

- API Gateway: 8080
- User Service: 8081
- Product Service: 8082
- Order Service: 8083
- Payment Service: 8084
- Notification Service: 8085

## Stopping Services

### Stop databases
```bash
docker-compose down
```

### Stop databases and remove volumes (clean slate)
```bash
docker-compose down -v
```

## Next Steps

1. Implement authentication in User Service
2. Build Product catalog in Product Service
3. Implement order processing in Order Service
4. Add service-to-service communication
5. Implement proper error handling
6. Add integration tests
