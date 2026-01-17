#!/bin/bash

# E-Commerce Microservices - Startup Script

echo "========================================="
echo "  E-Commerce Microservices Startup"
echo "========================================="
echo ""

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Step 1: Check prerequisites
echo "Step 1: Checking prerequisites..."
echo ""

# Check Java
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
    if [ "$JAVA_VERSION" -ge 21 ]; then
        echo -e "${GREEN}✓${NC} Java $JAVA_VERSION found"
    else
        echo -e "${RED}✗${NC} Java 21 or higher required. Current: $JAVA_VERSION"
        exit 1
    fi
else
    echo -e "${RED}✗${NC} Java not found"
    exit 1
fi

# Check Docker
if command -v docker &> /dev/null; then
    echo -e "${GREEN}✓${NC} Docker found"
else
    echo -e "${RED}✗${NC} Docker not found"
    exit 1
fi

echo ""

# Step 2: Stop conflicting processes
echo "Step 2: Checking for port conflicts..."
echo ""

PORTS_TO_CHECK=("5432" "5433" "5434" "5435" "5436" "8081" "8082" "8083" "9092" "2181")
CONFLICTS=()

for PORT in "${PORTS_TO_CHECK[@]}"; do
    if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null 2>&1; then
        PID=$(lsof -Pi :$PORT -sTCP:LISTEN -t)
        PROCESS=$(ps -p $PID -o comm=)
        CONFLICTS+=("Port $PORT is in use by $PROCESS (PID: $PID)")
    fi
done

if [ ${#CONFLICTS[@]} -gt 0 ]; then
    echo -e "${YELLOW}Warning: Port conflicts detected:${NC}"
    for CONFLICT in "${CONFLICTS[@]}"; do
        echo "  - $CONFLICT"
    done
    echo ""
    echo "Do you want to kill these processes? (y/n)"
    read -p "> " KILL_CHOICE
    
    if [ "$KILL_CHOICE" = "y" ]; then
        for PORT in "${PORTS_TO_CHECK[@]}"; do
            if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null 2>&1; then
                PID=$(lsof -Pi :$PORT -sTCP:LISTEN -t)
                echo "Killing process on port $PORT (PID: $PID)"
                kill -9 $PID 2>/dev/null || true
            fi
        done
        sleep 2
    else
        echo -e "${RED}Cannot continue with port conflicts. Please resolve manually.${NC}"
        exit 1
    fi
fi

echo -e "${GREEN}✓${NC} No port conflicts"
echo ""

# Step 3: Start Docker Compose
echo "Step 3: Starting Docker infrastructure..."
echo ""

docker compose down -v 2>&1 | grep -v "WARN"
sleep 2

echo "Starting containers..."
docker compose up -d 2>&1 | grep -v "WARN"

echo "Waiting for services to be ready..."
sleep 10

# Check Docker status
docker compose ps

echo ""
echo -e "${GREEN}✓${NC} Docker infrastructure started"
echo ""

# Step 4: Build services
echo "Step 4: Building services..."
echo ""

./gradlew clean build -x test

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓${NC} Build successful"
else
    echo -e "${RED}✗${NC} Build failed"
    exit 1
fi

echo ""

# Step 5: Instructions for starting services
echo "========================================="
echo "  Services Ready to Start!"
echo "========================================="
echo ""
echo "Open 3 separate terminals and run:"
echo ""
echo -e "${YELLOW}Terminal 1 - User Service:${NC}"
echo "  cd /home/sotatek/Projects/ecommerce"
echo "  ./gradlew :user-service:bootRun"
echo ""
echo -e "${YELLOW}Terminal 2 - Product Service:${NC}"
echo "  cd /home/sotatek/Projects/ecommerce"
echo "  ./gradlew :product-service:bootRun"
echo ""
echo -e "${YELLOW}Terminal 3 - Order Service:${NC}"
echo "  cd /home/sotatek/Projects/ecommerce"
echo "  ./gradlew :order-service:bootRun"
echo ""
echo "========================================="
echo ""
echo "Then follow the hands-on practice guide:"
echo "  ${GREEN}hands-on-practice-guide.md${NC}"
echo ""
echo "Kafka UI: http://localhost:8090"
echo "pgAdmin: http://localhost:5050"
echo ""
echo "========================================="
