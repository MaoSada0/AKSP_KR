#!/bin/bash

echo "🧹 Cleaning up..."

# Set PATH
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"

# Stop all containers
docker-compose down

# Remove volumes
docker-compose down -v

# Remove unused Docker resources
docker system prune -f

echo "✅ Cleanup completed!"
echo ""
echo "All containers, volumes, and unused resources have been removed."

