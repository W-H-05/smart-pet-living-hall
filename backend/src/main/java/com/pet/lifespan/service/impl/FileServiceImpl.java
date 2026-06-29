package com.pet.lifespan.service.impl;

import com.pet.lifespan.common.BusinessException;
import com.pet.lifespan.common.ResultCode;
import com.pet.lifespan.config.AppConfig;
import com.pet.lifespan.dto.FileUploadResult;
import com.pet.lifespan.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final AppConfig appConfig;

    @Override
    public FileUploadResult upload(MultipartFile file, String category) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "上传文件不能为空");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件名不能为空");
        }

        // 生成唯一文件名
        String ext = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex > 0) {
            ext = originalName.substring(dotIndex);
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

        // 分类子目录
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String subDir = (StringUtils.hasText(category) ? category : "common") + "/" + dateDir;
        String relativePath = subDir + "/" + fileName;
        String fullPath = appConfig.getStorage().getRootPath() + relativePath;

        try {
            Path targetPath = Paths.get(fullPath);
            Files.createDirectories(targetPath.getParent());
            file.transferTo(targetPath.toFile());
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }

        FileUploadResult result = new FileUploadResult();
        result.setFileName(fileName);
        result.setOriginalName(originalName);
        result.setFilePath(relativePath);
        result.setAccessUrl(appConfig.getStorage().getAccessPath() + relativePath);
        result.setFileSize(file.getSize());
        result.setFileType(file.getContentType());
        return result;
    }

    @Override
    public void delete(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return;
        }
        try {
            String fullPath = appConfig.getStorage().getRootPath() + filePath;
            File file = new File(fullPath);
            if (file.exists()) {
                Files.deleteIfExists(file.toPath());
            }
        } catch (IOException e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
        }
    }
}