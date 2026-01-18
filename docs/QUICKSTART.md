# Hướng Dẫn Chạy Project - Quick Start Guide

## 📋 Yêu Cầu Hệ Thống (Prerequisites)

| Requirement | Version | Kiểm tra |
|-------------|---------|----------|
| Java JDK | 21+ | `java -version` |
| Docker | Latest | `docker --version` |
| Docker Compose | Latest | `docker compose version` |
| Gradle | 8.5+ (hoặc dùng ./gradlew) | `./gradlew --version` |

## 🚀 Chạy Nhanh (TL;DR)

```bash
# 1. Start infrastructure (databases + kafka)
docker compose up -d

# 2. Build project
./gradlew clean build -x test

# 3. Run services (mở 4 terminal khác nhau)
./gradlew :user-service:bootRun      # Terminal 1
./gradlew :product-service:bootRun   # Terminal 2
./gradlew :order-service:bootRun     # Terminal 3
./gradlew :api-gateway:bootRun       # Terminal 4
```

---

## 📦 Bước 1: Khởi Động Infrastructure

### Start Docker Containers

```bash
cd /home/sotatek/Projects/ecommerce
docker compose up -d
```

### Kiểm tra containers đang chạy

```bash
docker compose ps
```

### Các services được khởi động:

| Container | Port | Mô tả |
|-----------|------|-------|
| `user-db` | 5432 | PostgreSQL cho User Service |
| `product-db` | 5433 | PostgreSQL cho Product Service |
| `order-db` | 5434 | PostgreSQL cho Order Service |
| `payment-db` | 5435 | PostgreSQL cho Payment Service |
| `notification-db` | 5436 | PostgreSQL cho Notification Service |
| `kafka` | 9092 | Message Broker |
| `zookeeper` | 2181 | Kafka Coordinator |
| `kafka-ui` | 8090 | Kafka UI Management |
| `pgadmin` | 5050 | Database Admin UI |

### Truy cập các UI Tools:

- **pgAdmin**: http://localhost:5050
  - Email: `admin@ecommerce.com`
  - Password: `admin`
- **Kafka UI**: http://localhost:8090

---

## 🔨 Bước 2: Build Project

```bash
# Build tất cả services (bỏ qua test để nhanh hơn)
./gradlew clean build -x test
```

### Hoặc build từng service:

```bash
./gradlew :common:build
./gradlew :user-service:build
./gradlew :product-service:build
./gradlew :order-service:build
./gradlew :api-gateway:build
```

---

## ▶️ Bước 3: Chạy Các Services

### Option A: Chạy từng service trong terminal riêng (Khuyến nghị)

**Terminal 1 - User Service (Port 8081):**
```bash
./gradlew :user-service:bootRun
```

**Terminal 2 - Product Service (Port 8082):**
```bash
./gradlew :product-service:bootRun
```

**Terminal 3 - Order Service (Port 8083):**
```bash
./gradlew :order-service:bootRun
```

**Terminal 4 - API Gateway (Port 8080):**
```bash
./gradlew :api-gateway:bootRun
```

### Option B: Sử dụng script tự động

```bash
./start-system.sh
```

---

## 🔍 Bước 4: Kiểm Tra Services

### Health Check từng service:

```bash
# User Service
curl http://localhost:8081/api/users/health

# Product Service
curl http://localhost:8082/api/products

# Order Service (cần authentication)
curl http://localhost:8083/api/orders
```

### Kiểm tra qua API Gateway:

```bash
curl http://localhost:8080/api/users/health
```

---

## 🛑 Dừng Services

### Dừng một service:
Nhấn `Ctrl+C` trong terminal đang chạy service đó.

### Dừng Docker containers:
```bash
docker compose down
```

### Dừng containers và xóa volumes (clean):
```bash
docker compose down -v
```

---

## 📊 Bảng Ports Tổng Hợp

| Service | Port | Endpoint Base |
|---------|------|---------------|
| API Gateway | 8080 | http://localhost:8080 |
| User Service | 8081 | http://localhost:8081/api/users |
| Product Service | 8082 | http://localhost:8082/api/products |
| Order Service | 8083 | http://localhost:8083/api/orders |
| Payment Service | 8084 | http://localhost:8084/api/payments |
| Notification Service | 8085 | http://localhost:8085/api/notifications |

---

## ⚠️ Troubleshooting

### Port đã được sử dụng:
```bash
# Tìm process đang dùng port
lsof -i :8081

# Kill process
kill -9 <PID>
```

### Database không connect được:
```bash
# Kiểm tra docker containers
docker compose ps

# Xem logs của container
docker compose logs user-db
```

### Build failed:
```bash
# Clean và build lại
./gradlew clean build --refresh-dependencies
```

---

## 📚 Xem Tiếp

- [TEST_CASES.md](./TEST_CASES.md) - Các test case để thử
- [ARCHITECTURE.md](./ARCHITECTURE.md) - Kiến trúc hệ thống
- [SECURITY.md](./SECURITY.md) - Bảo mật và authentication
