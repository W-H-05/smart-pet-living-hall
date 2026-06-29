package com.pet.lifespan.ai.controller;

import com.pet.lifespan.ai.service.KnowledgeBaseService;
import com.pet.lifespan.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理端 - 知识库管理接口
 */
@Tag(name = "知识库管理")
@RestController
@RequestMapping("/api/admin/knowledge-base")
@RequiredArgsConstructor
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    @Operation(summary = "触发全量向量化")
    @PostMapping("/full-vectorize")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> fullVectorize() {
        return Result.success(knowledgeBaseService.fullVectorize());
    }

    @Operation(summary = "查询全量向量化进度")
    @GetMapping("/vectorize-status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> vectorizeStatus() {
        return Result.success(knowledgeBaseService.getVectorizeStatus());
    }

    @Operation(summary = "触发增量向量化")
    @PostMapping("/incremental-vectorize")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> incrementalVectorize(@RequestParam String filePath) {
        return Result.success(knowledgeBaseService.incrementalVectorize(filePath));
    }

    @Operation(summary = "获取知识文件列表")
    @GetMapping("/files")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Map<String, Object>>> listFiles() {
        return Result.success(knowledgeBaseService.listFiles());
    }
}