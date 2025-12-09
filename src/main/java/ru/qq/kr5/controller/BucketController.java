package ru.qq.kr5.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.qq.kr5.dto.BucketDto;
import ru.qq.kr5.dto.CreateBucketRequest;
import ru.qq.kr5.dto.FileDto;
import ru.qq.kr5.service.BucketService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/buckets")
@RequiredArgsConstructor
@Slf4j
public class BucketController {
    
    private final BucketService bucketService;
    
    @PostMapping
    public ResponseEntity<BucketDto> createBucket(@Valid @RequestBody CreateBucketRequest request) {
        log.info("Creating bucket with name: {}", request.getName());
        BucketDto bucket = bucketService.createBucket(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(bucket);
    }
    
    @GetMapping
    public ResponseEntity<List<BucketDto>> getAllBuckets() {
        log.info("Getting all buckets");
        List<BucketDto> buckets = bucketService.getAllBuckets();
        return ResponseEntity.ok(buckets);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BucketDto> getBucketById(@PathVariable UUID id) {
        log.info("Getting bucket by id: {}", id);
        BucketDto bucket = bucketService.getBucketById(id);
        return ResponseEntity.ok(bucket);
    }
    
    @GetMapping("/share/{shareLink}")
    public ResponseEntity<BucketDto> getBucketByShareLink(@PathVariable String shareLink) {
        log.info("Getting bucket by shareLink: {}", shareLink);
        BucketDto bucket = bucketService.getBucketByShareLink(shareLink);
        return ResponseEntity.ok(bucket);
    }
    
    @PostMapping(value = "/{id}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileDto> uploadFile(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("uploadedBy") String uploadedBy) {
        try {
            log.info("Uploading file {} to bucket {}", file.getOriginalFilename(), id);
            FileDto fileDto = bucketService.uploadFile(id, file, uploadedBy);
            return ResponseEntity.status(HttpStatus.CREATED).body(fileDto);
        } catch (Exception e) {
            log.error("Error uploading file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}/files")
    public ResponseEntity<List<FileDto>> getFilesInBucket(@PathVariable UUID id) {
        log.info("Getting files in bucket: {}", id);
        List<FileDto> files = bucketService.getFilesInBucket(id);
        return ResponseEntity.ok(files);
    }
}

