# Security Architecture

## Overview

This document describes the authentication and authorization architecture for the e-commerce microservices.

## Authentication Flow

```
┌──────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Client  │────►│   API Gateway   │────►│ Downstream      │
│          │     │   (:8080)       │     │ Services        │
└──────────┘     └─────────────────┘     └─────────────────┘
     │                   │                       │
     │ 1. Login          │                       │
     ▼                   │                       │
┌──────────┐             │                       │
│  User    │◄────────────┘                       │
│  Service │  2. JWT Token                       │
└──────────┘                                     │
     │                                           │
     │ 3. Return JWT                             │
     ▼                                           │
┌──────────┐             ┌──────────────┐        │
│  Client  │────────────►│ API Gateway  │────────┘
│ (w/ JWT) │  4. Request │ - Validate   │  5. Forward with
└──────────┘             │ - Extract    │     X-User-* headers
                         │   user info  │
                         └──────────────┘
```

## Components

### API Gateway (Centralized Authentication)

**Location:** `api-gateway/src/main/java/com/ecommerce/apigateway/security/`

| File | Purpose |
|------|---------|
| `JwtUtil.java` | Token validation, claim extraction |
| `JwtAuthenticationFilter.java` | Global filter for all requests |

**Responsibilities:**
- Validate JWT signature and expiration
- Extract user info (userId, email, role)
- Add headers to downstream requests
- Block unauthorized requests

**Headers Propagated:**
```
X-User-Id: 123
X-User-Email: user@example.com
X-User-Role: CUSTOMER
```

### User Service (Token Generation)

**Location:** `user-service/src/main/java/com/ecommerce/userservice/`

| File | Purpose |
|------|---------|
| `security/JwtUtil.java` | Token generation for login |
| `service/AuthenticationService.java` | Register, login logic |
| `controller/AuthenticationController.java` | Auth endpoints |

**Endpoints:**
- `POST /api/auth/register` - Public
- `POST /api/auth/login` - Public  
- `GET /api/auth/me` - Protected

### Downstream Services (Trust Gateway)

**Product Service & Order Service:**
- No JWT validation code
- Trust Gateway headers
- Use `@RequestHeader` for authorization

```java
@PostMapping
public ApiResponse<ProductDTO> createProduct(
    @RequestHeader("X-User-Role") String role,
    @RequestBody CreateProductRequest request) {
    
    if (!role.equals("ADMIN") && !role.equals("SELLER")) {
        throw new AccessDeniedException("Only ADMIN/SELLER allowed");
    }
    // ...
}
```

## Authorization Rules

### Product Service

| Endpoint | Method | Public | CUSTOMER | SELLER | ADMIN |
|----------|--------|--------|----------|--------|-------|
| `/api/products` | GET | ✅ | ✅ | ✅ | ✅ |
| `/api/products/{id}` | GET | ✅ | ✅ | ✅ | ✅ |
| `/api/products` | POST | ❌ | ❌ | ✅ | ✅ |
| `/api/products/{id}` | PUT | ❌ | ❌ | ✅ | ✅ |
| `/api/products/{id}` | DELETE | ❌ | ❌ | ✅ | ✅ |

### Order Service

| Endpoint | Method | Public | CUSTOMER | ADMIN |
|----------|--------|--------|----------|-------|
| `/api/orders` | POST | ❌ | ✅ (own) | ✅ |
| `/api/orders/{id}` | GET | ❌ | ✅ (own) | ✅ |
| `/api/orders/user/{userId}` | GET | ❌ | ✅ (own) | ✅ |
| `/api/orders/{id}/status` | PATCH | ❌ | ❌ | ✅ |

## JWT Token Structure

```json
{
  "userId": 1,
  "role": "CUSTOMER",
  "sub": "user@example.com",
  "iat": 1704708000,
  "exp": 1704794400
}
```

- **Expiration:** 24 hours
- **Algorithm:** HS256
- **Secret:** 256-bit key (environment variable in production)

## Security Best Practices

### Production Checklist

- [ ] Use environment variables for JWT secret
- [ ] Block direct access to service ports (8081-8085)
- [ ] Enable HTTPS at Gateway
- [ ] Add rate limiting for auth endpoints
- [ ] Implement token refresh mechanism
- [ ] Add audit logging for auth events

### Network Security

```
Internet → Load Balancer → API Gateway (:8080)
                               ↓
                    Internal Network Only
                    ├── User Service (:8081)
                    ├── Product Service (:8082)
                    └── Order Service (:8083)
```

## Testing Authentication

### 1. Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123",...}'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"pass123"}'
```

### 3. Access Protected Endpoint
```bash
curl http://localhost:8080/api/orders \
  -H "Authorization: Bearer <token>"
```

## Troubleshooting

| Issue | Cause | Solution |
|-------|-------|----------|
| 401 Unauthorized | Missing/invalid token | Check Authorization header |
| 403 Forbidden | Insufficient role | Verify user role permissions |
| Token expired | JWT expiration | Login again for new token |
