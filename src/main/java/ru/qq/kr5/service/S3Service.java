package ru.qq.kr5.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3Service {
    
    private final S3Client s3Client;
    
    @Value("${s3.endpoint}")
    private String s3Endpoint;
    
    @Value("${s3.public-endpoint:http://localhost:9000}")
    private String s3PublicEndpoint;
    
    @Value("${s3.access-key}")
    private String accessKey;
    
    @Value("${s3.secret-key}")
    private String secretKey;
    
    @Value("${s3.region:us-east-1}")
    private String region;
    
    public void createBucketIfNotExists(String bucketName) {
        try {
            HeadBucketRequest headBucketRequest = HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build();
            s3Client.headBucket(headBucketRequest);
            log.info("Bucket {} already exists", bucketName);
        } catch (NoSuchBucketException e) {
            CreateBucketRequest createBucketRequest = CreateBucketRequest.builder()
                    .bucket(bucketName)
                    .build();
            s3Client.createBucket(createBucketRequest);
            log.info("Created bucket: {}", bucketName);
        }
    }
    
    public void uploadFile(String bucketName, String key, InputStream inputStream, String contentType) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .build();
            
            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
            log.info("Uploaded file to S3: {}/{}", bucketName, key);
        } catch (Exception e) {
            log.error("Error uploading file to S3", e);
            throw new RuntimeException("Failed to upload file to S3", e);
        }
    }
    
    public String generatePresignedUrl(String bucketName, String key, int expirationSeconds) {
        try {
            // For MinIO, we use the public endpoint accessible from browser
            // Use public endpoint (localhost:9000) instead of internal endpoint (minio:9000)
            String url = s3PublicEndpoint + "/" + bucketName + "/" + key;
            log.info("Generated public URL for {}/{}: {}", bucketName, key, url);
            return url;
        } catch (Exception e) {
            log.error("Error generating URL for {}/{}", bucketName, key, e);
            throw new RuntimeException("Failed to generate URL", e);
        }
    }
    
    public void deleteFile(String bucketName, String key) {
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            s3Client.deleteObject(deleteObjectRequest);
            log.info("Deleted file from S3: {}/{}", bucketName, key);
        } catch (Exception e) {
            log.error("Error deleting file from S3", e);
            throw new RuntimeException("Failed to delete file from S3", e);
        }
    }
}

