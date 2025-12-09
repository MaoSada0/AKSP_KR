#!/bin/bash

echo "🛑 Stopping Student Materials Platform..."

# Set PATH
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"

docker-compose down

echo "✅ All services stopped"
echo ""
echo "💡 To remove all data (volumes), run:"
echo "   docker-compose down -v"

