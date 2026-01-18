# Test Cases - E-Commerce Microservices

Tài liệu này mô tả các test case có thể thử để kiểm tra chức năng của hệ thống.

---

## 🔐 1. Authentication & User Management

### 1.1 Đăng ký tài khoản mới (Register)

**Endpoint:** `POST http://localhost:8080/api/auth/register`

**Test Case: Đăng ký ADMIN**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "admin123",
    "firstName": "Admin",
    "lastName": "User",
    "phoneNumber": "0901234567",
    "role": "ADMIN"
  }'
```

**Test Case: Đăng ký SELLER**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "seller@test.com",
    "password": "seller123",
    "firstName": "Seller",
    "lastName": "User",
    "phoneNumber": "0902345678",
    "role": "SELLER"
  }'
```

**Test Case: Đăng ký CUSTOMER**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@test.com",
    "password": "customer123",
    "firstName": "Customer",
    "lastName": "User",
    "phoneNumber": "0903456789",
    "role": "CUSTOMER"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 1,
    "email": "admin@test.com",
    "firstName": "Admin",
    "lastName": "User",
    "phoneNumber": "0901234567",
    "role": "ADMIN"
  }
}
```

---

### 1.2 Đăng nhập (Login)

**Endpoint:** `POST http://localhost:8080/api/auth/login`

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@test.com",
    "password": "admin123"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400
  }
}
```

> ⚠️ **Quan trọng:** Lưu lại `token` để sử dụng cho các request tiếp theo.

---

### 1.3 Lấy thông tin user hiện tại

**Endpoint:** `GET http://localhost:8080/api/auth/me`

```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <YOUR_TOKEN>"
```

---

### 1.4 Validation Test Cases

**Test: Email không hợp lệ**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "invalid-email",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "role": "CUSTOMER"
  }'
```

**Test: Thiếu password**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@test.com",
    "firstName": "Test",
    "lastName": "User",
    "role": "CUSTOMER"
  }'
```

**Test: Đăng ký email đã tồn tại**
```bash
# Chạy 2 lần với cùng email để test duplicate
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "duplicate@test.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User",
    "role": "CUSTOMER"
  }'
```

---

## 📦 2. Product Management

### 2.1 Tạo sản phẩm (Chỉ ADMIN/SELLER)

**Endpoint:** `POST http://localhost:8080/api/products`

> ⚠️ Cần đăng nhập với tài khoản ADMIN hoặc SELLER

**Test Case: Tạo sản phẩm**
```bash
# Đăng nhập với ADMIN trước
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@test.com", "password": "admin123"}' | jq -r '.data.token')

# Tạo sản phẩm
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "iPhone 15 Pro",
    "description": "Latest Apple smartphone",
    "price": 29990000,
    "stock": 100,
    "category": "Electronics"
  }'
```

**Tạo nhiều sản phẩm để test:**
```bash
# Sản phẩm 2
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Samsung Galaxy S24",
    "description": "Samsung flagship phone",
    "price": 24990000,
    "stock": 50,
    "category": "Electronics"
  }'

# Sản phẩm 3
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "MacBook Pro M3",
    "description": "Apple laptop with M3 chip",
    "price": 49990000,
    "stock": 30,
    "category": "Computers"
  }'
```

---

### 2.2 Lấy danh sách sản phẩm (Public)

**Endpoint:** `GET http://localhost:8080/api/products`

```bash
curl -X GET http://localhost:8080/api/products
```

---

### 2.3 Lấy chi tiết sản phẩm (Public)

**Endpoint:** `GET http://localhost:8080/api/products/{id}`

```bash
curl -X GET http://localhost:8080/api/products/1
```

---

### 2.4 Kiểm tra stock

**Endpoint:** `GET http://localhost:8080/api/products/{id}/check-stock?quantity=X`

```bash
# Kiểm tra còn đủ 5 sản phẩm không
curl -X GET "http://localhost:8080/api/products/1/check-stock?quantity=5"

# Kiểm tra với số lượng lớn hơn stock
curl -X GET "http://localhost:8080/api/products/1/check-stock?quantity=999"
```

---

### 2.5 Authorization Test Cases

**Test: CUSTOMER không thể tạo sản phẩm**
```bash
# Đăng nhập với CUSTOMER
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@test.com", "password": "customer123"}' | jq -r '.data.token')

# Thử tạo sản phẩm -> Expected: 403 Forbidden
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Test Product",
    "price": 100000,
    "stock": 10
  }'
```

---

## 🛒 3. Order Management

### 3.1 Tạo đơn hàng

**Endpoint:** `POST http://localhost:8080/api/orders`

```bash
# Đăng nhập với CUSTOMER
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@test.com", "password": "customer123"}' | jq -r '.data.token')

# Tạo đơn hàng (giả sử user ID = 3, product ID = 1)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "userId": 3,
    "items": [
      {
        "productId": 1,
        "quantity": 2
      },
      {
        "productId": 2,
        "quantity": 1
      }
    ]
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Order created successfully",
  "data": {
    "id": 1,
    "userId": 3,
    "status": "PENDING",
    "items": [...],
    "totalAmount": 84970000.00,
    "createdAt": "2026-01-18T13:35:00"
  }
}
```

---

### 3.2 Lấy chi tiết đơn hàng

**Endpoint:** `GET http://localhost:8080/api/orders/{id}`

```bash
curl -X GET http://localhost:8080/api/orders/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

### 3.3 Lấy danh sách đơn hàng của user

**Endpoint:** `GET http://localhost:8080/api/orders/user/{userId}`

```bash
curl -X GET http://localhost:8080/api/orders/user/3 \
  -H "Authorization: Bearer $TOKEN"
```

---

### 3.4 Cập nhật trạng thái đơn hàng (Chỉ ADMIN)

**Endpoint:** `PATCH http://localhost:8080/api/orders/{id}/status?status=X`

**Order Status Values:** `PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`

```bash
# Đăng nhập với ADMIN
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@test.com", "password": "admin123"}' | jq -r '.data.token')

# Cập nhật trạng thái
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=CONFIRMED" \
  -H "Authorization: Bearer $TOKEN"
```

---

### 3.5 Authorization Test Cases

**Test: User không thể xem đơn hàng của người khác**
```bash
# Đăng nhập với customer@test.com (user ID 3)
# Thử xem đơn hàng của user ID 1 -> Expected: 403 Forbidden
curl -X GET http://localhost:8080/api/orders/user/1 \
  -H "Authorization: Bearer $TOKEN"
```

**Test: CUSTOMER không thể cập nhật status**
```bash
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=SHIPPED" \
  -H "Authorization: Bearer $TOKEN"
# Expected: 403 Forbidden
```

---

## ⚡ 4. Integration Test Scenarios

### 4.1 Full Order Flow

**Scenario:** Tạo user → Login → Tạo product → Tạo order → Xác nhận order

```bash
# 1. Tạo ADMIN user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo-admin@test.com",
    "password": "demo123",
    "firstName": "Demo",
    "lastName": "Admin",
    "role": "ADMIN"
  }'

# 2. Login ADMIN và lấy token
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "demo-admin@test.com", "password": "demo123"}' | jq -r '.data.token')

# 3. Tạo sản phẩm
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "name": "Test Product",
    "price": 500000,
    "stock": 10,
    "category": "Test"
  }'

# 4. Tạo CUSTOMER user
CUSTOMER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo-customer@test.com",
    "password": "demo123",
    "firstName": "Demo",
    "lastName": "Customer",
    "role": "CUSTOMER"
  }')
CUSTOMER_ID=$(echo $CUSTOMER_RESPONSE | jq -r '.data.id')

# 5. Login CUSTOMER
CUSTOMER_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "demo-customer@test.com", "password": "demo123"}' | jq -r '.data.token')

# 6. Tạo đơn hàng
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" \
  -d "{
    \"userId\": $CUSTOMER_ID,
    \"items\": [
      {
        \"productId\": 1,
        \"quantity\": 2
      }
    ]
  }"

# 7. ADMIN xác nhận đơn hàng
curl -X PATCH "http://localhost:8080/api/orders/1/status?status=CONFIRMED" \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

---

### 4.2 Stock Validation Test

**Scenario:** Đặt hàng với số lượng vượt quá stock

```bash
# Tạo sản phẩm với stock = 5
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "name": "Limited Product",
    "price": 100000,
    "stock": 5,
    "category": "Limited"
  }'

# Đặt hàng với quantity = 10 -> Expected: Error insufficient stock
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" \
  -d "{
    \"userId\": $CUSTOMER_ID,
    \"items\": [
      {
        \"productId\": 2,
        \"quantity\": 10
      }
    ]
  }"
```

---

## 📝 5. Error Test Cases

### 5.1 Resource Not Found

```bash
# User không tồn tại
curl -X GET http://localhost:8080/api/users/9999

# Product không tồn tại
curl -X GET http://localhost:8080/api/products/9999

# Order không tồn tại
curl -X GET http://localhost:8080/api/orders/9999 \
  -H "Authorization: Bearer $TOKEN"
```

### 5.2 Invalid Request Body

```bash
# Price âm
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{
    "name": "Invalid Product",
    "price": -100,
    "stock": 10
  }'

# Quantity = 0
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $CUSTOMER_TOKEN" \
  -d "{
    \"userId\": $CUSTOMER_ID,
    \"items\": [
      {
        \"productId\": 1,
        \"quantity\": 0
      }
    ]
  }"
```

### 5.3 Unauthorized Access

```bash
# Không có token
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test",
    "price": 100,
    "stock": 10
  }'

# Token không hợp lệ
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer invalid_token_here"
```

---

## 🎯 6. Quick Test Script

Lưu script sau vào file `test-all.sh`:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

echo "=== Starting E-Commerce API Tests ==="

# Test 1: Health check
echo -e "\n[1] Health Check User Service..."
curl -s "$BASE_URL/api/users/health" | jq .

# Test 2: Register Admin
echo -e "\n[2] Registering Admin User..."
curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testadmin@test.com",
    "password": "test123",
    "firstName": "Test",
    "lastName": "Admin",
    "role": "ADMIN"
  }' | jq .

# Test 3: Login
echo -e "\n[3] Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email": "testadmin@test.com", "password": "test123"}')
TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.data.token')
echo "Token: ${TOKEN:0:50}..."

# Test 4: Create Product
echo -e "\n[4] Creating Product..."
curl -s -X POST "$BASE_URL/api/products" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Test Product",
    "description": "Test description",
    "price": 100000,
    "stock": 10,
    "category": "Test"
  }' | jq .

# Test 5: Get Products
echo -e "\n[5] Getting All Products..."
curl -s "$BASE_URL/api/products" | jq .

echo -e "\n=== Tests Completed ==="
```

Chạy script:
```bash
chmod +x test-all.sh
./test-all.sh
```

---

## 📊 Test Result Summary Table

| Test Case | Expected Result | Status |
|-----------|-----------------|--------|
| Register user | 201 Created | ⬜ |
| Login | 200 OK + Token | ⬜ |
| Create product (ADMIN) | 201 Created | ⬜ |
| Create product (CUSTOMER) | 403 Forbidden | ⬜ |
| Get all products | 200 OK | ⬜ |
| Create order | 201 Created | ⬜ |
| Insufficient stock order | 400 Bad Request | ⬜ |
| Update order status (ADMIN) | 200 OK | ⬜ |
| Update order status (CUSTOMER) | 403 Forbidden | ⬜ |
| View other user's order | 403 Forbidden | ⬜ |

---

> ⚠️ **Lưu ý:** Cần chạy project trước khi test. Xem [QUICKSTART.md](./QUICKSTART.md) để biết cách chạy.
