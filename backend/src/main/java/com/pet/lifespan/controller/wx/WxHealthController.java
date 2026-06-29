package com.pet.lifespan.controller.wx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.entity.HealthReport;
import com.pet.lifespan.mapper.HealthReportMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 小程序端 - 健康报告接口
 */
@Tag(name = "小程序-健康报告")
@RestController
@RequestMapping("/api/wx/health")
@RequiredArgsConstructor
public class WxHealthController {

    private final HealthReportMapper healthReportMapper;

    @Operation(summary = "获取会员的健康报告列表")
    @GetMapping
    public Result<Page<HealthReport>> list(
            @RequestParam Long memberId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        LambdaQueryWrapper<HealthReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthReport::getMemberId, memberId);
        wrapper.orderByDesc(HealthReport::getCreateTime);
        Page<HealthReport> entityPage = new Page<>(page, size);
        return Result.success(healthReportMapper.selectPage(entityPage, wrapper));
    }

    @Operation(summary = "获取健康报告详情")
    @GetMapping("/{id}")
    public Result<HealthReport> detail(@PathVariable Long id) {
        HealthReport report = healthReportMapper.selectById(id);
        if (report == null) {
            return Result.error(404, "报告不存在");
        }
        return Result.success(report);
    }
}