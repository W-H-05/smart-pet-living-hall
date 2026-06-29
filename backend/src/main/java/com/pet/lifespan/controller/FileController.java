package com.pet.lifespan.controller;

import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.FileUploadResult;
import com.pet.lifespan.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件管理")
@RestController
@RequestMapping("/api/admin/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FileUploadResult> upload(@RequestParam("file") MultipartFile file,
                                           @RequestParam(defaultValue = "common") String category) {
        return Result.success(fileService.upload(file, category));
    }
}