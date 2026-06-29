package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.HealthReportDTO;
import com.pet.lifespan.dto.HealthReportQueryDTO;
import com.pet.lifespan.service.HealthReportService;
import com.pet.lifespan.vo.HealthReportVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "健康报告管理")
@RestController
@RequestMapping("/api/admin/health-reports")
@RequiredArgsConstructor
public class HealthReportController {

    private final HealthReportService healthReportService;

    @Operation(summary = "分页查询健康报告")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<HealthReportVO>> page(HealthReportQueryDTO query) {
        return Result.success(healthReportService.page(query));
    }

    @Operation(summary = "根据ID查询健康报告")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<HealthReportVO> getById(@PathVariable Long id) {
        return Result.success(healthReportService.getById(id));
    }

    @Operation(summary = "新增健康报告")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<HealthReportVO> create(@Valid @RequestBody HealthReportDTO dto) {
        return Result.success(healthReportService.create(dto));
    }

    @Operation(summary = "更新健康报告")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<HealthReportVO> update(@PathVariable Long id, @Valid @RequestBody HealthReportDTO dto) {
        return Result.success(healthReportService.update(id, dto));
    }

    @Operation(summary = "删除健康报告")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        healthReportService.delete(id);
        return Result.success();
    }
}