package com.pet.lifespan.dto;

import lombok.Data;

/**
 * 文件上传返回DTO
 */
@Data
public class FileUploadResult {

    private String fileName;
    private String originalName;
    private String filePath;
    private String accessUrl;
    private Long fileSize;
    private String fileType;
}