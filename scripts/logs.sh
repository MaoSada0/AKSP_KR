#!/bin/bash

echo "📋 Viewing application logs..."
echo ""
echo "Press Ctrl+C to exit"
echo ""

# Set PATH
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"

docker-compose logs -f

