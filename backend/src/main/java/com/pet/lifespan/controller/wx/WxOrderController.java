package com.pet.lifespan.controller.wx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.dto.GoodsOrderDTO;
import com.pet.lifespan.dto.ServiceOrderDTO;
import com.pet.lifespan.service.GoodsOrderService;
import com.pet.lifespan.service.ServiceOrderService;
import com.pet.lifespan.vo.GoodsOrderVO;
import com.pet.lifespan.vo.ServiceOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 小程序端 - 订单接口
 */
@Tag(name = "小程序-订单")
@RestController
@RequestMapping("/api/wx/orders")
@RequiredArgsConstructor
public class WxOrderController {

    private final ServiceOrderService serviceOrderService;
    private final GoodsOrderService goodsOrderService;

    // ========== 服务订单 ==========

    @Operation(summary = "创建服务预约订单")
    @PostMapping("/service")
    public Result<ServiceOrderVO> createServiceOrder(@Valid @RequestBody ServiceOrderDTO dto) {
        return Result.success(serviceOrderService.create(dto));
    }

    @Operation(summary = "查询服务订单列表")
    @GetMapping("/service")
    public Result<Page<ServiceOrderVO>> listServiceOrders(
            @RequestParam Long memberId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        com.pet.lifespan.dto.ServiceOrderQueryDTO query = new com.pet.lifespan.dto.ServiceOrderQueryDTO();
        query.setMemberId(memberId);
        query.setPage(page);
        query.setSize(size);
        return Result.success(serviceOrderService.page(query));
    }

    @Operation(summary = "查询服务订单详情")
    @GetMapping("/service/{id}")
    public Result<ServiceOrderVO> getServiceOrder(@PathVariable Long id) {
        return Result.success(serviceOrderService.getById(id));
    }

    @Operation(summary = "取消服务订单")
    @PutMapping("/service/{id}/cancel")
    public Result<Void> cancelServiceOrder(@PathVariable Long id, @RequestBody Map<String, String> body) {
        serviceOrderService.cancel(id, body.get("cancelReason"));
        return Result.success();
    }

    // ========== 商品订单 ==========

    @Operation(summary = "创建商品订单")
    @PostMapping("/goods")
    public Result<GoodsOrderVO> createGoodsOrder(@Valid @RequestBody GoodsOrderDTO dto) {
        return Result.success(goodsOrderService.create(dto));
    }

    @Operation(summary = "查询商品订单列表")
    @GetMapping("/goods")
    public Result<Page<GoodsOrderVO>> listGoodsOrders(
            @RequestParam Long memberId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        com.pet.lifespan.dto.GoodsOrderQueryDTO query = new com.pet.lifespan.dto.GoodsOrderQueryDTO();
        query.setMemberId(memberId);
        query.setPage(page);
        query.setSize(size);
        return Result.success(goodsOrderService.page(query));
    }

    @Operation(summary = "查询商品订单详情")
    @GetMapping("/goods/{id}")
    public Result<GoodsOrderVO> getGoodsOrder(@PathVariable Long id) {
        return Result.success(goodsOrderService.getById(id));
    }

    @Operation(summary = "取消商品订单")
    @PutMapping("/goods/{id}/cancel")
    public Result<Void> cancelGoodsOrder(@PathVariable Long id, @RequestBody Map<String, String> body) {
        goodsOrderService.cancel(id, body.get("cancelReason"));
        return Result.success();
    }
}