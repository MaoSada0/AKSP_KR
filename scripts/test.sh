#!/bin/bash

echo "🧪 Running Backend Tests..."

# Set PATH
export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"

# Run Maven tests
./mvnw test

if [ $? -eq 0 ]; then
    echo "✅ All backend tests passed!"
else
    echo "❌ Some tests failed. Check the output above."
    exit 1
fi

