package ru.qq.kr5.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.qq.kr5.service.BucketService;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
public class FileController {
    
    private final BucketService bucketService;
    
    @GetMapping("/{id}/download-url")
    public ResponseEntity<Map<String, String>> getFileDownloadUrl(@PathVariable UUID id) {
        log.info("Getting download URL for file: {}", id);
        String downloadUrl = bucketService.getFileDownloadUrl(id);
        
        Map<String, String> response = new HashMap<>();
        response.put("downloadUrl", downloadUrl);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable UUID id) {
        log.info("Deleting file: {}", id);
        bucketService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }
}

