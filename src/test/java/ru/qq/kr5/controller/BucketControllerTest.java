package ru.qq.kr5.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.qq.kr5.dto.BucketDto;
import ru.qq.kr5.dto.CreateBucketRequest;
import ru.qq.kr5.service.BucketService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BucketController.class)
class BucketControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private BucketService bucketService;
    
    private BucketDto testBucketDto;
    private CreateBucketRequest createRequest;
    
    @BeforeEach
    void setUp() {
        testBucketDto = new BucketDto();
        testBucketDto.setId(UUID.randomUUID());
        testBucketDto.setName("Test Bucket");
        testBucketDto.setDescription("Test Description");
        testBucketDto.setCreatedBy("Test User");
        testBucketDto.setCreatedAt(LocalDateTime.now());
        testBucketDto.setShareLink(UUID.randomUUID().toString());
        testBucketDto.setFiles(new ArrayList<>());
        
        createRequest = new CreateBucketRequest();
        createRequest.setName("Test Bucket");
        createRequest.setDescription("Test Description");
        createRequest.setCreatedBy("Test User");
    }
    
    @Test
    void createBucket_Success() throws Exception {
        // Given
        when(bucketService.createBucket(any(CreateBucketRequest.class))).thenReturn(testBucketDto);
        
        // When & Then
        mockMvc.perform(post("/api/buckets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(testBucketDto.getName()))
                .andExpect(jsonPath("$.description").value(testBucketDto.getDescription()))
                .andExpect(jsonPath("$.createdBy").value(testBucketDto.getCreatedBy()));
    }
    
    @Test
    void getAllBuckets_Success() throws Exception {
        // Given
        when(bucketService.getAllBuckets()).thenReturn(Arrays.asList(testBucketDto));
        
        // When & Then
        mockMvc.perform(get("/api/buckets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value(testBucketDto.getName()));
    }
    
    @Test
    void getBucketById_Success() throws Exception {
        // Given
        UUID bucketId = testBucketDto.getId();
        when(bucketService.getBucketById(bucketId)).thenReturn(testBucketDto);
        
        // When & Then
        mockMvc.perform(get("/api/buckets/" + bucketId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bucketId.toString()))
                .andExpect(jsonPath("$.name").value(testBucketDto.getName()));
    }
    
    @Test
    void getBucketByShareLink_Success() throws Exception {
        // Given
        String shareLink = testBucketDto.getShareLink();
        when(bucketService.getBucketByShareLink(shareLink)).thenReturn(testBucketDto);
        
        // When & Then
        mockMvc.perform(get("/api/buckets/share/" + shareLink))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shareLink").value(shareLink))
                .andExpect(jsonPath("$.name").value(testBucketDto.getName()));
    }
}

