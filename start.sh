#!/bin/bash

# Build
echo "Building Maven projects..."
mvn -q -pl order-service,payment-service -am clean package

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo "Build successful!"
echo ""
echo "Starting Docker containers..."
docker-compose up -d

echo ""
echo "Services started!"
echo "Order Service: http://localhost:8080"
echo "Payment Service: http://localhost:8090"
echo "ActiveMQ: http://localhost:8161"
echo ""
echo "Logs available at: ./logs/"
