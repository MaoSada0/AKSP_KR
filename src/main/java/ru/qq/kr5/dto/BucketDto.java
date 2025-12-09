package ru.qq.kr5.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BucketDto {
    private UUID id;
    private String name;
    private String description;
    private String createdBy;
    private LocalDateTime createdAt;
    private String shareLink;
    private List<FileDto> files;
}