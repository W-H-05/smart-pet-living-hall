package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.FosterBedDTO;
import com.pet.lifespan.dto.FosterBedQueryDTO;
import com.pet.lifespan.service.FosterBedService;
import com.pet.lifespan.vo.FosterBedVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "寄养床位管理")
@RestController
@RequestMapping("/api/admin/foster-beds")
@RequiredArgsConstructor
public class FosterBedController {

    private final FosterBedService fosterBedService;

    @Operation(summary = "分页查询床位")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<FosterBedVO>> page(FosterBedQueryDTO query) {
        return Result.success(fosterBedService.page(query));
    }

    @Operation(summary = "根据ID查询床位")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FosterBedVO> getById(@PathVariable Long id) {
        return Result.success(fosterBedService.getById(id));
    }

    @Operation(summary = "新增床位")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FosterBedVO> create(@Valid @RequestBody FosterBedDTO dto) {
        return Result.success(fosterBedService.create(dto));
    }

    @Operation(summary = "更新床位")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FosterBedVO> update(@PathVariable Long id, @Valid @RequestBody FosterBedDTO dto) {
        return Result.success(fosterBedService.update(id, dto));
    }

    @Operation(summary = "删除床位")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        fosterBedService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新床位状态")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        fosterBedService.updateStatus(id, status);
        return Result.success();
    }
}