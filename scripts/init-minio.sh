#!/bin/sh

# Wait for MinIO to be ready
until curl -f http://minio:9000/minio/health/live; do
  echo "Waiting for MinIO..."
  sleep 2
done

# Configure mc (MinIO Client)
mc alias set myminio http://minio:9000 minioadmin minioadmin

# Create bucket if it doesn't exist
mc mb myminio/student-materials --ignore-existing

# Set public read policy for the bucket
mc anonymous set download myminio/student-materials

echo "MinIO bucket configured successfully!"


