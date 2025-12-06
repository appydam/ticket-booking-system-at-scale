#!/bin/bash

echo "🚀 Starting Ticket Booking System Setup..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

echo "📦 Starting PostgreSQL and Redis with Docker Compose..."
docker-compose up -d

echo "⏳ Waiting for databases to be ready..."
sleep 5

echo "🔨 Building the application..."
mvn clean install -DskipTests

echo "✅ Setup complete!"
echo ""
echo "To run the application:"
echo "  mvn spring-boot:run"
echo ""
echo "To stop databases:"
echo "  docker-compose down"
echo ""
echo "📚 API will be available at: http://localhost:8080"
echo ""
echo "Test credentials:"
echo "  Admin: admin@ticketbooking.com / admin123"
echo "  User:  john@example.com / user123"
