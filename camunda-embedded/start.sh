#!/bin/bash

echo "=========================================="
echo "Starting Camunda Embedded Onboarding System"
echo "=========================================="

# Start Docker Compose
echo "Starting Docker services..."
docker-compose up -d

# Wait for services to be ready
echo "Waiting for services to be ready (20 seconds)..."
sleep 20

mvn spring-boot:run