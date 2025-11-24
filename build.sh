#!/bin/bash

echo "================================"
echo "Building Camunda vs Temporal Demo"
echo "================================"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed. Please install Maven first."
    exit 1
fi

# Check Java version
java_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
if [ "$java_version" -lt 21 ]; then
    echo "Error: Java 21 or higher is required. Current version: $java_version"
    echo "Hint: Use 'sdk use java 21.x.x' if you have SDKMAN installed"
    exit 1
fi

echo ""
echo "✓ Maven found"
echo "✓ Java $java_version detected"
echo ""

# Clean and build all modules
echo "Building all modules..."
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "================================"
    echo "✓ Build successful!"
    echo "================================"
    echo ""
    echo "Next steps:"
    echo "1. Start infrastructure: docker-compose up -d"
    echo "2. Access applications:"
    echo "   - Camunda:  http://localhost:8080"
    echo "   - Temporal: http://localhost:8081"
    echo ""
else
    echo ""
    echo "================================"
    echo "✗ Build failed!"
    echo "================================"
    echo ""
    echo "Please check the error messages above."
    exit 1
fi
