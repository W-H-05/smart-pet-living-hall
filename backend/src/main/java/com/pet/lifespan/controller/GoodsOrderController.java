package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.GoodsOrderDTO;
import com.pet.lifespan.dto.GoodsOrderQueryDTO;
import com.pet.lifespan.service.GoodsOrderService;
import com.pet.lifespan.vo.GoodsOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "商品订单管理")
@RestController
@RequestMapping("/api/admin/goods-orders")
@RequiredArgsConstructor
public class GoodsOrderController {

    private final GoodsOrderService goodsOrderService;

    @Operation(summary = "分页查询商品订单")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<GoodsOrderVO>> page(GoodsOrderQueryDTO query) {
        return Result.success(goodsOrderService.page(query));
    }

    @Operation(summary = "根据ID查询商品订单")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<GoodsOrderVO> getById(@PathVariable Long id) {
        return Result.success(goodsOrderService.getById(id));
    }

    @Operation(summary = "创建商品订单")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<GoodsOrderVO> create(@Valid @RequestBody GoodsOrderDTO dto) {
        return Result.success(goodsOrderService.create(dto));
    }

    @Operation(summary = "更新订单状态")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        goodsOrderService.updateStatus(id, body.get("status"));
        return Result.success();
    }

    @Operation(summary = "发货")
    @PutMapping("/{id}/ship")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deliver(@PathVariable Long id, @RequestBody Map<String, String> body) {
        goodsOrderService.deliver(id, body.getOrDefault("expressCompany", "默认快递"), body.getOrDefault("expressNo", ""));
        return Result.success();
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody Map<String, String> body) {
        goodsOrderService.cancel(id, body.get("cancelReason"));
        return Result.success();
    }
}