#!/bin/bash

echo "🚀 Starting Student Materials Platform..."

# Set PATH
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

# Build and start all services
echo "📦 Building and starting services..."
docker-compose up -d --build

# Wait for services to be healthy
echo "⏳ Waiting for services to be ready..."
sleep 20

# Check service status
echo ""
echo "📊 Service Status:"
docker-compose ps

echo ""
echo "✅ Application is ready!"
echo ""
echo "🌐 Access points:"
echo "   Frontend:         http://localhost"
echo "   Backend API:      http://localhost/api"
echo "   Traefik Dashboard: http://localhost:8081"
echo "   MinIO Console:    http://localhost:9001 (minioadmin/minioadmin)"
echo ""
echo "📝 To view logs:"
echo "   docker-compose logs -f"
echo ""
echo "🛑 To stop the application:"
echo "   ./scripts/stop.sh"

