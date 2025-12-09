package ru.qq.kr5.init;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.qq.kr5.service.S3Service;

@Component
@RequiredArgsConstructor
@Slf4j
public class S3Initializer {
    
    private final S3Service s3Service;
    
    @Value("${s3.bucket-name}")
    private String bucketName;
    
    @PostConstruct
    public void init() {
        log.info("Initializing S3 bucket: {}", bucketName);
        s3Service.createBucketIfNotExists(bucketName);
    }
}

