package ru.qq.kr5.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.qq.kr5.dto.BucketDto;
import ru.qq.kr5.dto.CreateBucketRequest;
import ru.qq.kr5.dto.FileDto;
import ru.qq.kr5.model.Bucket;
import ru.qq.kr5.model.FileMetadata;
import ru.qq.kr5.repository.BucketRepository;
import ru.qq.kr5.repository.FileMetadataRepository;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BucketService {
    
    private final BucketRepository bucketRepository;
    private final FileMetadataRepository fileMetadataRepository;
    private final S3Service s3Service;
    
    @Value("${s3.bucket-name}")
    private String s3BucketName;
    
    @Transactional
    public BucketDto createBucket(CreateBucketRequest request) {
        Bucket bucket = new Bucket();
        bucket.setName(request.getName());
        bucket.setDescription(request.getDescription());
        bucket.setCreatedBy(request.getCreatedBy());
        
        Bucket savedBucket = bucketRepository.save(bucket);
        log.info("Created bucket with id: {} and shareLink: {}", savedBucket.getId(), savedBucket.getShareLink());
        
        return convertToDto(savedBucket);
    }
    
    @Transactional(readOnly = true)
    public BucketDto getBucketById(UUID id) {
        Bucket bucket = bucketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bucket not found with id: " + id));
        return convertToDto(bucket);
    }
    
    @Transactional(readOnly = true)
    public BucketDto getBucketByShareLink(String shareLink) {
        Bucket bucket = bucketRepository.findByShareLink(shareLink)
                .orElseThrow(() -> new RuntimeException("Bucket not found with shareLink: " + shareLink));
        return convertToDto(bucket);
    }
    
    @Transactional(readOnly = true)
    public List<BucketDto> getAllBuckets() {
        return bucketRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public FileDto uploadFile(UUID bucketId, MultipartFile file, String uploadedBy) throws IOException {
        Bucket bucket = bucketRepository.findById(bucketId)
                .orElseThrow(() -> new RuntimeException("Bucket not found with id: " + bucketId));
        
        String s3Key = String.format("%s/%s/%s", bucket.getShareLink(), UUID.randomUUID(), file.getOriginalFilename());
        
        // Upload to S3
        s3Service.uploadFile(s3BucketName, s3Key, file.getInputStream(), file.getContentType());
        
        // Save metadata
        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setFileName(file.getOriginalFilename());
        fileMetadata.setS3Key(s3Key);
        fileMetadata.setContentType(file.getContentType());
        fileMetadata.setFileSize(file.getSize());
        fileMetadata.setUploadedBy(uploadedBy);
        fileMetadata.setBucket(bucket);
        
        FileMetadata savedFile = fileMetadataRepository.save(fileMetadata);
        log.info("Uploaded file: {} to bucket: {}", savedFile.getFileName(), bucketId);
        
        return convertFileToDto(savedFile);
    }
    
    @Transactional(readOnly = true)
    public List<FileDto> getFilesInBucket(UUID bucketId) {
        return fileMetadataRepository.findByBucketId(bucketId).stream()
                .map(this::convertFileToDto)
                .collect(Collectors.toList());
    }
    
    public String getFileDownloadUrl(UUID fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + fileId));
        
        return s3Service.generatePresignedUrl(s3BucketName, fileMetadata.getS3Key(), 3600);
    }
    
    @Transactional
    public void deleteFile(UUID fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found with id: " + fileId));
        
        // Delete from S3
        s3Service.deleteFile(s3BucketName, fileMetadata.getS3Key());
        
        // Delete from database
        fileMetadataRepository.delete(fileMetadata);
        log.info("Deleted file: {} from bucket: {}", fileMetadata.getFileName(), fileMetadata.getBucket().getId());
    }
    
    private BucketDto convertToDto(Bucket bucket) {
        BucketDto dto = new BucketDto();
        dto.setId(bucket.getId());
        dto.setName(bucket.getName());
        dto.setDescription(bucket.getDescription());
        dto.setCreatedBy(bucket.getCreatedBy());
        dto.setCreatedAt(bucket.getCreatedAt());
        dto.setShareLink(bucket.getShareLink());
        
        List<FileDto> files = bucket.getFiles().stream()
                .map(this::convertFileToDto)
                .collect(Collectors.toList());
        dto.setFiles(files);
        
        return dto;
    }
    
    private FileDto convertFileToDto(FileMetadata file) {
        FileDto dto = new FileDto();
        dto.setId(file.getId());
        dto.setFileName(file.getFileName());
        dto.setContentType(file.getContentType());
        dto.setFileSize(file.getFileSize());
        dto.setUploadedBy(file.getUploadedBy());
        dto.setUploadedAt(file.getUploadedAt());
        return dto;
    }
}

