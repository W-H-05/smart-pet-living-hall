package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.FosterOrderDTO;
import com.pet.lifespan.dto.FosterOrderQueryDTO;
import com.pet.lifespan.service.FosterOrderService;
import com.pet.lifespan.vo.FosterOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "寄养订单管理")
@RestController
@RequestMapping("/api/admin/foster-orders")
@RequiredArgsConstructor
public class FosterOrderController {

    private final FosterOrderService fosterOrderService;

    @Operation(summary = "分页查询寄养订单")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<FosterOrderVO>> page(FosterOrderQueryDTO query) {
        return Result.success(fosterOrderService.page(query));
    }

    @Operation(summary = "根据ID查询寄养订单")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FosterOrderVO> getById(@PathVariable Long id) {
        return Result.success(fosterOrderService.getById(id));
    }

    @Operation(summary = "创建寄养订单")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FosterOrderVO> create(@Valid @RequestBody FosterOrderDTO dto) {
        return Result.success(fosterOrderService.create(dto));
    }

    @Operation(summary = "更新订单状态")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        fosterOrderService.updateStatus(id, body.get("status"));
        return Result.success();
    }

    @Operation(summary = "退房结算")
    @PutMapping("/{id}/checkout")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> checkOut(@PathVariable Long id) {
        fosterOrderService.checkOut(id);
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, String> body) {
        fosterOrderService.cancel(id, body.get("cancelReason"));
        return Result.success();
    }
}