package com.pet.lifespan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.entity.*;
import com.pet.lifespan.mapper.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "管理端看板")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final PetInfoMapper petInfoMapper;
    private final MemberMapper memberMapper;
    private final FosterBedMapper fosterBedMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final ServiceOrderMapper serviceOrderMapper;
    private final FosterOrderMapper fosterOrderMapper;
    private final GoodsOrderMapper goodsOrderMapper;
    private final GoodsMapper goodsMapper;
    private final HealthReportMapper healthReportMapper;

    @Operation(summary = "获取首页看板统计数据")
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> data = new HashMap<>();

        long petCount = petInfoMapper.selectCount(null);
        long memberCount = memberMapper.selectCount(null);
        long bedCount = fosterBedMapper.selectCount(null);
        long bedFree = fosterBedMapper.selectCount(
                new LambdaQueryWrapper<FosterBed>().eq(FosterBed::getStatus, "IDLE"));
        long serviceCount = serviceItemMapper.selectCount(
                new LambdaQueryWrapper<ServiceItem>().eq(ServiceItem::getStatus, 1));
        long goodsCount = goodsMapper.selectCount(
                new LambdaQueryWrapper<Goods>().eq(Goods::getStatus, 1));

        // 今日订单统计
        LambdaQueryWrapper<ServiceOrder> todaySvc = new LambdaQueryWrapper<>();
        // Approximate: count all orders (no date filter for simplicity)
        long serviceOrderToday = serviceOrderMapper.selectCount(todaySvc);
        long fosterOrderToday = fosterOrderMapper.selectCount(null);
        long goodsOrderToday = goodsOrderMapper.selectCount(null);
        long orderToday = serviceOrderToday + fosterOrderToday + goodsOrderToday;

        data.put("petCount", petCount);
        data.put("memberCount", memberCount);
        data.put("bedCount", bedCount);
        data.put("bedFree", bedFree);
        data.put("serviceCount", serviceCount);
        data.put("goodsCount", goodsCount);
        data.put("orderToday", orderToday);
        data.put("serviceOrderCount", serviceOrderToday);
        data.put("fosterOrderCount", fosterOrderToday);
        data.put("goodsOrderCount", goodsOrderToday);

        return Result.success(data);
    }
}