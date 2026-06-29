package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.ServiceItemDTO;
import com.pet.lifespan.dto.ServiceItemQueryDTO;
import com.pet.lifespan.service.ServiceItemService;
import com.pet.lifespan.vo.ServiceItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "服务项目管理")
@RestController
@RequestMapping("/api/admin/service-items")
@RequiredArgsConstructor
public class ServiceItemController {

    private final ServiceItemService serviceItemService;

    @Operation(summary = "分页查询服务项目")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<ServiceItemVO>> page(ServiceItemQueryDTO query) {
        return Result.success(serviceItemService.page(query));
    }

    @Operation(summary = "根据ID查询服务项目")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ServiceItemVO> getById(@PathVariable Long id) {
        return Result.success(serviceItemService.getById(id));
    }

    @Operation(summary = "新增服务项目")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ServiceItemVO> create(@Valid @RequestBody ServiceItemDTO dto) {
        return Result.success(serviceItemService.create(dto));
    }

    @Operation(summary = "更新服务项目")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ServiceItemVO> update(@PathVariable Long id, @Valid @RequestBody ServiceItemDTO dto) {
        return Result.success(serviceItemService.update(id, dto));
    }

    @Operation(summary = "删除服务项目")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        serviceItemService.delete(id);
        return Result.success();
    }

    @Operation(summary = "上架/下架服务项目")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        serviceItemService.updateStatus(id, status);
        return Result.success();
    }
}