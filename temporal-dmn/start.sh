#!/bin/bash

echo "=========================================="
echo "Starting Temporal + DMN Onboarding System"
echo "=========================================="

# Start Docker Compose
echo "Starting Docker services..."
docker-compose up -d

# Wait for services to be ready
echo "Waiting for services to be ready (30 seconds)..."
sleep 30

mvn spring-boot:run