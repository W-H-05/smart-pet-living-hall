package com.pet.lifespan.controller;

import com.pet.lifespan.common.Result;
import com.pet.lifespan.service.FinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "财务统计")
@RestController
@RequestMapping("/api/admin/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    @Operation(summary = "获取财务概览")
    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(financeService.getOverview());
    }

    @Operation(summary = "获取月度收入趋势")
    @GetMapping("/monthly-trend")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getMonthlyTrend() {
        return Result.success(financeService.getMonthlyTrend());
    }

    @Operation(summary = "获取分类收入占比")
    @GetMapping("/category-revenue")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getCategoryRevenue() {
        return Result.success(financeService.getCategoryRevenue());
    }
}