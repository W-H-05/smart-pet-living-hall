package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.ServiceOrderDTO;
import com.pet.lifespan.dto.ServiceOrderQueryDTO;
import com.pet.lifespan.service.ServiceOrderService;
import com.pet.lifespan.vo.ServiceOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "服务订单管理")
@RestController
@RequestMapping("/api/admin/service-orders")
@RequiredArgsConstructor
public class ServiceOrderController {

    private final ServiceOrderService serviceOrderService;

    @Operation(summary = "分页查询服务订单")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<ServiceOrderVO>> page(ServiceOrderQueryDTO query) {
        return Result.success(serviceOrderService.page(query));
    }

    @Operation(summary = "根据ID查询服务订单")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ServiceOrderVO> getById(@PathVariable Long id) {
        return Result.success(serviceOrderService.getById(id));
    }

    @Operation(summary = "创建服务订单")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ServiceOrderVO> create(@Valid @RequestBody ServiceOrderDTO dto) {
        return Result.success(serviceOrderService.create(dto));
    }

    @Operation(summary = "更新订单状态")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        serviceOrderService.updateStatus(id, body.get("status"));
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, String> body) {
        serviceOrderService.cancel(id, body.get("cancelReason"));
        return Result.success();
    }
}