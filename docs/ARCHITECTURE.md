# E-Commerce Microservices Architecture

## Overview

This document describes the architecture of the e-commerce microservices learning project.

## System Architecture Diagram

```mermaid
graph TB
    subgraph "Clients"
        WEB[Web Browser]
        MOBILE[Mobile App]
        API_CLIENT[API Client]
    end

    subgraph "API Gateway Layer"
        GATEWAY[API Gateway<br/>Port: 8080]
    end

    subgraph "Microservices"
        USER[User Service<br/>Port: 8081]
        PRODUCT[Product Service<br/>Port: 8082]
        ORDER[Order Service<br/>Port: 8083]
        PAYMENT[Payment Service<br/>Port: 8084]
        NOTIFICATION[Notification Service<br/>Port: 8085]
    end

    subgraph "Database Layer"
        USER_DB[(user_db<br/>Port: 5432)]
        PRODUCT_DB[(product_db<br/>Port: 5433)]
        ORDER_DB[(order_db<br/>Port: 5434)]
        PAYMENT_DB[(payment_db<br/>Port: 5435)]
        NOTIFICATION_DB[(notification_db<br/>Port: 5436)]
    end

    WEB --> GATEWAY
    MOBILE --> GATEWAY
    API_CLIENT --> GATEWAY

    GATEWAY --> USER
    GATEWAY --> PRODUCT
    GATEWAY --> ORDER
    GATEWAY --> PAYMENT
    GATEWAY --> NOTIFICATION

    USER --> USER_DB
    PRODUCT --> PRODUCT_DB
    ORDER --> ORDER_DB
    PAYMENT --> PAYMENT_DB
    NOTIFICATION --> NOTIFICATION_DB

    %% Service-to-Service Communication
    ORDER -.->|Validate User| USER
    ORDER -.->|Check Inventory| PRODUCT
    ORDER -.->|Process Payment| PAYMENT
    PAYMENT -.->|Send Confirmation| NOTIFICATION
```

## Architecture Principles

### 1. Microservices Architecture
- Each service is independently deployable
- Each service owns its own database (database per service pattern)
- Services communicate via REST APIs
- API Gateway provides single entry point

### 2. Technology Stack
- **Language**: Java 21
- **Framework**: Spring Boot 3.2.1
- **Build Tool**: Gradle 8.5 (multi-module)
- **Database**: PostgreSQL 16
- **Containerization**: Docker & Docker Compose
- **API Gateway**: Spring Cloud Gateway

## Services Overview

### Service Communication Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant U as User Service
    participant P as Product Service
    participant O as Order Service
    participant PM as Payment Service
    participant N as Notification Service

    C->>G: POST /api/orders
    G->>O: Forward Request
    O->>U: Validate User Token
    U-->>O: User Valid
    O->>P: Check Product Inventory
    P-->>O: Inventory Available
    O->>PM: Process Payment
    PM-->>O: Payment Success
    PM->>N: Send Notification
    N-->>PM: Notification Sent
    O-->>G: Order Created
    G-->>C: Response
```

### 1. User Service (Port 8081)
**Responsibilities:**
- User registration and authentication
- User profile management
- Role-based access control (CUSTOMER, ADMIN, SELLER)
- JWT token generation and validation

**Database:** `user_db` (PostgreSQL on port 5432)

**Key Entities:**
- User (id, email, password, firstName, lastName, phoneNumber, role, active, timestamps)

**Technologies:**
- Spring Security
- JWT (io.jsonwebtoken)
- Spring Data JPA

### 2. Product Service (Port 8082)
**Responsibilities:**
- Product catalog management
- Category management
- Inventory tracking
- Product search and filtering

**Database:** `product_db` (PostgreSQL on port 5433)

**Key Entities (to be implemented):**
- Product
- Category
- Inventory

### 3. Order Service (Port 8083)
**Responsibilities:**
- Shopping cart management
- Order creation and processing
- Order history
- Order status tracking

**Database:** `order_db` (PostgreSQL on port 5434)

**Key Entities (to be implemented):**
- Order
- OrderItem
- Cart

**Dependencies:**
- Calls User Service to validate users
- Calls Product Service to check inventory
- Calls Payment Service to process payments

### 4. Payment Service (Port 8084)
**Responsibilities:**
- Payment processing (mock implementation)
- Payment status tracking
- Transaction history

**Database:** `payment_db` (PostgreSQL on port 5435)

**Key Entities (to be implemented):**
- Payment
- Transaction

### 5. Notification Service (Port 8085)
**Responsibilities:**
- Email notifications (mock)
- SMS notifications (mock)
- Order confirmation emails
- Payment confirmation emails

**Database:** `notification_db` (PostgreSQL on port 5436)

**Key Entities (to be implemented):**
- Notification
- NotificationTemplate

### 6. API Gateway (Port 8080)
**Responsibilities:**
- Single entry point for all client requests
- Request routing to appropriate services
- (Future) Authentication/Authorization
- (Future) Rate limiting
- (Future) Request/Response logging

**Technology:**
- Spring Cloud Gateway (WebFlux-based)

**Routes:**
- `/api/users/**` → User Service (8081)
- `/api/products/**` → Product Service (8082)
- `/api/orders/**` → Order Service (8083)
- `/api/payments/**` → Payment Service (8084)
- `/api/notifications/**` → Notification Service (8085)

### 7. Common Module
**Purpose:**
- Shared utilities and DTOs
- Common exception classes
- Reduces code duplication

**Key Components:**
- `ApiResponse<T>` - Standard response wrapper
- `BusinessException` - Base business exception
- `ResourceNotFoundException` - 404 exception

## Database Architecture

### Database Per Service Pattern

```mermaid
graph LR
    subgraph "Database Per Service Pattern"
        subgraph "User Service Boundary"
            US[User Service]
            UDB[(user_db<br/>Port: 5432)]
            US --> UDB
        end
        
        subgraph "Product Service Boundary"
            PS[Product Service]
            PDB[(product_db<br/>Port: 5433)]
            PS --> PDB
        end
        
        subgraph "Order Service Boundary"
            OS[Order Service]
            ODB[(order_db<br/>Port: 5434)]
            OS --> ODB
        end
        
        subgraph "Payment Service Boundary"
            PMS[Payment Service]
            PMDB[(payment_db<br/>Port: 5435)]
            PMS --> PMDB
        end
        
        subgraph "Notification Service Boundary"
            NS[Notification Service]
            NDB[(notification_db<br/>Port: 5436)]
            NS --> NDB
        end
    end

    style UDB fill:#e1f5fe
    style PDB fill:#e8f5e9
    style ODB fill:#fff3e0
    style PMDB fill:#fce4ec
    style NDB fill:#f3e5f5
```

Each microservice has its own PostgreSQL database to ensure:
- **Loose coupling**: Services don't share database schemas
- **Independent scaling**: Each database can be scaled independently
- **Technology flexibility**: Each service can use different database technologies if needed
- **Fault isolation**: Database issues in one service don't affect others

### Database Ports
- user_db: 5432
- product_db: 5433
- order_db: 5434
- payment_db: 5435
- notification_db: 5436

### Database Management
- **pgAdmin** available on port 5050 for database administration
- Credentials: admin@ecommerce.com / admin

## Communication Patterns

### Synchronous Communication (Current)

```mermaid
graph LR
    A[Service A] -->|HTTP REST| B[Service B]
    B -->|HTTP Response| A
    
    style A fill:#bbdefb
    style B fill:#c8e6c9
```

- REST APIs over HTTP
- Services call each other directly
- Simple request/response pattern

### Future Enhancements

```mermaid
graph TB
    subgraph "Future Architecture"
        GW[API Gateway]
        
        subgraph "Service Discovery"
            EUREKA[Eureka Server]
        end
        
        subgraph "Message Broker"
            KAFKA[Apache Kafka]
        end
        
        subgraph "Distributed Tracing"
            ZIPKIN[Zipkin]
        end
        
        subgraph "Configuration"
            CONFIG[Config Server]
        end
        
        S1[Service 1]
        S2[Service 2]
        S3[Service 3]
    end

    GW --> S1
    GW --> S2
    GW --> S3
    
    S1 -.->|Register| EUREKA
    S2 -.->|Register| EUREKA
    S3 -.->|Register| EUREKA
    
    S1 -->|Publish| KAFKA
    KAFKA -->|Subscribe| S2
    KAFKA -->|Subscribe| S3
    
    S1 -.->|Trace| ZIPKIN
    S2 -.->|Trace| ZIPKIN
    
    CONFIG -.->|Config| S1
    CONFIG -.->|Config| S2
    CONFIG -.->|Config| S3
```

- **Asynchronous Communication**: Message queues (RabbitMQ/Kafka)
- **Service Discovery**: Eureka or Consul
- **Circuit Breaker**: Resilience4j
- **Distributed Tracing**: Zipkin/Jaeger
- **Centralized Configuration**: Spring Cloud Config

## Project Structure

```mermaid
graph TB
    subgraph "Project Modules"
        ROOT[ecommerce-microservices]
        
        COMMON[common<br/>Shared Library]
        GATEWAY[api-gateway<br/>API Gateway]
        USER[user-service<br/>User Management]
        PRODUCT[product-service<br/>Product Catalog]
        ORDER[order-service<br/>Order Processing]
        PAYMENT[payment-service<br/>Payment Processing]
        NOTIFICATION[notification-service<br/>Notifications]
    end

    ROOT --> COMMON
    ROOT --> GATEWAY
    ROOT --> USER
    ROOT --> PRODUCT
    ROOT --> ORDER
    ROOT --> PAYMENT
    ROOT --> NOTIFICATION

    GATEWAY -.->|depends| COMMON
    USER -.->|depends| COMMON
    PRODUCT -.->|depends| COMMON
    ORDER -.->|depends| COMMON
    PAYMENT -.->|depends| COMMON
    NOTIFICATION -.->|depends| COMMON

    style ROOT fill:#ffecb3
    style COMMON fill:#e1bee7
    style GATEWAY fill:#b3e5fc
```

```
ecommerce-microservices/
├── common/                          # Shared library module
│   └── src/main/java/com/ecommerce/common/
│       ├── dto/                     # Shared DTOs
│       └── exception/               # Shared exceptions
│
├── api-gateway/                     # API Gateway service
│   └── src/main/
│       ├── java/com/ecommerce/apigateway/
│       └── resources/
│           └── application.yml      # Gateway routes config
│
├── user-service/                    # User management service
│   └── src/main/
│       ├── java/com/ecommerce/userservice/
│       │   ├── controller/
│       │   ├── service/
│       │   ├── repository/
│       │   ├── entity/
│       │   └── dto/
│       └── resources/
│           └── application.yml
│
├── product-service/                 # Product catalog service
├── order-service/                   # Order processing service
├── payment-service/                 # Payment processing service
├── notification-service/            # Notification service
│
├── docker-compose.yml               # Infrastructure setup
├── build.gradle                     # Root build config
├── settings.gradle                  # Multi-module settings
└── README.md
```

## Development Workflow

### 1. Local Development
1. Start databases: `docker-compose up -d`
2. Build project: `./gradlew clean build`
3. Run service: `./gradlew :service-name:bootRun`

### 2. Testing
- Unit tests: `./gradlew test`
- Integration tests: (to be implemented)
- API tests: Use Postman/curl

### 3. Code Organization

```mermaid
graph TB
    subgraph "Clean Architecture Layers"
        CTRL[Controller Layer<br/>REST Endpoints]
        SVC[Service Layer<br/>Business Logic]
        REPO[Repository Layer<br/>Data Access]
        
        DTO[DTO<br/>Data Transfer Objects]
        ENTITY[Entity<br/>JPA Entities]
    end

    CTRL --> SVC
    SVC --> REPO
    REPO --> ENTITY
    
    CTRL -.->|uses| DTO
    SVC -.->|uses| DTO
    
    style CTRL fill:#bbdefb
    style SVC fill:#c8e6c9
    style REPO fill:#fff9c4
    style DTO fill:#f5f5f5
    style ENTITY fill:#ffe0b2
```

## Security Architecture

### Current Implementation

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant U as User Service
    participant S as Protected Service

    C->>G: POST /api/auth/login
    G->>U: Forward Login Request
    U-->>G: JWT Token
    G-->>C: JWT Token
    
    C->>G: Request with JWT Token
    G->>S: Forward Request + Token
    S->>S: Validate JWT
    S-->>G: Response
    G-->>C: Response
```

- User Service uses Spring Security
- JWT-based authentication
- Password encryption (to be implemented)

### Future Enhancements
- OAuth2/OIDC integration
- API key authentication for service-to-service
- Rate limiting
- CORS configuration
- HTTPS/TLS

## Scalability Considerations

### Horizontal Scaling

```mermaid
graph TB
    LB[Load Balancer]
    
    subgraph "User Service Instances"
        US1[User Service 1]
        US2[User Service 2]
        US3[User Service 3]
    end
    
    subgraph "Database"
        MASTER[(Master DB)]
        REPLICA1[(Replica 1)]
        REPLICA2[(Replica 2)]
    end
    
    subgraph "Cache"
        REDIS[(Redis Cache)]
    end

    LB --> US1
    LB --> US2
    LB --> US3
    
    US1 --> MASTER
    US2 --> MASTER
    US3 --> MASTER
    
    MASTER --> REPLICA1
    MASTER --> REPLICA2
    
    US1 --> REDIS
    US2 --> REDIS
    US3 --> REDIS
```

- Each service can be scaled independently
- Stateless services (JWT tokens)
- Database connection pooling

### Future Enhancements
- Load balancing
- Caching (Redis)
- Database read replicas
- CDN for static assets

## Monitoring & Observability

### Current
- Spring Boot Actuator endpoints
- Application logs

### Future

```mermaid
graph TB
    subgraph "Observability Stack"
        subgraph "Logging"
            ELASTIC[Elasticsearch]
            LOGSTASH[Logstash]
            KIBANA[Kibana]
        end
        
        subgraph "Metrics"
            PROM[Prometheus]
            GRAFANA[Grafana]
        end
        
        subgraph "Tracing"
            ZIPKIN[Zipkin]
        end
    end
    
    subgraph "Services"
        S1[Service 1]
        S2[Service 2]
        S3[Service 3]
    end

    S1 -->|Logs| LOGSTASH
    S2 -->|Logs| LOGSTASH
    S3 -->|Logs| LOGSTASH
    LOGSTASH --> ELASTIC
    ELASTIC --> KIBANA
    
    S1 -->|Metrics| PROM
    S2 -->|Metrics| PROM
    S3 -->|Metrics| PROM
    PROM --> GRAFANA
    
    S1 -->|Traces| ZIPKIN
    S2 -->|Traces| ZIPKIN
    S3 -->|Traces| ZIPKIN
```

- Centralized logging (ELK stack)
- Metrics (Prometheus + Grafana)
- Distributed tracing (Zipkin)
- Health checks and readiness probes

## Learning Path

### Phase 1: Foundation (Current)
✅ Multi-module Gradle setup
✅ User Service with basic entity
✅ PostgreSQL databases
✅ API Gateway routing
✅ Common module for shared code

### Phase 2: Core Features
- [ ] User authentication & JWT
- [ ] Product catalog
- [ ] Order processing
- [ ] Service-to-service communication

### Phase 3: Advanced Features
- [ ] Payment integration (mock)
- [ ] Notification system
- [ ] Error handling & validation
- [ ] Integration tests

### Phase 4: Production Readiness
- [ ] Logging & monitoring
- [ ] Docker images for services
- [ ] CI/CD pipeline
- [ ] API documentation (Swagger)

## Best Practices

1. **API Design**
   - RESTful conventions
   - Consistent response format (ApiResponse)
   - Proper HTTP status codes
   - API versioning

2. **Error Handling**
   - Custom exception hierarchy
   - Global exception handler
   - Meaningful error messages

3. **Database**
   - Use migrations (Flyway/Liquibase)
   - Proper indexing
   - Connection pooling
   - Transaction management

4. **Code Quality**
   - Lombok to reduce boilerplate
   - Consistent naming conventions
   - Comprehensive logging
   - Unit and integration tests

## Conclusion

This architecture provides a solid foundation for learning microservices development with Spring Boot. The modular structure allows for incremental development and experimentation with different patterns and technologies.
