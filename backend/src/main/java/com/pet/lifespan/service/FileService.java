package com.pet.lifespan.service;

import com.pet.lifespan.dto.FileUploadResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务接口
 */
public interface FileService {

    FileUploadResult upload(MultipartFile file, String category);

    void delete(String filePath);
}