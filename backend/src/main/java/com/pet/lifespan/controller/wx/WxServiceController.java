package com.pet.lifespan.controller.wx;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.common.Result;
import com.pet.lifespan.entity.ServiceItem;
import com.pet.lifespan.mapper.ServiceItemMapper;
import com.pet.lifespan.vo.ServiceItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 小程序端 - 服务项目接口
 */
@Tag(name = "小程序-服务项目")
@RestController
@RequestMapping("/api/wx/services")
@RequiredArgsConstructor
public class WxServiceController {

    private final ServiceItemMapper serviceItemMapper;

    private static final Map<String, String> CATEGORY_NAME_MAP = new HashMap<>();
    static {
        CATEGORY_NAME_MAP.put("WASH", "洗护");
        CATEGORY_NAME_MAP.put("BEAUTY", "美容");
        CATEGORY_NAME_MAP.put("MEDICAL", "诊疗");
        CATEGORY_NAME_MAP.put("FOSTER", "寄养");
        CATEGORY_NAME_MAP.put("TRAINING", "训练");
    }

    private ServiceItemVO toVO(ServiceItem e) {
        ServiceItemVO vo = new ServiceItemVO();
        BeanUtils.copyProperties(e, vo);
        vo.setCategoryName(CATEGORY_NAME_MAP.getOrDefault(e.getCategory(), e.getCategory()));
        return vo;
    }

    @Operation(summary = "获取服务列表")
    @GetMapping
    public Result<Page<ServiceItemVO>> list(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceItem::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ServiceItem::getCategory, category);
        }
        wrapper.orderByAsc(ServiceItem::getSortOrder);

        Page<ServiceItem> entityPage = new Page<>(page, size);
        Page<ServiceItem> result = serviceItemMapper.selectPage(entityPage, wrapper);

        Page<ServiceItemVO> voPage = new Page<>(page, size, result.getTotal());
        List<ServiceItemVO> voList = result.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @Operation(summary = "获取服务分类列表")
    @GetMapping("/categories")
    public Result<List<String>> categories() {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceItem::getStatus, 1);
        wrapper.select(ServiceItem::getCategory);
        wrapper.groupBy(ServiceItem::getCategory);
        List<ServiceItem> list = serviceItemMapper.selectList(wrapper);
        List<String> categories = list.stream().map(ServiceItem::getCategory).collect(Collectors.toList());
        return Result.success(categories);
    }

    @Operation(summary = "获取服务详情")
    @GetMapping("/{id}")
    public Result<ServiceItemVO> detail(@PathVariable Long id) {
        ServiceItem entity = serviceItemMapper.selectById(id);
        if (entity == null) {
            return Result.error(404, "服务不存在");
        }
        return Result.success(toVO(entity));
    }
}