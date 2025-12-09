package ru.qq.kr5.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.qq.kr5.dto.BucketDto;
import ru.qq.kr5.dto.CreateBucketRequest;
import ru.qq.kr5.model.Bucket;
import ru.qq.kr5.repository.BucketRepository;
import ru.qq.kr5.repository.FileMetadataRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BucketServiceTest {
    
    @Mock
    private BucketRepository bucketRepository;
    
    @Mock
    private FileMetadataRepository fileMetadataRepository;
    
    @Mock
    private S3Service s3Service;
    
    @InjectMocks
    private BucketService bucketService;
    
    private Bucket testBucket;
    private CreateBucketRequest createRequest;
    
    @BeforeEach
    void setUp() {
        testBucket = new Bucket();
        testBucket.setId(UUID.randomUUID());
        testBucket.setName("Test Bucket");
        testBucket.setDescription("Test Description");
        testBucket.setCreatedBy("Test User");
        testBucket.setCreatedAt(LocalDateTime.now());
        testBucket.setShareLink(UUID.randomUUID().toString());
        testBucket.setFiles(new ArrayList<>());
        
        createRequest = new CreateBucketRequest();
        createRequest.setName("Test Bucket");
        createRequest.setDescription("Test Description");
        createRequest.setCreatedBy("Test User");
    }
    
    @Test
    void createBucket_Success() {
        // Given
        when(bucketRepository.save(any(Bucket.class))).thenReturn(testBucket);
        
        // When
        BucketDto result = bucketService.createBucket(createRequest);
        
        // Then
        assertNotNull(result);
        assertEquals(testBucket.getName(), result.getName());
        assertEquals(testBucket.getDescription(), result.getDescription());
        assertEquals(testBucket.getCreatedBy(), result.getCreatedBy());
        verify(bucketRepository, times(1)).save(any(Bucket.class));
    }
    
    @Test
    void getBucketById_Success() {
        // Given
        UUID bucketId = testBucket.getId();
        when(bucketRepository.findById(bucketId)).thenReturn(Optional.of(testBucket));
        
        // When
        BucketDto result = bucketService.getBucketById(bucketId);
        
        // Then
        assertNotNull(result);
        assertEquals(bucketId, result.getId());
        assertEquals(testBucket.getName(), result.getName());
        verify(bucketRepository, times(1)).findById(bucketId);
    }
    
    @Test
    void getBucketById_NotFound() {
        // Given
        UUID bucketId = UUID.randomUUID();
        when(bucketRepository.findById(bucketId)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> bucketService.getBucketById(bucketId));
        verify(bucketRepository, times(1)).findById(bucketId);
    }
    
    @Test
    void getBucketByShareLink_Success() {
        // Given
        String shareLink = testBucket.getShareLink();
        when(bucketRepository.findByShareLink(shareLink)).thenReturn(Optional.of(testBucket));
        
        // When
        BucketDto result = bucketService.getBucketByShareLink(shareLink);
        
        // Then
        assertNotNull(result);
        assertEquals(shareLink, result.getShareLink());
        assertEquals(testBucket.getName(), result.getName());
        verify(bucketRepository, times(1)).findByShareLink(shareLink);
    }
    
    @Test
    void getBucketByShareLink_NotFound() {
        // Given
        String shareLink = "non-existent-link";
        when(bucketRepository.findByShareLink(shareLink)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> bucketService.getBucketByShareLink(shareLink));
        verify(bucketRepository, times(1)).findByShareLink(shareLink);
    }
}

