#!/bin/bash

# Kill existing Java processes (rough cleanup)
echo "Stopping existing Java processes..."
pkill -f "flight-archive-service"
pkill -f "flight-service"
pkill -f "reference-manager"
sleep 2

# Check Docker Status
echo "Checking Docker status..."
if ! docker info > /dev/null 2>&1; then
    echo "Docker is NOT running! Please start Docker Desktop."
    exit 1
fi

# Check Critical Containers
REQUIRED_CONTAINERS=("mysqlRM" "mysqlFS" "postgres" "redis")
for CONTAINER in "${REQUIRED_CONTAINERS[@]}"; do
    if ! docker ps --format '{{.Names}}' | grep -q "^${CONTAINER}$"; then
        echo "Error: Container $CONTAINER is not running. Please start it first."
        exit 1
    fi
done

# Build all modules
echo "Building all modules..."
# Assuming we are in project root
cd backend
# Running from root of backend
# But wait, there is no parent pom in backend/. Each is separate.
# So build individually.

echo "Building Reference Manager..."
cd reference-manager
./mvnw clean package -DskipTests > build.log 2>&1
if [ $? -ne 0 ]; then echo "Build failed for Reference Manager"; exit 1; fi
cd ..

echo "Building Flight Service..."
cd flight-service
./mvnw clean package -DskipTests > build.log 2>&1
if [ $? -ne 0 ]; then echo "Build failed for Flight Service"; exit 1; fi
cd ..

echo "Building Flight Archive Service..."
cd flight-archive-service
./mvnw clean package -DskipTests > build.log 2>&1
if [ $? -ne 0 ]; then echo "Build failed for Flight Archive Service"; exit 1; fi
cd ..

# Go back to root
cd ..

# Start Services
echo "Starting Reference Manager..."
nohup java -jar backend/reference-manager/target/*.jar > reference-manager.log 2>&1 &
echo "Started Reference Manager (PID $!)"

echo "Starting Flight Service..."
nohup java -jar backend/flight-service/target/*.jar > flight-service.log 2>&1 &
echo "Started Flight Service (PID $!)"

echo "Starting Flight Archive Service..."
nohup java -jar backend/flight-archive-service/target/*.jar > flight-archive-service.log 2>&1 &
echo "Started Flight Archive Service (PID $!)"

echo "Waiting 20 seconds for services to start..."
sleep 20

echo "Checking health..."
curl -I http://localhost:8083/actuator/health || echo "Reference Manager NOT ready"
curl -I http://localhost:8082/actuator/health || echo "Flight Service NOT ready"
curl -I http://localhost:8084/actuator/health || echo "Flight Archive Service NOT ready"

echo "All services started."
