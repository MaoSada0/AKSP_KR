package ru.qq.kr5.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBucketRequest {
    
    @NotBlank(message = "Bucket name is required")
    private String name;
    
    private String description;
    
    @NotBlank(message = "Creator name is required")
    private String createdBy;
}
